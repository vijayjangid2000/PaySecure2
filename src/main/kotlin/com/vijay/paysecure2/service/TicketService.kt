package com.vijay.paysecure2.service

import app.generated.models.CreateTicketRequest
import app.generated.models.TicketPriority
import app.generated.models.TicketResponse
import app.generated.models.TicketStatus
import app.generated.models.TicketType
import com.vijay.paysecure2.dao.AgentDao
import com.vijay.paysecure2.dao.TicketDao
import org.springframework.stereotype.Service
import java.time.Instant
import java.time.OffsetDateTime

@Service
class TicketService(
    private val ticketDao: TicketDao,
    private val agentDao: AgentDao,
    private val assignmentService: AgentAssignmentService,
    private val auditService: TicketAuditService
) {
    fun createTicket(req: CreateTicketRequest): TicketResponse {
        val userId = req.userId
        val transactionId = req.transactionId
        require(ticketDao.userExists(userId)) { "User not found or inactive" }
        if (transactionId != null) {
            require(ticketDao.transactionBelongsToUser(transactionId, userId)) { "Transaction does not belong to user" }
        }

        val assignedAgentId = assignmentService.findAssignableAgentId()
        val ticketNumber = generateTicketNumber()

        val derivedPriority = derivePriority(req.ticketType)

        val ticket = ticketDao.createTicket(
            ticketNumber = ticketNumber,
            ticketType = req.ticketType.value,
            priority = derivedPriority,
            title = req.title,
            description = req.description,
            userId = userId,
            transactionId = transactionId,
            assignedAgentId = assignedAgentId
        )

        if (assignedAgentId != null) {
            agentDao.incrementActiveTicketCount(assignedAgentId)
        }

        auditService.logCreate(ticket)
        return TicketResponse(
            id = ticket.id!!,
            ticketNumber = ticket.ticketNumber,
            status = TicketStatus.valueOf(ticket.ticketStatus),
            ticketType = TicketType.valueOf(ticket.ticketType),
            priority = TicketPriority.valueOf(ticket.priority),
            title = ticket.title,
            description = ticket.description,
            userId = ticket.userId!!,
            transactionId = ticket.transactionId,
            assignedAgentId = ticket.assignedAgentId,
            isActive = !(ticket.isDeleted ?: false),
            createdAt = ticket.createdAt!!,
            updatedAt = ticket.updatedAt!!
        )
    }

    fun resolveTicket(id: Long): TicketResponse {
        val existing = ticketDao.getById(id) ?: throw NoSuchElementException("Ticket not found")
        if (existing.ticketStatus == TicketStatus.RESOLVED.name || existing.ticketStatus == TicketStatus.CLOSED.name) {
            // already completed; return current state
            return toResponse(existing)
        }

        val updated = ticketDao.markResolved(id, OffsetDateTime.now())

        val assignedAgentId = updated.assignedAgentId
        if (assignedAgentId != null) {
            agentDao.decrementActiveTicketCount(assignedAgentId)
        }

        auditService.logStatusChange(existing, updated)

        // trigger assignment flow for pending tickets
        assignmentService.assignPending()

        return toResponse(updated)
    }

    private fun derivePriority(ticketType: TicketType): String {
        return when (ticketType) {
            TicketType.DISPUTE_CASE -> TicketPriority.HIGH.name
            TicketType.DOUBLE_CHARGE -> TicketPriority.HIGH.name
            TicketType.FAILED_REFUND -> TicketPriority.HIGH.name
            TicketType.REFUND_DELAY -> TicketPriority.HIGH.name
            TicketType.PAYMENT_FAILURES -> TicketPriority.MEDIUM.name
            TicketType.PAYMENT_PENDING -> TicketPriority.MEDIUM.name
            TicketType.REFUND_REQUEST -> TicketPriority.MEDIUM.name
            TicketType.PARTIAL_REFUND -> TicketPriority.MEDIUM.name
            TicketType.MUTUTAL_FUND -> TicketPriority.LOW.name
            TicketType.FIXED_DEPOSITS -> TicketPriority.LOW.name
            TicketType.CASHBACK_ISSUE -> TicketPriority.LOW.name
            TicketType.CUSTOMER_QUERIES -> TicketPriority.LOW.name
        }
    }

    private fun toResponse(ticket: app.generated.jooq.tables.records.TicketsRecord): TicketResponse {
        return TicketResponse(
            id = ticket.id!!,
            ticketNumber = ticket.ticketNumber,
            status = TicketStatus.valueOf(ticket.ticketStatus),
            ticketType = TicketType.valueOf(ticket.ticketType),
            priority = TicketPriority.valueOf(ticket.priority),
            title = ticket.title,
            description = ticket.description,
            userId = ticket.userId!!,
            transactionId = ticket.transactionId,
            assignedAgentId = ticket.assignedAgentId,
            isActive = !(ticket.isDeleted ?: false),
            createdAt = ticket.createdAt!!,
            updatedAt = ticket.updatedAt!!
        )
    }

    private fun generateTicketNumber(): String {
        val ts = Instant.now().toEpochMilli()
        val rand = (1000..9999).random()
        return "TKT-$ts-$rand"
    }
}



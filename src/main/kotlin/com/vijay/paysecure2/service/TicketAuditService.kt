package com.vijay.paysecure2.service

import app.generated.jooq.tables.records.TicketsRecord
import com.vijay.paysecure2.dao.TicketAuditDao
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service

@Service
class TicketAuditService(
    private val auditDao: TicketAuditDao,
    private val objectMapper: ObjectMapper
) {
    fun logCreate(ticket: TicketsRecord) {
        val newValue = mapOf(
            "id" to ticket.id,
            "ticket_number" to ticket.ticketNumber,
            "ticket_status" to ticket.ticketStatus,
            "ticket_type" to ticket.ticketType,
            "priority" to ticket.priority,
            "title" to ticket.title,
            "description" to ticket.description,
            "user_id" to ticket.userId,
            "transaction_id" to ticket.transactionId,
            "assigned_agent_id" to ticket.assignedAgentId,
            "is_deleted" to ticket.isDeleted
        )
        val json = objectMapper.writeValueAsString(newValue)
        auditDao.insertCreate(ticket.id!!.toLong(), json)
    }

    fun logStatusChange(old: TicketsRecord, new: TicketsRecord) {
        val oldValue = mapOf(
            "ticket_status" to old.ticketStatus,
            "resolved_at" to old.resolvedAt,
            "closed_at" to old.closedAt
        )
        val newValue = mapOf(
            "ticket_status" to new.ticketStatus,
            "resolved_at" to new.resolvedAt,
            "closed_at" to new.closedAt
        )
        val oldJson = objectMapper.writeValueAsString(oldValue)
        val newJson = objectMapper.writeValueAsString(newValue)
        auditDao.insertStatusChange(new.id!!.toLong(), oldJson, newJson)
    }

    fun logAssignment(ticketId: Long, agentId: Long) {
        auditDao.insertAssignment(ticketId, agentId)
    }
}



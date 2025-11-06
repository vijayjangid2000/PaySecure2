package com.vijay.paysecure2.dao

import app.generated.jooq.tables.records.TicketsRecord
import app.generated.jooq.tables.references.TICKETS
import app.generated.jooq.tables.references.TRANSACTIONS
import app.generated.jooq.tables.references.USER
import app.generated.models.TicketPriority
import app.generated.models.TicketStatus
import org.jooq.impl.DSL
import org.jooq.impl.DefaultDSLContext
import org.springframework.stereotype.Component
import java.time.OffsetDateTime

@Component
class TicketDao(
    private val dsl: DefaultDSLContext
) {
    fun userExists(userId: Long): Boolean {
        return dsl.fetchExists(
            dsl.selectOne().from(USER)
                .where(USER.ID.eq(userId))
                .and(USER.IS_DELETED.eq(false))
        )
    }

    fun transactionBelongsToUser(transactionId: Long, userId: Long): Boolean {
        return dsl.fetchExists(
            dsl.selectOne().from(TRANSACTIONS)
                .where(TRANSACTIONS.ID.eq(transactionId))
                .and(TRANSACTIONS.USER_ID.eq(userId))
        )
    }

    fun createTicket(
        ticketNumber: String,
        ticketType: String,
        priority: String,
        title: String?,
        description: String?,
        userId: Long,
        transactionId: Long?,
        assignedAgentId: Long?
    ): TicketsRecord {
        val rec = dsl.insertInto(
            TICKETS,
            TICKETS.TICKET_NUMBER,
            TICKETS.TICKET_TYPE,
            TICKETS.PRIORITY,
            TICKETS.TICKET_STATUS,
            TICKETS.TITLE,
            TICKETS.DESCRIPTION,
            TICKETS.USER_ID,
            TICKETS.TRANSACTION_ID,
            TICKETS.ASSIGNED_AGENT_ID
        )
            .values(
                ticketNumber,
                ticketType,
                priority,
                TicketStatus.UNASSIGNED.name,
                title,
                description,
                userId,
                transactionId,
                assignedAgentId
            )
            .returning()
            .fetchOne() ?: throw IllegalStateException("Failed to insert ticket")

        return rec
    }

    fun getById(id: Long): TicketsRecord? {
        return dsl.selectFrom(TICKETS)
            .where(TICKETS.ID.eq(id))
            .fetchOne()
    }

    fun markResolved(id: Long, resolvedAt: OffsetDateTime): TicketsRecord {
        val rec = dsl.update(TICKETS)
            .set(TICKETS.TICKET_STATUS, TicketStatus.RESOLVED.name)
            .set(TICKETS.RESOLVED_AT, resolvedAt)
            .set(TICKETS.UPDATED_AT, resolvedAt)
            .where(TICKETS.ID.eq(id))
            .returning()
            .fetchOne() ?: throw IllegalStateException("Failed to resolve ticket")
        return rec
    }

    fun findUnassignedOrdered(limit: Int): List<TicketsRecord> {
        return dsl.selectFrom(TICKETS)
            .where(TICKETS.ASSIGNED_AGENT_ID.isNull)
            .and(TICKETS.TICKET_STATUS.eq(TicketStatus.UNASSIGNED.name))
            .orderBy(
                // HIGH first, then MEDIUM, then LOW; fallback others
                DSL.case_(TICKETS.PRIORITY)
                    .`when`(TicketPriority.HIGH.name, 0)
                    .`when`(TicketPriority.MEDIUM.name, 1)
                    .`when`(TicketPriority.LOW.name, 2)
                    .otherwise(3),
                TICKETS.CREATED_AT.asc()
            )
            .limit(limit)
            .fetch()
    }

    fun assignAgent(ticketId: Long, agentId: Long): Boolean {
        val updated = dsl.update(TICKETS)
            .set(TICKETS.ASSIGNED_AGENT_ID, agentId)
            .set(TICKETS.TICKET_STATUS, TicketStatus.ASSIGNED.name)
            .set(TICKETS.UPDATED_AT, OffsetDateTime.now())
            .where(TICKETS.ID.eq(ticketId))
            .and(TICKETS.ASSIGNED_AGENT_ID.isNull)
            .execute()
        return updated == 1
    }

    fun findHighestPriorityUnassignedTicketForTypes(ticketTypes: List<String>): TicketsRecord? {
        if (ticketTypes.isEmpty()) {
            return null
        }
        return dsl.selectFrom(TICKETS)
            .where(TICKETS.ASSIGNED_AGENT_ID.isNull)
            .and(TICKETS.TICKET_STATUS.eq(TicketStatus.UNASSIGNED.name))
            .and(TICKETS.IS_DELETED.eq(false))
            .and(TICKETS.TICKET_TYPE.`in`(ticketTypes))
            .orderBy(
                // HIGH first (0), then MEDIUM (1), then LOW (2)
                DSL.case_(TICKETS.PRIORITY)
                    .`when`(TicketPriority.HIGH.name, 0)
                    .`when`(TicketPriority.MEDIUM.name, 1)
                    .`when`(TicketPriority.LOW.name, 2)
                    .otherwise(3),
                TICKETS.CREATED_AT.asc()
            )
            .limit(1)
            .forUpdate()
            .skipLocked()
            .fetchOne()
    }
}



package com.vijay.paysecure2.dao

import app.generated.jooq.tables.references.TICKET_AUDIT_LOG
import org.jooq.JSONB
import org.jooq.impl.DefaultDSLContext
import org.springframework.stereotype.Component

@Component
class TicketAuditDao(
    private val dsl: DefaultDSLContext
) {
    fun insertCreate(ticketId: Long, newValueJson: String) {
        dsl.insertInto(
            TICKET_AUDIT_LOG,
            TICKET_AUDIT_LOG.TICKET_ID,
            TICKET_AUDIT_LOG.ACTION_TYPE,
            TICKET_AUDIT_LOG.CURRENT_JSON
        ).values(
            ticketId,
            "CREATE",
            JSONB.valueOf(newValueJson)
        ).execute()
    }

    fun insertStatusChange(ticketId: Long, oldValueJson: String, newValueJson: String) {
        dsl.insertInto(
            TICKET_AUDIT_LOG,
            TICKET_AUDIT_LOG.TICKET_ID,
            TICKET_AUDIT_LOG.ACTION_TYPE,
            TICKET_AUDIT_LOG.PREVIOUS_JSON,
            TICKET_AUDIT_LOG.CURRENT_JSON
        ).values(
            ticketId,
            "STATUS_CHANGE",
            JSONB.valueOf(oldValueJson),
            JSONB.valueOf(newValueJson)
        ).execute()
    }

    fun insertAssignment(ticketId: Long, agentId: Long) {
        dsl.insertInto(
            TICKET_AUDIT_LOG,
            TICKET_AUDIT_LOG.TICKET_ID,
            TICKET_AUDIT_LOG.ACTION_TYPE
        ).values(
            ticketId,
            "ASSIGNMENT"
        ).execute()
    }
}



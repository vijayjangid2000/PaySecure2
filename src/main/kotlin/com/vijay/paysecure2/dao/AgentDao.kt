package com.vijay.paysecure2.dao

import app.generated.jooq.tables.references.AGENT
import org.jooq.impl.DefaultDSLContext
import org.springframework.stereotype.Component

@Component
class AgentDao(
    private val dsl: DefaultDSLContext
) {
    fun findAssignableAgentId(): Long? {
        return dsl
            .select(AGENT.ID)
            .from(AGENT)
            .where(AGENT.IS_DELETED.eq(false))
            .and(AGENT.ENABLED.eq(true))
            .and(AGENT.ON_SHIFT.eq(true))
            .and(AGENT.ASSIGNABLE.eq(true))
            .and(AGENT.ACTIVE_TICKET_COUNT.lt(AGENT.MAX_ACTIVE_TICKETS))
            .orderBy(AGENT.ACTIVE_TICKET_COUNT.asc(), AGENT.ID.asc())
            .limit(1)
            .fetchOne(AGENT.ID)
    }

    fun incrementActiveTicketCount(agentId: Long) {
        dsl
            .update(AGENT)
            .set(AGENT.ACTIVE_TICKET_COUNT, AGENT.ACTIVE_TICKET_COUNT.plus(1))
            .where(AGENT.ID.eq(agentId))
            .execute()
    }

    fun decrementActiveTicketCount(agentId: Long) {
        dsl
            .update(AGENT)
            .set(AGENT.ACTIVE_TICKET_COUNT, AGENT.ACTIVE_TICKET_COUNT.minus(1))
            .where(AGENT.ID.eq(agentId))
            .and(AGENT.ACTIVE_TICKET_COUNT.gt(0))
            .execute()
    }

    fun findAllAvailableAgents(): List<Long> {
        return dsl
            .select(AGENT.ID)
            .from(AGENT)
            .where(AGENT.IS_DELETED.eq(false))
            .and(AGENT.ENABLED.eq(true))
            .and(AGENT.ON_SHIFT.eq(true))
            .and(AGENT.ASSIGNABLE.eq(true))
            .and(AGENT.ACTIVE_TICKET_COUNT.lt(AGENT.MAX_ACTIVE_TICKETS))
            .orderBy(AGENT.ACTIVE_TICKET_COUNT.asc(), AGENT.ID.asc())
            .fetch(AGENT.ID)
            .filterNotNull()
    }

    fun findAvailableAgentWithLock(): Long? {
        return dsl
            .select(AGENT.ID)
            .from(AGENT)
            .where(AGENT.IS_DELETED.eq(false))
            .and(AGENT.ENABLED.eq(true))
            .and(AGENT.ON_SHIFT.eq(true))
            .and(AGENT.ASSIGNABLE.eq(true))
            .and(AGENT.ACTIVE_TICKET_COUNT.lt(AGENT.MAX_ACTIVE_TICKETS))
            .orderBy(AGENT.ACTIVE_TICKET_COUNT.asc(), AGENT.ID.asc())
            .limit(1)
            .forUpdate()
            .skipLocked()
            .fetchOne(AGENT.ID)
    }
}



package com.vijay.paysecure2.dao

import app.generated.jooq.tables.references.AGENT_GROUP
import org.jooq.impl.DefaultDSLContext
import org.springframework.stereotype.Component

@Component
class AgentGroupDao(
    private val dsl: DefaultDSLContext
) {
    fun getTicketTypesForAgent(agentId: Long): List<String> {
        return dsl
            .select(AGENT_GROUP.TICKET_TYPE)
            .from(AGENT_GROUP)
            .where(AGENT_GROUP.AGENT_ID.eq(agentId))
            .and(AGENT_GROUP.IS_DELETED.eq(false))
            .fetch(AGENT_GROUP.TICKET_TYPE).filterNotNull()
    }
}


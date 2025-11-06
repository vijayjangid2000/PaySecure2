package com.vijay.paysecure2.service

import app.generated.jooq.tables.records.TicketsRecord
import com.vijay.paysecure2.dao.AgentDao
import com.vijay.paysecure2.dao.AgentGroupDao
import com.vijay.paysecure2.dao.TicketDao
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.support.TransactionTemplate

@Service
class AgentAssignmentService(
    private val agentDao: AgentDao,
    private val ticketDao: TicketDao,
    private val agentGroupDao: AgentGroupDao,
    private val ticketAuditService: TicketAuditService,
    private val transactionTemplate: TransactionTemplate
) {
    fun findAssignableAgentId(): Long? = agentDao.findAssignableAgentId()

    @Transactional
    fun assignPending(batchSize: Int = 50) {
        val tickets = ticketDao.findUnassignedOrdered(batchSize)
        for (ticket in tickets) {
            val agentId = agentDao.findAssignableAgentId() ?: break
            val assigned = ticketDao.assignAgent(ticket.id!!.toLong(), agentId)
            if (assigned) {
                agentDao.incrementActiveTicketCount(agentId)
                ticketAuditService.logAssignment(ticket.id!!.toLong(), agentId)
            }
        }
    }

    /**
     * Get list of available agent IDs.
     * Available agents are: not deleted, enabled, on shift, assignable, and have capacity.
     */
    fun findAvailableAgents(): List<Long> {
        return agentDao.findAllAvailableAgents()
    }

    /**
     * Get ticket types that an agent can handle based on their agent group.
     */
    fun getAgentTicketTypes(agentId: Long): List<String> {
        return agentGroupDao.getTicketTypesForAgent(agentId)
    }

    /**
     * Find the highest priority unassigned ticket for a given agent.
     * Returns null if no suitable ticket is found.
     */
    fun findBestTicketForAgent(agentId: Long): TicketsRecord? {
        val ticketTypes = getAgentTicketTypes(agentId)
        if (ticketTypes.isEmpty()) {
            return null
        }
        return ticketDao.findHighestPriorityUnassignedTicketForTypes(ticketTypes)
    }

    /**
     * Assign a ticket to an agent atomically.
     * Updates ticket status, increments agent's active ticket count, and logs the assignment.
     * Returns true if assignment was successful, false otherwise.
     */
    fun assignTicketToAgent(ticketId: Long, agentId: Long): Boolean {
        val assigned = ticketDao.assignAgent(ticketId, agentId)
        if (assigned) {
            agentDao.incrementActiveTicketCount(agentId)
            ticketAuditService.logAssignment(ticketId, agentId)
            return true
        }
        return false
    }

    /**
     * Try to assign the best available ticket to a given agent.
     * Returns true if assignment was successful, false otherwise.
     * Note: This method should be called from within a transaction (from tryAssignOneAgent).
     */
    private fun tryAssignAgent(agentId: Long): Boolean {
        val ticket = findBestTicketForAgent(agentId) ?: return false
        return assignTicketToAgent(ticket.id!!.toLong(), agentId)
    }

    /**
     * Main assignment function that processes available agents and assigns them tickets.
     * Agent-driven approach: locks one agent at a time, finds best ticket, and assigns it.
     * Uses row-level locking to ensure concurrent schedulers don't conflict.
     * 
     * @param maxIterations Maximum number of assignment attempts to prevent infinite loops
     * @return Number of tickets successfully assigned
     */
    fun tryAssign(maxIterations: Int = 100): Int {
        var assignmentsCount = 0
        var iterations = 0

        while (iterations < maxIterations) {
            // Use TransactionTemplate to ensure each assignment runs in its own transaction
            // This avoids self-invocation issues with @Transactional
            val assigned = transactionTemplate.execute { 
                tryAssignOneAgent() 
            } ?: false
            
            if (assigned) {
                assignmentsCount++
            } else {
                // No agent available, break
                break
            }
            iterations++
        }

        return assignmentsCount
    }

    /**
     * Try to assign a ticket to one available agent.
     * Locks agent and ticket within the same transaction.
     * Returns true if assignment was successful, false if no agent available.
     * Note: This method should be called through TransactionTemplate to ensure proper transaction handling.
     */
    private fun tryAssignOneAgent(): Boolean {
        // Lock one available agent (within transaction)
        val agentId = agentDao.findAvailableAgentWithLock() ?: return false
        
        // Find and lock ticket, then assign (all within same transaction)
        return tryAssignAgent(agentId)
    }
}


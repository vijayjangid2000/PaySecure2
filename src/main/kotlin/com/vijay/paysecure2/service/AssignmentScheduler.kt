package com.vijay.paysecure2.service

import org.springframework.beans.factory.annotation.Value
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
class AssignmentScheduler(
    private val agentAssignmentService: AgentAssignmentService,
    @Value("\${assignment.batch.size:50}") private val batchSize: Int
) {

    @Scheduled(fixedDelayString = "\${assignment.interval.ms:60000}")
    fun runAssignmentPass() {
        agentAssignmentService.assignPending(batchSize)
    }
}



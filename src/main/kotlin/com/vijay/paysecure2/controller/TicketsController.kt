package com.vijay.paysecure2.controller

import app.generated.api.TicketsApi
import app.generated.models.CreateTicketRequest
import app.generated.models.TicketResponse
import com.vijay.paysecure2.service.TicketService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PathVariable

@RestController
class TicketsController(
    private val ticketService: TicketService
) : TicketsApi {

    override fun createTicket(createTicketRequest: CreateTicketRequest): ResponseEntity<TicketResponse> {
        try {
            val response = ticketService.createTicket(createTicketRequest)
            return ResponseEntity.status(HttpStatus.CREATED).body(response)
        } catch (e: IllegalArgumentException) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, e.message)
        } catch (e: IllegalStateException) {
            throw ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.message)
        }
    }

    override fun resolveTicket(@PathVariable("id") id: Long): ResponseEntity<TicketResponse> {
        try {
            val response = ticketService.resolveTicket(id)
            return ResponseEntity.ok(response)
        } catch (e: IllegalArgumentException) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, e.message)
        } catch (e: NoSuchElementException) {
            throw ResponseStatusException(HttpStatus.NOT_FOUND, e.message)
        } catch (e: IllegalStateException) {
            throw ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.message)
        }
    }

}



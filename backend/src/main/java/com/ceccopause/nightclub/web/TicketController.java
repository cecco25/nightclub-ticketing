package com.ceccopause.nightclub.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ceccopause.nightclub.service.TicketService;
import com.ceccopause.nightclub.web.dto.request.TicketRequest;
import com.ceccopause.nightclub.web.dto.response.TicketResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping(path = "/api/tickets", produces = "application/json")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping
    public List<TicketResponse> allTickets(
            @RequestParam(required = false) Long eventId) {
        return eventId != null ? ticketService.findByEventId(eventId) : ticketService.findAll();
    }

    @GetMapping("/{id}")
    public TicketResponse ticketById(@PathVariable Long id) {
        return ticketService.findById(id);
    }

    @PostMapping(consumes = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public TicketResponse createTicket(@Valid @RequestBody TicketRequest request) {
        return ticketService.create(request);
    }

    @PutMapping(path = "/{id}", consumes = "application/json")
    public TicketResponse updateTicket(@PathVariable Long id, @Valid @RequestBody TicketRequest request) {
        return ticketService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTicket(@PathVariable Long id) {
        ticketService.delete(id);
    }
}

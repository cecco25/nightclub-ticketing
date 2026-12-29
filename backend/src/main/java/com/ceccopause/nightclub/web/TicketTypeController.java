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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ceccopause.nightclub.service.TicketTypeService;
import com.ceccopause.nightclub.web.dto.request.TicketTypeRequest;
import com.ceccopause.nightclub.web.dto.response.TicketTypeResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping(path = "/api/ticket-types", produces = "application/json")
public class TicketTypeController {

    private final TicketTypeService ticketTypeService;

    public TicketTypeController(TicketTypeService ticketTypeService) {
        this.ticketTypeService = ticketTypeService;
    }

    @GetMapping
    public List<TicketTypeResponse> allTicketTypes() {
        return ticketTypeService.findAll();
    }

    @GetMapping("/{id}")
    public TicketTypeResponse ticketTypeById(@PathVariable Long id) {
        return ticketTypeService.findById(id);
    }

    @PostMapping(consumes = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public TicketTypeResponse createTicketType(@Valid @RequestBody TicketTypeRequest request) {
        return ticketTypeService.create(request);
    }

    @PutMapping(path = "/{id}", consumes = "application/json")
    public TicketTypeResponse updateTicketType(@PathVariable Long id, @Valid @RequestBody TicketTypeRequest request) {
        return ticketTypeService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTicketType(@PathVariable Long id) {
        ticketTypeService.delete(id);
    }
}

package com.ceccopause.nightclub.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ceccopause.nightclub.data.EventRepository;
import com.ceccopause.nightclub.data.TicketRepository;
import com.ceccopause.nightclub.data.TicketTypeRepository;
import com.ceccopause.nightclub.domain.Ticket;
import com.ceccopause.nightclub.web.dto.request.TicketRequest;
import com.ceccopause.nightclub.web.dto.response.TicketResponse;

import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional(readOnly = true)
public class TicketService {

        private static final Logger logger = LoggerFactory.getLogger(TicketService.class);

        private final TicketRepository ticketRepository;
        private final EventRepository eventRepository;
        private final TicketTypeRepository ticketTypeRepository;

        public TicketService(TicketRepository ticketRepository, EventRepository eventRepository,
                        TicketTypeRepository ticketTypeRepository) {
                this.ticketRepository = ticketRepository;
                this.eventRepository = eventRepository;
                this.ticketTypeRepository = ticketTypeRepository;
        }

        public List<TicketResponse> findAll() {
                logger.info("Fetching all tickets");

                return ticketRepository.findAll().stream()
                                .map(this::toResponse)
                                .toList();
        }

        public List<TicketResponse> findByEventId(Long eventId) {
                logger.info("Fetching tickets for event id {}", eventId);

                return ticketRepository.findByEventId(eventId).stream()
                                .map(this::toResponse)
                                .toList();
        }

        public TicketResponse findById(Long id) {
                logger.info("Fetching ticket with id {}", id);

                return ticketRepository.findById(id)
                                .map(this::toResponse)
                                .orElseThrow(() -> new EntityNotFoundException("Ticket not found with id: " + id));
        }

        @Transactional
        public TicketResponse create(TicketRequest request) {
                logger.info("Creating ticket for event id {}", request.eventId());

                Ticket ticket = new Ticket();
                ticket.setPrice(request.price());
                ticket.setAvailableQuantity(request.availableQuantity());
                ticket.setStartSaleDate(request.startSaleDate());
                ticket.setEndSaleDate(request.endSaleDate());
                ticket.setEvent(eventRepository.findById(request.eventId())
                                .orElseThrow(() -> new EntityNotFoundException(
                                                "Event not found with id: " + request.eventId())));
                ticket.setTicketType(ticketTypeRepository.findById(request.ticketTypeId())
                                .orElseThrow(
                                                () -> new EntityNotFoundException("TicketType not found with id: "
                                                                + request.ticketTypeId())));

                return toResponse(ticketRepository.save(ticket));
        }

        @Transactional
        public TicketResponse update(Long id, TicketRequest request) {
                logger.info("Updating ticket with id {}", id);

                Ticket ticket = ticketRepository.findById(id)
                                .orElseThrow(() -> new EntityNotFoundException("Ticket not found with id: " + id));
                ticket.setPrice(request.price());
                ticket.setAvailableQuantity(request.availableQuantity());
                ticket.setStartSaleDate(request.startSaleDate());
                ticket.setEndSaleDate(request.endSaleDate());
                ticket.setEvent(eventRepository.findById(request.eventId())
                                .orElseThrow(() -> new EntityNotFoundException(
                                                "Event not found with id: " + request.eventId())));
                ticket.setTicketType(ticketTypeRepository.findById(request.ticketTypeId())
                                .orElseThrow(
                                                () -> new EntityNotFoundException("TicketType not found with id: "
                                                                + request.ticketTypeId())));

                return toResponse(ticketRepository.save(ticket));
        }

        @Transactional
        public void delete(Long id) {
                logger.info("Deleting ticket with id {}", id);

                Ticket ticket = ticketRepository.findById(id)
                                .orElseThrow(() -> new EntityNotFoundException("Ticket not found with id: " + id));

                ticketRepository.delete(ticket);
        }

        private TicketResponse toResponse(Ticket ticket) {
                return new TicketResponse(
                                ticket.getId(),
                                ticket.getPrice(),
                                ticket.getAvailableQuantity(),
                                ticket.getStartSaleDate(),
                                ticket.getEndSaleDate(),
                                ticket.getEvent() != null ? ticket.getEvent().getId() : null,
                                ticket.getEvent() != null ? ticket.getEvent().getName() : null,
                                ticket.getTicketType() != null ? ticket.getTicketType().getId() : null,
                                ticket.getTicketType() != null ? ticket.getTicketType().getName() : null,
                                ticket.getCreatedAt(),
                                ticket.getUpdatedAt());
        }
}

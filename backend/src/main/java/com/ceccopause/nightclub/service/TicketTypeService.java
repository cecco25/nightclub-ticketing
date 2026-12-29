package com.ceccopause.nightclub.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ceccopause.nightclub.data.TicketTypeRepository;
import com.ceccopause.nightclub.domain.TicketType;
import com.ceccopause.nightclub.web.dto.request.TicketTypeRequest;
import com.ceccopause.nightclub.web.dto.response.TicketTypeResponse;

import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional(readOnly = true)
public class TicketTypeService {

    private static final Logger logger = LoggerFactory.getLogger(TicketTypeService.class);

    private final TicketTypeRepository ticketTypeRepository;

    public TicketTypeService(TicketTypeRepository ticketTypeRepository) {
        this.ticketTypeRepository = ticketTypeRepository;
    }

    public List<TicketTypeResponse> findAll() {
        logger.info("Fetching all ticket types");

        return ticketTypeRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public TicketTypeResponse findById(Long id) {
        logger.info("Fetching ticket type with id {}", id);

        return ticketTypeRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("TicketType not found with id: " + id));
    }

    @Transactional
    public TicketTypeResponse create(TicketTypeRequest request) {
        logger.info("Creating ticket type with name '{}'", request.name());

        TicketType ticketType = new TicketType();
        ticketType.setName(request.name());

        return toResponse(ticketTypeRepository.save(ticketType));
    }

    @Transactional
    public TicketTypeResponse update(Long id, TicketTypeRequest request) {
        logger.info("Updating ticket type with id {}", id);

        TicketType ticketType = ticketTypeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("TicketType not found with id: " + id));
        ticketType.setName(request.name());

        return toResponse(ticketTypeRepository.save(ticketType));
    }

    @Transactional
    public void delete(Long id) {
        logger.info("Deleting ticket type with id {}", id);

        TicketType ticketType = ticketTypeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("TicketType not found with id: " + id));

        ticketTypeRepository.delete(ticketType);
    }

    private TicketTypeResponse toResponse(TicketType ticketType) {
        return new TicketTypeResponse(
                ticketType.getId(),
                ticketType.getName(),
                ticketType.getCreatedAt(),
                ticketType.getUpdatedAt());
    }
}

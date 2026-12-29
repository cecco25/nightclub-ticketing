package com.ceccopause.nightclub.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ceccopause.nightclub.data.EventRepository;
import com.ceccopause.nightclub.domain.Event;
import com.ceccopause.nightclub.web.dto.request.EventRequest;
import com.ceccopause.nightclub.web.dto.response.EventResponse;

import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional(readOnly = true)
public class EventService {

    private static final Logger logger = LoggerFactory.getLogger(EventService.class);

    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    public List<EventResponse> findAll() {
        logger.info("Fetching all events");

        return eventRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public EventResponse findById(Long id) {
        logger.info("Fetching event with id {}", id);

        return eventRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("Event not found with id: " + id));
    }

    @Transactional
    public EventResponse create(EventRequest request) {
        logger.info("Creating event with name '{}'", request.name());

        Event event = new Event();
        event.setName(request.name());
        event.setDate(request.date());
        event.setDescription(request.description());
        event.setImageUrl(request.imageUrl());
        if (request.publicationDate() != null) {
            event.setPublicationDate(request.publicationDate());
        }

        return toResponse(eventRepository.save(event));
    }

    @Transactional
    public EventResponse update(Long id, EventRequest request) {
        logger.info("Updating event with id {}", id);

        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Event not found with id: " + id));
        event.setName(request.name());
        event.setDate(request.date());
        event.setDescription(request.description());
        event.setImageUrl(request.imageUrl());
        if (request.publicationDate() != null) {
            event.setPublicationDate(request.publicationDate());
        }

        return toResponse(eventRepository.save(event));
    }

    @Transactional
    public void delete(Long id) {
        logger.info("Deleting event with id {}", id);

        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Event not found with id: " + id));

        eventRepository.delete(event);
    }

    private EventResponse toResponse(Event event) {
        return new EventResponse(
                event.getId(),
                event.getName(),
                event.getDate(),
                event.getDescription(),
                event.getImageUrl(),
                event.getPublicationDate(),
                event.getCreatedAt(),
                event.getUpdatedAt());
    }
}

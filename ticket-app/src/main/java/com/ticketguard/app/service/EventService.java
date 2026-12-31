package com.ticketguard.app.service;

import com.ticketguard.app.dto.EventResponse;
import com.ticketguard.app.dto.SeatResponse;
import com.ticketguard.app.exception.NotFoundException;
import com.ticketguard.app.model.Event;
import com.ticketguard.app.model.SeatStatus;
import com.ticketguard.app.repository.EventRepository;
import com.ticketguard.app.repository.SeatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class EventService {

    private final EventRepository eventRepository;
    private final SeatRepository seatRepository;

    public EventService(EventRepository eventRepository, SeatRepository seatRepository) {
        this.eventRepository = eventRepository;
        this.seatRepository = seatRepository;
    }

    public List<EventResponse> listEvents() {
        return eventRepository.findAll().stream().map(this::toResponse).toList();
    }

    public EventResponse getEvent(Long id) {
        return toResponse(findEvent(id));
    }

    public List<SeatResponse> listSeats(Long eventId) {
        findEvent(eventId);
        return seatRepository.findByEventIdOrderByIdAsc(eventId).stream()
                .map(s -> new SeatResponse(s.getId(), s.getSeatNumber(), s.getStatus()))
                .toList();
    }

    private Event findEvent(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Event " + id + " not found"));
    }

    private EventResponse toResponse(Event e) {
        long free = seatRepository.countByEventIdAndStatus(e.getId(), SeatStatus.AVAILABLE);
        return new EventResponse(e.getId(), e.getName(), e.getVenue(), e.getStartsAt(), free);
    }
}
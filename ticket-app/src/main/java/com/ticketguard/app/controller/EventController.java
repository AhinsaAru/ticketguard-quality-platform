package com.ticketguard.app.controller;

import com.ticketguard.app.dto.EventResponse;
import com.ticketguard.app.dto.SeatResponse;
import com.ticketguard.app.service.EventService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping
    public List<EventResponse> listEvents() {
        return eventService.listEvents();
    }

    @GetMapping("/{id}")
    public EventResponse getEvent(@PathVariable Long id) {
        return eventService.getEvent(id);
    }

    @GetMapping("/{id}/seats")
    public List<SeatResponse> listSeats(@PathVariable Long id) {
        return eventService.listSeats(id);
    }
}
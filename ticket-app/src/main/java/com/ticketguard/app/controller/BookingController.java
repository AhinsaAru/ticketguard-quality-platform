package com.ticketguard.app.controller;

import com.ticketguard.app.dto.BookingRequest;
import com.ticketguard.app.dto.BookingResponse;
import com.ticketguard.app.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping("/api/events/{eventId}/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse book(@PathVariable Long eventId,
                                @Valid @RequestBody BookingRequest request) {
        return bookingService.book(eventId, request);
    }

    @GetMapping("/api/bookings/{reference}")
    public BookingResponse getBooking(@PathVariable String reference) {
        return bookingService.findByReference(reference);
    }
}
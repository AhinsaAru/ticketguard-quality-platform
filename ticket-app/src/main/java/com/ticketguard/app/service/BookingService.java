package com.ticketguard.app.service;

import com.ticketguard.app.dto.BookingRequest;
import com.ticketguard.app.dto.BookingResponse;
import com.ticketguard.app.exception.NotFoundException;
import com.ticketguard.app.exception.SeatUnavailableException;
import com.ticketguard.app.model.Booking;
import com.ticketguard.app.model.Seat;
import com.ticketguard.app.model.SeatStatus;
import com.ticketguard.app.repository.BookingRepository;
import com.ticketguard.app.repository.EventRepository;
import com.ticketguard.app.repository.SeatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class BookingService {

    private final EventRepository eventRepository;
    private final SeatRepository seatRepository;
    private final BookingRepository bookingRepository;

    public BookingService(EventRepository eventRepository, SeatRepository seatRepository,
                          BookingRepository bookingRepository) {
        this.eventRepository = eventRepository;
        this.seatRepository = seatRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional
    public BookingResponse book(Long eventId, BookingRequest request) {
        if (!eventRepository.existsById(eventId)) {
            throw new NotFoundException("Event " + eventId + " not found");
        }
        String seatNumber = request.seatNumber();
        if (seatNumber != null && !seatNumber.isBlank()) {
            return bookSeat(eventId, seatNumber.trim().toUpperCase(), request.customerEmail());
        }
        return bookAnySeat(eventId, request.customerEmail());
    }

    @Transactional(readOnly = true)
    public BookingResponse findByReference(String reference) {
        Booking booking = bookingRepository.findByReference(reference)
                .orElseThrow(() -> new NotFoundException("Booking " + reference + " not found"));
        return toResponse(booking);
    }

    private BookingResponse bookSeat(Long eventId, String seatNumber, String email) {
        Seat seat = seatRepository.findByEventIdAndSeatNumber(eventId, seatNumber)
                .orElseThrow(() -> new NotFoundException(
                        "Seat " + seatNumber + " not found for event " + eventId));
        if (seatRepository.markBookedIfAvailable(seat.getId()) == 0) {
            throw new SeatUnavailableException("Seat " + seatNumber + " is already booked");
        }
        return save(seat, email);
    }

    private BookingResponse bookAnySeat(Long eventId, String email) {
        for (Seat seat : seatRepository.findByEventIdAndStatusOrderByIdAsc(eventId, SeatStatus.AVAILABLE)) {
            // Another buyer may take this seat first; if so, try the next one.
            if (seatRepository.markBookedIfAvailable(seat.getId()) == 1) {
                return save(seat, email);
            }
        }
        throw new SeatUnavailableException("Event " + eventId + " is sold out");
    }

    private BookingResponse save(Seat seat, String email) {
        Booking booking = bookingRepository.save(new Booking(seat, email, newReference()));
        return toResponse(booking);
    }

    private BookingResponse toResponse(Booking b) {
        Seat seat = b.getSeat();
        return new BookingResponse(b.getReference(), seat.getEvent().getId(),
                seat.getSeatNumber(), b.getCustomerEmail(), b.getCreatedAt());
    }

    private String newReference() {
        return "TG-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }
}
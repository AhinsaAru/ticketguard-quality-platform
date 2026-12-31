package com.ticketguard.app.dto;

import java.time.LocalDateTime;

public record BookingResponse(String reference, Long eventId, String seatNumber,
                              String customerEmail, LocalDateTime createdAt) {
}
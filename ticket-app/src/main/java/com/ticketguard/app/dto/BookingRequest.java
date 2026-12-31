package com.ticketguard.app.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// seatNumber is optional: leave it out to get any free seat.
public record BookingRequest(
        @NotBlank @Email @Size(max = 150) String customerEmail,
        @Size(max = 10) String seatNumber) {
}
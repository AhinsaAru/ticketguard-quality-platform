package com.ticketguard.app.dto;

import com.ticketguard.app.model.SeatStatus;

public record SeatResponse(Long id, String seatNumber, SeatStatus status) {
}
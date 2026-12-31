package com.ticketguard.app.dto;

import java.time.LocalDateTime;

public record EventResponse(Long id, String name, String venue,
                            LocalDateTime startsAt, long availableSeats) {
}
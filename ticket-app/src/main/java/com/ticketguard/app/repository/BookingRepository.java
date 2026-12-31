package com.ticketguard.app.repository;

import com.ticketguard.app.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByReference(String reference);

    long countBySeatEventId(Long eventId);
}
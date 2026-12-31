package com.ticketguard.app.repository;

import com.ticketguard.app.model.Seat;
import com.ticketguard.app.model.SeatStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SeatRepository extends JpaRepository<Seat, Long> {

    List<Seat> findByEventIdOrderByIdAsc(Long eventId);

    List<Seat> findByEventIdAndStatusOrderByIdAsc(Long eventId, SeatStatus status);

    Optional<Seat> findByEventIdAndSeatNumber(Long eventId, String seatNumber);

    long countByEventIdAndStatus(Long eventId, SeatStatus status);

    // Books the seat only if it is still AVAILABLE, in one database statement.
    // Returns 1 if this request won the seat, 0 if someone else already took it.
    @Modifying
    @Query("update Seat s set s.status = :booked where s.id = :id and s.status = :available")
    int updateStatusIf(@Param("id") Long id,
                       @Param("booked") SeatStatus booked,
                       @Param("available") SeatStatus available);

    default int markBookedIfAvailable(Long id) {
        return updateStatusIf(id, SeatStatus.BOOKED, SeatStatus.AVAILABLE);
    }
}
package com.ticketguard.app.config;

import com.ticketguard.app.model.Event;
import com.ticketguard.app.model.Seat;
import com.ticketguard.app.repository.EventRepository;
import com.ticketguard.app.repository.SeatRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Creates demo events and seats every time the app starts.
@Component
public class DataSeeder implements CommandLineRunner {

    private final EventRepository eventRepository;
    private final SeatRepository seatRepository;

    public DataSeeder(EventRepository eventRepository, SeatRepository seatRepository) {
        this.eventRepository = eventRepository;
        this.seatRepository = seatRepository;
    }

    @Override
    public void run(String... args) {
        if (eventRepository.count() > 0) {
            return;
        }

        Event jazz = eventRepository.save(
                new Event("Jazz Night", "City Hall Arena", LocalDateTime.of(2027, 2, 14, 19, 0)));
        createSeats(jazz, 2, 10);   // A1-A10, B1-B10 = 20 seats

        Event lastSeats = eventRepository.save(
                new Event("Last Seats Concert", "Riverside Theatre", LocalDateTime.of(2027, 3, 20, 18, 30)));
        createSeats(lastSeats, 1, 10);   // A1-A10 = 10 seats, used by the concurrency test
    }

    private void createSeats(Event event, int rows, int seatsPerRow) {
        List<Seat> seats = new ArrayList<>();
        for (int r = 0; r < rows; r++) {
            char row = (char) ('A' + r);
            for (int n = 1; n <= seatsPerRow; n++) {
                seats.add(new Seat(event, "" + row + n));
            }
        }
        seatRepository.saveAll(seats);
    }
}
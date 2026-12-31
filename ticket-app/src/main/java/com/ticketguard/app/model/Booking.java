package com.ticketguard.app.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings",
        uniqueConstraints = @UniqueConstraint(columnNames = "seat_id"))
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seat_id", nullable = false)
    private Seat seat;

    @Column(name = "customer_email", nullable = false, length = 150)
    private String customerEmail;

    @Column(nullable = false, unique = true, length = 20)
    private String reference;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected Booking() {
    }

    public Booking(Seat seat, String customerEmail, String reference) {
        this.seat = seat;
        this.customerEmail = customerEmail;
        this.reference = reference;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Seat getSeat() { return seat; }
    public String getCustomerEmail() { return customerEmail; }
    public String getReference() { return reference; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
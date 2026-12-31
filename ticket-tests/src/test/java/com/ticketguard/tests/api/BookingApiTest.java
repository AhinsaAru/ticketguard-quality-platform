package com.ticketguard.tests.api;

import com.ticketguard.tests.support.BaseApiTest;
import com.ticketguard.tests.support.DbClient;
import com.ticketguard.tests.support.TestData;
import org.testng.annotations.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

public class BookingApiTest extends BaseApiTest {

    private static final long EVENT_ID = 1;

    @Test(description = "Booking a free seat returns 201 and is saved in the database")
    public void bookingIsSavedInDatabase() {
        String seat = firstAvailableSeat(EVENT_ID);
        String email = TestData.uniqueEmail();

        String reference = given().spec(spec)
                .body(Map.of("customerEmail", email, "seatNumber", seat))
                .when().post("/api/events/{id}/bookings", EVENT_ID)
                .then().statusCode(201)
                .body("eventId", equalTo((int) EVENT_ID))
                .body("seatNumber", equalTo(seat))
                .body("customerEmail", equalTo(email))
                .body("reference", matchesPattern("TG-[0-9A-F]{8}"))
                .extract().path("reference");

        // Do not trust the API response alone: check the database.
        assertEquals(DbClient.seatStatus(EVENT_ID, seat), "BOOKED",
                "Seat " + seat + " should be BOOKED in the database");
        assertEquals(DbClient.bookingCountForSeat(EVENT_ID, seat), 1,
                "Seat " + seat + " should have exactly one booking row");

        DbClient.BookingRow row = DbClient.bookingByReference(reference)
                .orElseThrow(() -> new AssertionError("No booking row for " + reference));
        assertEquals(row.customerEmail(), email, "Saved email should match the request");
        assertEquals(row.seatNumber(), seat, "Saved seat should match the request");
    }

    @Test(description = "Booking the same seat twice returns 409 and keeps one booking")
    public void doubleBookingIsRejected() {
        String seat = firstAvailableSeat(EVENT_ID);
        Map<String, String> first = Map.of("customerEmail", TestData.uniqueEmail(), "seatNumber", seat);
        Map<String, String> second = Map.of("customerEmail", TestData.uniqueEmail(), "seatNumber", seat);

        given().spec(spec).body(first)
                .when().post("/api/events/{id}/bookings", EVENT_ID)
                .then().statusCode(201);

        given().spec(spec).body(second)
                .when().post("/api/events/{id}/bookings", EVENT_ID)
                .then().statusCode(409)
                .body("message", equalTo("Seat " + seat + " is already booked"));

        assertEquals(DbClient.bookingCountForSeat(EVENT_ID, seat), 1,
                "A rejected second booking must not create a second row");
    }

    @Test(description = "A booking can be read back by its reference")
    public void bookingCanBeReadByReference() {
        String email = TestData.uniqueEmail();
        String reference = given().spec(spec)
                .body(Map.of("customerEmail", email))
                .when().post("/api/events/{id}/bookings", EVENT_ID)
                .then().statusCode(201)
                .extract().path("reference");

        given().spec(spec)
                .when().get("/api/bookings/{ref}", reference)
                .then().statusCode(200)
                .body("reference", equalTo(reference))
                .body("customerEmail", equalTo(email));
    }

    @Test(description = "An invalid email returns 400 and saves nothing")
    public void invalidEmailIsRejected() {
        int before = DbClient.totalBookings();

        given().spec(spec)
                .body(Map.of("customerEmail", "not-an-email"))
                .when().post("/api/events/{id}/bookings", EVENT_ID)
                .then().statusCode(400)
                .body("message", containsString("customerEmail"));

        assertEquals(DbClient.totalBookings(), before, "A rejected request must not save a booking");
    }

    @Test(description = "A missing request body returns 400")
    public void missingBodyIsRejected() {
        given().spec(spec)
                .when().post("/api/events/{id}/bookings", EVENT_ID)
                .then().statusCode(400);
    }

    @Test(description = "Booking for an unknown event returns 404")
    public void bookingUnknownEventReturns404() {
        given().spec(spec)
                .body(Map.of("customerEmail", TestData.uniqueEmail()))
                .when().post("/api/events/{id}/bookings", 99999)
                .then().statusCode(404);
    }

    @Test(description = "An unknown booking reference returns 404")
    public void unknownReferenceReturns404() {
        given().spec(spec)
                .when().get("/api/bookings/{ref}", "TG-00000000")
                .then().statusCode(404);
    }
}
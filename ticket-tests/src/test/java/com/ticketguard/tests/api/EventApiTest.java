package com.ticketguard.tests.api;

import com.ticketguard.tests.support.BaseApiTest;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class EventApiTest extends BaseApiTest {

    @Test(description = "GET /api/events returns the seeded events")
    public void listEventsReturnsSeededEvents() {
        given().spec(spec)
                .when().get("/api/events")
                .then().statusCode(200)
                .body("size()", greaterThanOrEqualTo(2))
                .body("name", hasItems("Jazz Night", "Last Seats Concert"));
    }

    @Test(description = "GET /api/events/{id} for an unknown event returns 404")
    public void unknownEventReturns404() {
        given().spec(spec)
                .when().get("/api/events/{id}", 99999)
                .then().statusCode(404)
                .body("message", equalTo("Event 99999 not found"));
    }

    @Test(description = "Jazz Night has 20 seats")
    public void jazzNightHasTwentySeats() {
        given().spec(spec)
                .when().get("/api/events/{id}/seats", 1)
                .then().statusCode(200)
                .body("size()", equalTo(20))
                .body("seatNumber", hasItems("A1", "B10"));
    }

    @Test(description = "Seats of an unknown event return 404")
    public void seatsOfUnknownEventReturn404() {
        given().spec(spec)
                .when().get("/api/events/{id}/seats", 99999)
                .then().statusCode(404);
    }
}
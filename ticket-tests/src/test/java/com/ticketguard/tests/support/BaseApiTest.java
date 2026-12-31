package com.ticketguard.tests.support;

import com.ticketguard.tests.config.TestConfig;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.testng.SkipException;
import org.testng.annotations.BeforeClass;

import java.util.List;

import static io.restassured.RestAssured.given;

public abstract class BaseApiTest {

    protected RequestSpecification spec;

    @BeforeClass(alwaysRun = true)
    public void setUpApi() {
        // Print the full request and response only when a test fails.
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
        spec = new RequestSpecBuilder()
                .setBaseUri(TestConfig.baseUrl())
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .build();
    }

    // Finds a free seat through the API, so tests never depend on fixed seat numbers.
    protected String firstAvailableSeat(long eventId) {
        List<String> free = given().spec(spec)
                .when().get("/api/events/{id}/seats", eventId)
                .then().statusCode(200)
                .extract().jsonPath()
                .getList("findAll { it.status == 'AVAILABLE' }.seatNumber", String.class);
        if (free.isEmpty()) {
            throw new SkipException("No free seats left in event " + eventId
                    + ". Restart the app to reset the demo data.");
        }
        return free.get(0);
    }
}
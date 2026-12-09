package com.platoit.qa.api;

import com.platoit.qa.models.BookingRequest;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class BookingApi extends BaseApiClient {

    private static final String BOOKING_ENDPOINT = "/api/booking";

    public Response createBooking(BookingRequest payload) {
        return given()
                .spec(baseRequestSpec())
                .body(payload)
                .when()
                .post(BOOKING_ENDPOINT)
                .then()
                .extract()
                .response();
    }

    public Response getBookingById(int bookingId, String token) {
        return given()
                .spec(authenticatedRequestSpec(token))
                .pathParam("id", bookingId)
                .when()
                .get(BOOKING_ENDPOINT + "/{id}")
                .then()
                .extract()
                .response();
    }

    public Response getBookingsByRoomId(int roomId, String token) {
        return given()
                .spec(authenticatedRequestSpec(token))
                .queryParam("roomid", roomId)
                .when()
                .get(BOOKING_ENDPOINT)
                .then()
                .extract()
                .response();
    }

    public Response deleteBooking(int bookingId, String token) {
        return given()
                .spec(authenticatedRequestSpec(token))
                .pathParam("id", bookingId)
                .when()
                .delete(BOOKING_ENDPOINT + "/{id}")
                .then()
                .extract()
                .response();
    }
}
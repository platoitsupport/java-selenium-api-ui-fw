package com.platoit.qa.stepdefs;

import com.platoit.qa.api.BookingApi;
import com.platoit.qa.context.ScenarioContext;
import com.platoit.qa.models.BookingRequest;
import com.platoit.qa.models.BookingResponse;
import com.platoit.qa.utils.TestDataFactory;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import org.testng.Assert;

import java.util.concurrent.ThreadLocalRandom;

public class BookingApiSteps {

    private final ScenarioContext context;
    private final BookingApi bookingApi;

    public BookingApiSteps(ScenarioContext context) {
        this.context = context;
        this.bookingApi = new BookingApi();
    }

    @Given("a valid booking payload is prepared for room {int} staying {int} nights")
    public void aValidBookingPayloadIsPrepared(int roomId, int nights) {
        String firstName = TestDataFactory.uniqueGuestFirstName();
        String lastName = TestDataFactory.uniqueGuestLastName();
        String email = TestDataFactory.uniqueEmail(firstName);
        String phone = TestDataFactory.uniquePhone();
        int startOffset = 30 + ThreadLocalRandom.current().nextInt(15, 150);
        String checkIn = TestDataFactory.checkInDate(startOffset);
        String checkOut = TestDataFactory.checkOutDate(startOffset, nights);

        BookingRequest.BookingDates dates = new BookingRequest.BookingDates(checkIn, checkOut);
        BookingRequest payload = new BookingRequest(
                roomId,
                firstName,
                lastName,
                true,
                email,
                phone,
                dates
        );

        context.set("bookingRequest", payload);
    }

    @When("the booking payload is submitted via the booking API")
    public void theBookingPayloadIsSubmittedViaTheBookingApi() {
        BookingRequest payload = context.get("bookingRequest");
        Response response = bookingApi.createBooking(payload);
        context.setLastResponse(response);

        if (response.statusCode() == 200 || response.statusCode() == 201) {
            BookingResponse created = response.as(BookingResponse.class);
            context.set("bookingId", created.getBookingId());
            context.set("createdBooking", created);
        }
    }

    @Then("the booking API response status should be {int}")
    public void theBookingApiResponseStatusShouldBe(int expectedStatus) {
        Response response = context.getLastResponse();
        Assert.assertNotNull(response, "No API response found in ScenarioContext.");
        String location = response.getHeader("Location");
        Assert.assertEquals(
                response.statusCode(),
                expectedStatus,
                "Unexpected HTTP status. Location: " + location + " | Response body: " + response.asString()
        );
    }

    @Then("the created booking details should match the submitted payload")
    public void theCreatedBookingDetailsShouldMatchTheSubmittedPayload() {
        BookingRequest expected = context.get("bookingRequest");
        BookingResponse actual = context.get("createdBooking");

        Assert.assertNotNull(expected, "Submitted BookingRequest missing from ScenarioContext.");
        Assert.assertNotNull(actual, "Deserialized BookingResponse missing from ScenarioContext.");
        Assert.assertTrue(actual.getBookingId() > 0, "Expected positive bookingId.");
        Assert.assertNotNull(actual.getBooking(), "Expected nested booking object in response.");

        BookingRequest actualBooking = actual.getBooking();
        Assert.assertEquals(actualBooking.getRoomId(), expected.getRoomId());
        Assert.assertEquals(actualBooking.getFirstName(), expected.getFirstName());
        Assert.assertEquals(actualBooking.getLastName(), expected.getLastName());
        Assert.assertEquals(actualBooking.isDepositPaid(), expected.isDepositPaid());

        if (actualBooking.getEmail() != null) {
            Assert.assertEquals(actualBooking.getEmail(), expected.getEmail());
        }
        if (actualBooking.getPhone() != null) {
            Assert.assertEquals(actualBooking.getPhone(), expected.getPhone());
        }

        Assert.assertNotNull(actualBooking.getBookingDates(), "Expected bookingdates in response.");
        Assert.assertEquals(actualBooking.getBookingDates().getCheckIn(), expected.getBookingDates().getCheckIn());
        Assert.assertEquals(actualBooking.getBookingDates().getCheckOut(), expected.getBookingDates().getCheckOut());
    }
}
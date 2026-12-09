package com.platoit.qa.stepdefs;

import com.platoit.qa.api.BookingApi;
import com.platoit.qa.config.ConfigManager;
import com.platoit.qa.context.ScenarioContext;
import com.platoit.qa.driver.DriverFactory;
import com.platoit.qa.models.BookingRequest;
import com.platoit.qa.models.BookingResponse;
import com.platoit.qa.pages.HomePage;
import com.platoit.qa.utils.TestDataFactory;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.Assert;

import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class HybridBookingSteps {

    private final ScenarioContext context;
    private final BookingApi bookingApi;
    private HomePage homePage;

    public HybridBookingSteps(ScenarioContext context) {
        this.context = context;
        this.bookingApi = new BookingApi();
    }

    private HomePage homePage() {
        if (homePage == null) {
            homePage = new HomePage(DriverFactory.getDriver());
        }
        return homePage;
    }

    private String boundedGuestEmail() {
        int suffix = ThreadLocalRandom.current().nextInt(1000, 10000);
        String email = "qa" + suffix + "@pm.me";
        Assert.assertTrue(
                email.length() >= 11 && email.length() <= 21,
                "Generated email length must be 11-21 chars, got: " + email + " (" + email.length() + ")"
        );
        return email;
    }

    private String fetchAdminToken() {
        String username = System.getProperty("admin.username", "admin");
        String password = System.getProperty("admin.password", "password");

        Response loginResponse = RestAssured
                .given()
                .baseUri(ConfigManager.getApiBaseUrl())
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(Map.of("username", username, "password", password))
                .when()
                .post("/api/auth/login")
                .then()
                .extract()
                .response();

        Assert.assertEquals(
                loginResponse.statusCode(),
                200,
                "Failed to obtain admin auth token. Status: " + loginResponse.statusCode()
                        + " | Body: " + loginResponse.asString()
        );

        String token = loginResponse.cookie("token");
        if (token == null || token.isBlank()) {
            token = loginResponse.jsonPath().getString("token");
        }
        Assert.assertNotNull(token, "Admin auth token was null in login response.");
        return token;
    }

    @Given("the user opens the booking platform home page")
    public void theUserOpensTheBookingPlatformHomePage() {
        homePage().open();
        Assert.assertTrue(homePage().isLoaded(), "Home page did not load as expected.");
    }

    @When("the user submits a room reservation from the UI with unique guest details")
    public void theUserSubmitsARoomReservationFromTheUiWithUniqueGuestDetails() {
        String firstName = TestDataFactory.uniqueGuestFirstName();
        String lastName = TestDataFactory.uniqueGuestLastName();
        String email = boundedGuestEmail();
        String phone = TestDataFactory.uniquePhone();

        context.set("uiGuestFirstName", firstName);
        context.set("uiGuestLastName", lastName);

        homePage()
                .startFirstRoomBooking()
                .enterGuestDetails(firstName, lastName, email, phone)
                .submitRoomBooking();
    }

    @Then("the UI booking confirmation should be displayed")
    public void theUiBookingConfirmationShouldBeDisplayed() {
        Assert.assertTrue(
                homePage().isBookingConfirmed(),
                "Expected booking confirmation message on the UI."
        );
    }

    @When("a booking for room {int} staying {int} nights is created via API for hybrid verification")
    public void aBookingIsCreatedViaApiForHybridVerification(int roomId, int nights) {
        String firstName = TestDataFactory.uniqueGuestFirstName();
        String lastName = TestDataFactory.uniqueGuestLastName();
        String email = boundedGuestEmail();
        String phone = TestDataFactory.uniquePhone();
        int startOffset = 30 + ThreadLocalRandom.current().nextInt(15, 120);
        String checkIn = TestDataFactory.checkInDate(startOffset);
        String checkOut = TestDataFactory.checkOutDate(startOffset, nights);

        BookingRequest request = new BookingRequest(
                roomId,
                firstName,
                lastName,
                true,
                email,
                phone,
                new BookingRequest.BookingDates(checkIn, checkOut)
        );

        Response response = bookingApi.createBooking(request);
        context.setLastResponse(response);
        Assert.assertTrue(
                response.statusCode() == 200 || response.statusCode() == 201,
                "Failed to create booking via API. Status: " + response.statusCode()
                        + " | Location: " + response.getHeader("Location")
                        + " | Body: " + response.asString()
        );

        BookingResponse created = response.as(BookingResponse.class);
        context.set("bookingId", created.getBookingId());
        context.set("createdBooking", created);
    }

    @Then("the created booking should be retrievable via the booking API")
    public void theCreatedBookingShouldBeRetrievableViaTheBookingApi() {
        Integer bookingId = context.get("bookingId");
        Assert.assertNotNull(bookingId, "No bookingId found in ScenarioContext.");

        String token = fetchAdminToken();
        Response getResponse = bookingApi.getBookingById(bookingId, token);
        context.setLastResponse(getResponse);
        Assert.assertEquals(
                getResponse.statusCode(),
                200,
                "Expected HTTP 200 when fetching booking " + bookingId
                        + " | Body: " + getResponse.asString()
        );
    }
}
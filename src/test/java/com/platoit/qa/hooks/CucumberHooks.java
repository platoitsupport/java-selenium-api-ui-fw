package com.platoit.qa.hooks;

import com.platoit.qa.api.AuthApi;
import com.platoit.qa.api.BookingApi;
import com.platoit.qa.context.ScenarioContext;
import com.platoit.qa.driver.DriverFactory;
import com.platoit.qa.utils.AllureHelper;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

public class CucumberHooks {

    private final ScenarioContext context;
    private final AuthApi authApi;
    private final BookingApi bookingApi;

    public CucumberHooks(ScenarioContext context) {
        this.context = context;
        this.authApi = new AuthApi();
        this.bookingApi = new BookingApi();
    }

    @Before("@ui or @hybrid")
    public void setUpBrowser() {
        DriverFactory.initDriver();
    }

    @After
    public void tearDown(Scenario scenario) {
        try {
            if (scenario.isFailed()) {
                AllureHelper.attachText(
                        "Failed Scenario Summary",
                        "Scenario: " + scenario.getName() + "\nStatus: " + scenario.getStatus()
                );
                try {
                    AllureHelper.attachScreenshot(
                            DriverFactory.getDriver(),
                            "Failure Screenshot - " + scenario.getName()
                    );
                } catch (IllegalStateException ignored) {
                    // Pure API scenario has no initialized WebDriver
                }
            }
            cleanupCreatedBookingIfPresent();
        } finally {
            DriverFactory.quitDriver();
            context.clear();
        }
    }

    private void cleanupCreatedBookingIfPresent() {
        if (!context.contains("bookingId")) {
            return;
        }
        Integer bookingId = context.get("bookingId");
        if (bookingId == null || bookingId <= 0) {
            return;
        }
        try {
            String token = context.contains("authToken")
                    ? context.get("authToken")
                    : authApi.createDefaultAdminToken();
            bookingApi.deleteBooking(bookingId, token);
        } catch (Exception e) {
            AllureHelper.attachText(
                    "Cleanup Warning",
                    "Could not delete test booking " + bookingId + ": " + e.getMessage()
            );
        }
    }
}
package com.platoit.qa.pages;

import com.platoit.qa.config.ConfigManager;
import com.platoit.qa.utils.TestDataFactory;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.stream.Collectors;

public class HomePage extends BasePage {

    // Landing & Room Reservation Locators
    private final By heroHeading = By.cssSelector("h1, .hero h1, .display-4");
    private final By bookNowButtons = By.xpath(
            "//a[normalize-space()='Book now' or contains(normalize-space(),'Book now') or contains(normalize-space(),'Book this room')] | //button[contains(normalize-space(),'Book now') or contains(normalize-space(),'Book this room')]"
    );
    private final By reserveNowButton = By.xpath("//button[normalize-space()='Reserve Now' or contains(normalize-space(),'Reserve Now')]");

    // Next.js Error Boundary Locators ("This page couldn't load")
    private final By pageCrashHeading = By.xpath("//*[contains(normalize-space(),\"This page couldn't load\") or contains(normalize-space(),'This page couldn’t load')]");
    private final By reloadPageButton = By.xpath("//button[normalize-space()='Reload']");

    // Guest Booking Form & Confirmation Locators
    private final By firstNameInput = By.cssSelector("input.room-firstname, input[name='firstname']");
    private final By lastNameInput = By.cssSelector("input.room-lastname, input[name='lastname']");
    private final By emailInput = By.cssSelector("input.room-email, input[name='email']");
    private final By phoneInput = By.cssSelector("input.room-phone, input[name='phone']");
    private final By bookingConfirmationHeading = By.xpath(
            "//*[self::h2 or self::h3 or self::div][contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'booking confirmed') " +
                    "or contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'booking successful') " +
                    "or contains(translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'reservation confirmed')]"
    );
    private final By returnHomeLink = By.xpath("//a[contains(normalize-space(),'Return home') or contains(normalize-space(),'Return Home')]");
    private final By validationErrorItems = By.xpath(
            "//li[contains(text(),'size must be between 11 and 21')] | //div[contains(@class,'alert') and string-length(normalize-space()) > 0]"
    );

    // Contact Form Locators (Fallback / Smoke Verification)
    private final By contactNameInput = By.cssSelector("input[data-testid='ContactName'], #name");
    private final By contactEmailInput = By.cssSelector("input[data-testid='ContactEmail'], #email");
    private final By contactPhoneInput = By.cssSelector("input[data-testid='ContactPhone'], #phone");
    private final By contactSubjectInput = By.cssSelector("input[data-testid='ContactSubject'], #subject");
    private final By contactMessageInput = By.cssSelector("textarea[data-testid='ContactDescription'], #description");
    private final By submitContactButton = By.cssSelector("#submitContact, button[type='submit']");
    private final By contactSuccessMessage = By.xpath("//*[contains(normalize-space(),'Thanks for getting in touch')]");

    private String lastFirstName;
    private String lastLastName;
    private String lastEmail;
    private String lastPhone;

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open() {
        driver.get(ConfigManager.getUiBaseUrl());
        recoverIfPageCrashed();
        waitForVisible(heroHeading);
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(heroHeading);
    }

    public HomePage startFirstRoomBooking() {
        click(bookNowButtons);
        recoverIfPageCrashed();

        // Replace default today/tomorrow query dates with non-overlapping future dates to avoid 409 UI crashes
        String currentUrl = driver.getCurrentUrl();
        if (currentUrl != null && currentUrl.contains("/reservation/")) {
            String baseReservationPath = currentUrl.split("\\?")[0];
            int offset = TestDataFactory.futureCheckInOffsetDays();
            String checkIn = TestDataFactory.checkInDate(offset);
            String checkOut = TestDataFactory.checkOutDate(offset, 2);
            driver.get(baseReservationPath + "?checkin=" + checkIn + "&checkout=" + checkOut);
            recoverIfPageCrashed();
        }

        click(reserveNowButton);
        return this;
    }

    public HomePage enterGuestDetails(String firstName, String lastName, String email, String phone) {
        this.lastFirstName = firstName;
        this.lastLastName = lastName;
        this.lastEmail = email;
        this.lastPhone = phone;

        type(firstNameInput, firstName);
        type(lastNameInput, lastName);
        type(emailInput, email);
        type(phoneInput, phone);
        return this;
    }

    public HomePage submitRoomBooking() {
        click(reserveNowButton);
        if (isPageCrashed() && lastFirstName != null) {
            recoverWithFreshDatesAndResubmit();
        }
        return this;
    }

    public boolean isBookingConfirmed() {
        if (isPageCrashed() && lastFirstName != null) {
            recoverWithFreshDatesAndResubmit();
        }

        boolean confirmed = isDisplayed(bookingConfirmationHeading);
        if (!confirmed) {
            List<WebElement> errors = driver.findElements(validationErrorItems).stream()
                    .filter(WebElement::isDisplayed)
                    .collect(Collectors.toList());
            if (!errors.isEmpty()) {
                String errorText = errors.stream()
                        .map(e -> e.getText().trim())
                        .filter(s -> !s.isEmpty())
                        .collect(Collectors.joining("; "));
                if (!errorText.isEmpty()) {
                    throw new AssertionError("UI booking error shown on page: " + errorText);
                }
            }
        }
        return confirmed;
    }

    public HomePage returnHomeAfterBooking() {
        click(returnHomeLink);
        recoverIfPageCrashed();
        waitForVisible(heroHeading);
        return this;
    }

    private boolean isPageCrashed() {
        return !driver.findElements(pageCrashHeading).isEmpty()
                && driver.findElements(pageCrashHeading).get(0).isDisplayed();
    }

    private void recoverIfPageCrashed() {
        for (int attempt = 0; attempt < 2; attempt++) {
            if (!isPageCrashed()) {
                return;
            }
            List<WebElement> reloadButtons = driver.findElements(reloadPageButton);
            if (!reloadButtons.isEmpty() && reloadButtons.get(0).isDisplayed()) {
                reloadButtons.get(0).click();
            } else {
                driver.navigate().refresh();
            }
        }
    }

    private void recoverWithFreshDatesAndResubmit() {
        String currentUrl = driver.getCurrentUrl();
        String baseReservationPath = (currentUrl != null && currentUrl.contains("/reservation/"))
                ? currentUrl.split("\\?")[0]
                : ConfigManager.getUiBaseUrl().replaceAll("/$", "") + "/reservation/1";

        int freshOffset = TestDataFactory.futureCheckInOffsetDays();
        String checkIn = TestDataFactory.checkInDate(freshOffset);
        String checkOut = TestDataFactory.checkOutDate(freshOffset, 2);

        driver.get(baseReservationPath + "?checkin=" + checkIn + "&checkout=" + checkOut);
        recoverIfPageCrashed();
        click(reserveNowButton);
        enterGuestDetails(lastFirstName, lastLastName, lastEmail, lastPhone);
        click(reserveNowButton);
    }

    public HomePage submitContactInquiry(String name, String email, String phone, String subject, String message) {
        type(contactNameInput, name);
        type(contactEmailInput, email);
        type(contactPhoneInput, phone);
        type(contactSubjectInput, subject);
        type(contactMessageInput, message);
        click(submitContactButton);
        return this;
    }

    public boolean isContactConfirmationDisplayed() {
        return isDisplayed(contactSuccessMessage);
    }
}
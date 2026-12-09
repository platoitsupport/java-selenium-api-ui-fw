package com.platoit.qa.utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

public final class TestDataFactory {

    private static final DateTimeFormatter ISO_DATE = DateTimeFormatter.ISO_LOCAL_DATE;

    private TestDataFactory() {
        // Utility class
    }

    public static String uniqueGuestFirstName() {
        int suffix = ThreadLocalRandom.current().nextInt(1000, 9999);
        return "PlatoGuest" + suffix;
    }

    public static String uniqueGuestLastName() {
        int suffix = ThreadLocalRandom.current().nextInt(1000, 9999);
        return "Test" + suffix;
    }

    public static String uniqueEmail(String firstName) {
        int suffix = ThreadLocalRandom.current().nextInt(1000, 10000);
        // Example: "qa1234@pm.me" -> 12 chars (strictly within 11-21)
        String email = "qa" + suffix + "@pm.me";
        if (email.length() < 11 || email.length() > 21) {
            throw new IllegalStateException("Generated email outside 11-21 char range: " + email);
        }
        return email;
    }

    public static String uniquePhone() {
        // 11-digit phone number (within the required 11-21 character size constraint)
        long number = ThreadLocalRandom.current().nextLong(90000000000L, 99999999999L);
        String phone = String.valueOf(number);
        if (phone.length() < 11 || phone.length() > 21) {
            throw new IllegalStateException("Generated phone outside 11-21 char range: " + phone);
        }
        return phone;
    }

    public static int futureCheckInOffsetDays() {
        return 30 + ThreadLocalRandom.current().nextInt(15, 180);
    }

    public static String checkInDate(int daysFromNow) {
        return LocalDate.now().plusDays(Math.max(1, daysFromNow)).format(ISO_DATE);
    }

    public static String checkOutDate(int checkInDaysFromNow, int nights) {
        int start = Math.max(1, checkInDaysFromNow);
        int stayLength = Math.max(1, nights);
        return LocalDate.now().plusDays(start + stayLength).format(ISO_DATE);
    }
}
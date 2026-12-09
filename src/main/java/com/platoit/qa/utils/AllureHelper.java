package com.platoit.qa.utils;

import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

public final class AllureHelper {

    private AllureHelper() {
        // Utility class
    }

    public static void attachScreenshot(WebDriver driver, String name) {
        if (driver == null) {
            return;
        }
        try {
            byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment(name, "image/png", new ByteArrayInputStream(screenshot), ".png");
        } catch (Exception e) {
            attachText("Screenshot Capture Error", "Unable to capture screenshot: " + e.getMessage());
        }
    }

    public static void attachJson(String name, String jsonContent) {
        if (jsonContent == null || jsonContent.isBlank()) {
            return;
        }
        Allure.addAttachment(name, "application/json", new ByteArrayInputStream(jsonContent.getBytes(StandardCharsets.UTF_8)), ".json");
    }

    public static void attachText(String name, String textContent) {
        if (textContent == null || textContent.isBlank()) {
            return;
        }
        Allure.addAttachment(name, "text/plain", new ByteArrayInputStream(textContent.getBytes(StandardCharsets.UTF_8)), ".txt");
    }
}
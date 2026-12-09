@hybrid @booking
Feature: Hybrid UI and API Room Booking Flow

  @ui
  Scenario: Submit a room reservation from the booking platform UI
    Given the user opens the booking platform home page
    When the user submits a room reservation from the UI with unique guest details
    Then the UI booking confirmation should be displayed

  Scenario: Create a booking via API and verify retrieval end-to-end
    Given the user opens the booking platform home page
    When a booking for room 1 staying 2 nights is created via API for hybrid verification
    Then the created booking should be retrievable via the booking API
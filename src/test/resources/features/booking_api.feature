@api @booking
Feature: Booking API Lifecycle on Restful-Booker Platform

  Scenario Outline: Create and verify a room booking via REST API
    Given a valid booking payload is prepared for room <roomId> staying <nights> nights
    When the booking payload is submitted via the booking API
    Then the booking API response status should be 201
    And the created booking details should match the submitted payload

    Examples:
      | roomId | nights |
      | 1      | 2      |
      | 2      | 3      |
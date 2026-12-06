@api @smoke
Feature: Booking API
 Scenario: Create and retrieve
  Given I create a booking
  When I retrieve the booking
  Then the booking name is "Jim"
 Scenario: Partial update
  Given I create a booking
  When I update the booking name
  Then the booking name is "Jane"
 Scenario: Full update
  Given I create a booking
  When I replace the booking
  Then the booking name is "Jane"

@hybrid @integration
Feature: Verify a booking across the browser and REST API
  @api-to-ui
  Scenario: A browser independently retrieves a booking created by REST Assured
    Given I create a booking
    When I open the booking in the browser fixture
    Then the browser displays the booking created by the API

  @ui-to-api
  Scenario: REST Assured retrieves the booking submitted in the browser
    Given I submit a new booking through the browser
    When I retrieve the booking
    Then the API returns the booking submitted in the browser

  @round-trip
  Scenario: A browser refresh shows an API update to the same booking
    Given I submit a new booking through the browser
    And the browser shows the current booking
    When I update the booking name
    Then the booking name is "Jane"
    When I refresh the booking in the browser
    Then the browser shows the current booking

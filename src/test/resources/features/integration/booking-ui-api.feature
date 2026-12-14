@integration
Feature: Read an API booking in a browser
  Scenario: A browser independently retrieves a booking created by REST Assured
    Given I create a booking
    When I open the booking in the browser fixture
    Then the browser displays the booking created by the API

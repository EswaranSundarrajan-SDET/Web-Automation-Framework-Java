@web @smoke
Feature: Login
 Scenario: Valid credentials
  Given the login page is open
  When I login with "tomsmith" and "SuperSecretPassword!"
  Then the message contains "You logged into a secure area!"
 Scenario: Invalid credentials
  Given the login page is open
  When I login with "invalid" and "invalid"
  Then the message contains "Your username is invalid!"

Feature: Framework quality checks
 @web
 Scenario: Recover a missing primary locator
  Given I open the framework validation fixture
  Then fallback locators recover the target
 @web
 Scenario: Validate radio and open shadow DOM
  Given I open the framework validation fixture
  Then radio and shadow controls work
 @web @accessibility
 Scenario: Accessibility audit
  Given I open the framework validation fixture
  Then the fixture passes axe accessibility checks
 @visual
 Scenario: Compare a browser-specific approved baseline
  Given I open the framework validation fixture
  Then the fixture matches its approved visual baseline

 @web
 Scenario: Validate advanced controls
  Given I open the framework validation fixture
  Then date autocomplete and slider controls work
 @grid-download
 Scenario: Validate managed Grid download
  Given I open the framework validation fixture
  Then the Grid download contains the expected content

 @visual-candidate
 Scenario: Capture candidate for human approval
  Given I open the framework validation fixture
  Then I capture a visual baseline candidate

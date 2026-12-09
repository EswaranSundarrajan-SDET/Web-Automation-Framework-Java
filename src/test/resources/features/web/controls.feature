@web
Feature: Reusable web controls
 Scenario Outline: Validate <control>
  Given I open the demo control page "<path>"
  Then the "<control>" control works
 Examples:
 | control | path |
 | checkbox | checkboxes |
 | dropdown | dropdown |
 | alert | javascript_alerts |
 | window | windows |
 | frame | iframe |
 | dynamic | dynamic_loading/1 |
 | hover | hovers |
 | table | tables |
 | keyboard | key_presses |
 | upload | upload |

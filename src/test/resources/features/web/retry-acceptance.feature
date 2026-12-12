@retry-acceptance @retryable
Feature: Scenario retry acceptance
 Scenario: Retry a deliberately transient failure
  Then the retry acceptance probe succeeds on its second attempt

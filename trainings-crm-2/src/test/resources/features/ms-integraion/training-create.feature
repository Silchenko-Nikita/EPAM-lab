@it
Feature: Training creation action via REST

  Background:
    Given Tables are cleaned

  Scenario: Create training via REST of crm
    When I add training to crm
    Then training eventually appears in aggregator
#    And there is trainee entity in DB with corresponding values
#    And there is relevant trainee that can be got via REST being authorized
#    And I get 200 response status code

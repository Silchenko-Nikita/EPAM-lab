@component
Feature: Trainer creation action via REST

  Background:
    Given Tables are cleaned

  Scenario: Create trainer via REST
    When I post data to create trainer
    Then I get 201 response status code
    And there is trainer entity in DB with corresponding values
    And there is relevant trainer that can be got via REST being authorized
    And I get 200 response status code

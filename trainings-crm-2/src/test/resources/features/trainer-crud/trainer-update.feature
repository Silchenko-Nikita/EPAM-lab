@component
Feature: Trainer update action via REST

  Background:
    Given Tables are cleaned

  Scenario: Update trainer via REST
    When I update existing trainer via REST being authorized with valid=true values
    Then I get 200 response status code
    And there is trainer entity in DB with corresponding (updated) values

  Scenario: Failed update trainer via REST
    When I update existing trainer via REST being authorized with valid=false values
    Then I get 400 response status code
    And there is trainer entity in DB with corresponding (not updated) values

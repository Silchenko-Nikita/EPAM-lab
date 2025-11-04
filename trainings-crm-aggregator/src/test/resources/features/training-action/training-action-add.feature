@component
Feature: Training creation action via REST

  Background:
    Given Tables are cleaned

  Scenario: Create training via REST
    When I post a training action with action type "ADD" with valid auth token
    Then I get 201 response status code
    And there are training and trainer entities in DB with corresponding values
    And there is relevant training duration statistics for the trainer can be got via REST
    And I get 200 response status code

  Scenario: Unauthorized
    When I post a training action with action type "ADD" with invalid auth token
    Then I get 401 response status code
    And there are no training and trainer entities in DB

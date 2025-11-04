@component
Feature: Trainee creation action via REST

  Background:
    Given Tables are cleaned

  Scenario: Create trainee via REST
    When I post data to create trainee
    Then I get 201 response status code
    And there is trainee entity in DB with corresponding values
    And there is relevant trainee that can be got via REST being authorized
    And I get 200 response status code

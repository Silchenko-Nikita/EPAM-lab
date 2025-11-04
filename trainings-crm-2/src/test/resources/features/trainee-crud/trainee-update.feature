@component
Feature: Trainee update action via REST

  Background:
    Given Tables are cleaned

  Scenario: Update trainee via REST
    When I update existing trainee via REST being authorized with valid=true values
    Then I get 200 response status code
    And there is trainee entity in DB with corresponding (updated) values

  Scenario: Failed update trainee via REST
    When I update existing trainee via REST being authorized with valid=false values
    Then I get 400 response status code
    And there is trainee entity in DB with corresponding (not updated) values

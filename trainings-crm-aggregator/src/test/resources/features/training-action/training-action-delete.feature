@component
Feature: Training deletion action via REST

  Background:
    Given Tables are cleaned

  Scenario Outline: Delete existing training via REST
    And a training exists for username "John.Doe" at "<datetime>" with duration 90
    When I post a training action with action type "DELETE" with valid auth token for username "John.Doe" at "<datetime>"
    Then I get 200 response status code
    And training for username "John.Doe" at "<datetime>" is absent in DB
    Examples:
      | datetime           |
      | 2025-10-03T12:00   |

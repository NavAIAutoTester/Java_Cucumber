@junit-only
Feature: JUnit Cucumber runner only
  This feature is wired only to CucumberJUnitRunner so TestNG does not duplicate it.

  Scenario: Add with JUnit assertion
    When JUnit demo adds 2 and 3
    Then JUnit demo result is 5

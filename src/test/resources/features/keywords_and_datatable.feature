Feature: Keywords and Data Tables
  Demonstrates Given / When / Then / And / But and tabular data.

  Scenario: Register users from a table
    Given the following users exist:
      | username | email            |
      | alice    | alice@mail.test  |
      | bob      | bob@mail.test    |
    And user "alice" is active
    And the user belongs to group "beta"
    Then the profile should show email "alice@mail.test"
    But the user should not be locked

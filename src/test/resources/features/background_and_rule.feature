Feature: Background and Rule
  Background runs before each Scenario (not before each Rule's examples).

  Background:
    Given the shop backend is available

  Rule: Only logged-in customers see history

    Scenario: View order history
      Given I am a logged-in customer
      When I request my order history
      Then I should see at least 1 past orders

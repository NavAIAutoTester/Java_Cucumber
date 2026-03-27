Feature: Calculator
  As a tester
  I want to exercise Scenario Outline and Examples
  So that parameterized Gherkin is demonstrated

  Scenario Outline: Add two numbers via outline
    Given calculator is reset
    And I have entered <a> into the calculator
    When I press add
    And I have entered <b> into the calculator
    When I press add
    Then the result should be <sum> on the screen

    Examples:
      | a | b | sum |
      | 1 | 1 |  2  |
      | 2 | 3 |  5  |

  Scenario: Multiply after entering operand (single scenario)
    Given calculator is reset
    Given I have entered 4 into the calculator
    When I multiply by 3
    Then the result should be 12 on the screen

Feature: Tags and hook ordering
  Tags filter scenarios and can trigger @Before/@After hooks.

  @smoke @needs_clean_context
  Scenario: Tagged scenario runs extra @Before
    Given calculator is reset
    When I multiply by 1
    Then the result should be 0 on the screen

  @wip
  Scenario: Work in progress (excluded from default runs)
    Given calculator is reset
    Then the result should be 99 on the screen

Feature: Scenario Outline and Doc String
  * keyword wraps multi-line text passed to a step definition.

  Scenario Outline: Product catalog snippets
    Given product "<name>" costs <price> cents
    Given promo code is:
      """
      SAVE-<code> on <name> — limited time
      """
    Then displayed description should contain "<code>"

    Examples:
      | name  | price | code |
      | Mocha |  350  | TEN  |
      | Latte |  400  | FIVE |

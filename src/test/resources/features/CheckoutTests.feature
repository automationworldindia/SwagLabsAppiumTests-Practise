Feature: This feature deals with all checkout scenarios for the application under test

  @Checkout-001
  Scenario Outline: [Checkout-001] Validate user able to checkout single product
    Given System reads data from sheet '<Sheet-Name>' for '<Test-Case-Id>'
    And User logs in with given credentials
    Then User validates the banner 'PRODUCTS' is displayed
    Then User selects desired product from Products Page
    And User clicks on cart button
    And User validates navigation to cart page.
    Then User validates product displayed on cart page.
    And User clicks on checkout button.
    And User validates navigation to cart page.
    Then User enters his details for checkout.

    Examples:
      | Sheet-Name    | Test-Case-Id |
      | CheckoutTests | Checkout-001 |
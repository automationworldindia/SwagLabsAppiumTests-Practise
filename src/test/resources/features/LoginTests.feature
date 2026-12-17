Feature: This feature deals with all login scenarios for the application under test

  @Login001 @sanity @regression
  Scenario Outline: [Login-001] Verify user is able to login using valid credentials
    Given System reads data from sheet '<Sheet-Name>' for '<Test-Case-Id>'
    When User logs in with given credentials
    Then User validates the banner 'PRODUCTS' is displayed

    Examples:
      | Sheet-Name | Test-Case-Id |
      | LoginTests | Login-001    |
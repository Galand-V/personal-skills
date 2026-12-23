# Template: Feature file
# Generated dynamically per controller
#
# Naming: <domain>.feature
# Location: src/test/resources/features/<domain>.feature
#
# Note: authentication is handled automatically by Authentication.java's @Before hook —
# no explicit "Given I am authenticated" step is needed in scenarios.
#
# Example output for ProductController:
#
@product
Feature: Product API

  @happy-path
  Scenario: I can get a product by ID
    When I can get product for id "12345"
    Then the status code returned is 200
    And the response field "isEqualTo" the following value
      | id   | 12345           |
      | name | Example Product |

  @happy-path
  Scenario: I can create a product with basic data
    When I can create a product with :
      | name  | productName |
      | brand | nike        |
      | price | 19          |
      | size  | M           |
      | zones | ZONE_EU     |
    Then the status code returned is 200

  @error
  Scenario: I cannot get a product by ID that does not exist
    When I can get product for id "99999"
    Then the status code returned is 404 and error message is "Product not found"

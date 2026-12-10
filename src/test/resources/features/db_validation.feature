# End-to-end: UI action + database validation in one scenario (no browser for DB steps)
@db @regression
Feature: UI + DB validation

  Background:
    Given the bookings table is ready

  Scenario: Logged in user and booking exists in database
    Given the user is logged in as "standard_user"
    And a booking is stored in the database for "Sarat" with total price 250
    Then the products page should be displayed
    And the database has a booking for "Sarat" with total price 250

  Scenario Outline: Bookings stored with different prices
    Given a booking is stored in the database for "<name>" with total price <price>
    Then the database has a booking for "<name>" with total price <price>

    Examples:
      | name  | price |
      | Ravi  | 100   |
      | Priya | 500   |

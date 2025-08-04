Feature: User Management API

  Background:
    Given the application is running

  Scenario: User registration with valid data
    When I register a new user with the following details:
      | name     | email                | password    | gender |
      | John Doe | john.doe@example.com | password123 | MALE   |
    Then the registration should be successful
    And the response should contain user details
    And the user should have an IP address and country

  Scenario: User registration with duplicate email
    Given a user exists with email "existing@example.com"
    When I register a new user with email "existing@example.com"
    Then the registration should fail with duplicate email error

  Scenario: User login with valid credentials
    Given a user exists with email "john.doe@example.com" and password "password123"
    When I login with email "john.doe@example.com" and password "password123"
    Then the login should be successful
    And the response should contain user details

  Scenario: User login with invalid credentials
    When I login with email "invalid@example.com" and password "wrongpassword"
    Then the login should fail with invalid credentials error

  Scenario: Admin can get all users
    Given I am authenticated as an admin
    And there are multiple users in the system
    When I request all users
    Then I should receive a list of all users

  Scenario: Non-admin cannot get all users
    Given I am authenticated as a regular user
    When I request all users as regular user
    Then I should receive an unauthorized error

  Scenario: Admin can delete a user
    Given I am authenticated as an admin
    And a user exists with email "todelete@example.com"
    When I delete the user with email "todelete@example.com"
    Then the user should be deleted successfully

  Scenario: Non-admin cannot delete a user
    Given I am authenticated as a regular user
    And a user exists with email "todelete2@example.com"
    When I delete the user with email "todelete2@example.com" as regular user
    Then I should receive an unauthorized error

  Scenario: Delete non-existing user
    Given I am authenticated as an admin
    When I delete the user with email "nonexisting@example.com"
    Then I should receive a user not found error
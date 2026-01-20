Feature: Amazon product validation

  Scenario: Validate iPhone product
    Given user is on Amazon home page
    When user searches for iPhone
    And user opens iPhone product
    Then verify details for iPhone

  Scenario: Validate Samsung Galaxy product
    Given user is on Amazon home page
    When user searches for Samsung Galaxy
    And user opens Samsung product
    Then verify details for Samsung

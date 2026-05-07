@login
Feature: User login on SauceDemo

  Background:
    Given the user is on the SauceDemo login page

  @valid_login_from_json @dataFile:env/{env}/data/loginData.json @users:all
  Scenario: Login with all valid credentials from JSON file
    When the user logs in with username "${username}" and password "${password}"
    Then user should see the dashboard header text "Products"
    Then user print address information from "${address}" section of the data file

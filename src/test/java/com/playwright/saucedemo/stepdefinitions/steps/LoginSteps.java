package com.playwright.saucedemo.stepdefinitions.steps;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.playwright.saucedemo.models.User;
import com.playwright.saucedemo.pages.login.LoginPage;
import com.playwright.saucedemo.stepdefinitions.hooks.Hooks;
import com.playwright.saucedemo.utilities.JsonDataReader;
import com.playwright.saucedemo.utilities.TestContext;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

import java.io.IOException;
import java.util.Map;

public class LoginSteps {

    // Cucumber requires a public zero-arg constructor
    public LoginSteps() {
    }

    private TestContext context() {
        return Hooks.getTestContext();
    }

    private Page page() {
        return context().getPage();
    }

    private LoginPage loginPage() {
        return context().getLoginPage();
    }

    @Given("the user is on the SauceDemo login page")
    public void the_user_is_on_the_SauceDemo_login_page() {
        String baseUrl = System.getProperty("baseUrl", "https://www.saucedemo.com/");
        loginPage().open(baseUrl);
        Assert.assertTrue(loginPage().isLoginButtonVisible(), "Login button should be visible");
    }

    @When("the user logs in with username {string} and password {string}")
    public void the_user_logs_in_with_username_and_password(String username, String password) throws IOException {
        // Check if parameters contain placeholders like ${username} and ${password}
        if (username.startsWith("${") && username.endsWith("}")) {
            Map<String, Object> testData = JsonDataReader.getTestData();
            Assert.assertNotNull(testData,
                    "ThreadLocal test data is empty. Ensure Hooks.setUp loaded JSON row before steps execution.");

            User user = JsonDataReader.getUserFromTestData();
            if (user == null) {
                throw new IllegalStateException("Unable to map current ThreadLocal test data row to User model");
            }
            
            context().setCurrentUser(user);

            System.out.println("\n========== Credentials from JSON ==========");
            System.out.println("Username: " + user.getUsername());
            System.out.println("Password: " + user.getPassword());
            System.out.println("==========================================\n");

            loginPage().loginAs(user.getUsername(), user.getPassword());
        } else {
            // Use provided credentials directly
            User user = new User();
            user.setUsername(username);
            user.setPassword(password);
            context().setCurrentUser(user);
            
            System.out.println("\n========== Login with provided credentials ==========");
            System.out.println("Username: " + username);
            System.out.println("Password: " + password);
            System.out.println("====================================================\n");
            
            loginPage().loginAs(username, password);
        }
    }

    @When("the user logs in with first user from JSON file")
    public void the_user_logs_in_with_first_user_from_JSON_file() throws IOException {
        String dataFilePath = context().getDataFilePath();
        User user;

        if (dataFilePath != null && !dataFilePath.isEmpty()) {
            user = JsonDataReader.getFirstUserFromFile(dataFilePath);
        } else {
            user = JsonDataReader.getFirstUser();
        }

        context().setCurrentUser(user);

        System.out.println("\n========== Login Info ==========");
        System.out.println("Username: " + user.getUsername());
        System.out.println("Password: " + user.getPassword());
        System.out.println("================================\n");

        loginPage().loginAs(user.getUsername(), user.getPassword());
    }

    @When("the user logs in with {int}th user from JSON file")
    public void the_user_logs_in_with_nth_user_from_JSON_file(int userIndex) throws IOException {
        String dataFilePath = context().getDataFilePath();
        User user;

        if (dataFilePath != null && !dataFilePath.isEmpty()) {
            user = JsonDataReader.getUserByIndexFromFile(dataFilePath, userIndex);
        } else {
            user = JsonDataReader.getUserByIndex(userIndex);
        }

        context().setCurrentUser(user);

        System.out.println("\n========== Login Info ==========");
        System.out.println("Username: " + user.getUsername());
        System.out.println("Password: " + user.getPassword());
        System.out.println("================================\n");

        loginPage().loginAs(user.getUsername(), user.getPassword());
    }

    @Then("user should see the dashboard header text {string}")
    public void user_should_see_the_dashboard_header_text(String expectedText) {
        Locator heading = page().locator("span.title");
        Assert.assertTrue(heading.isVisible(), "Dashboard header should be visible");
        String actualText = heading.textContent();
        Assert.assertEquals(actualText, expectedText,
                "Expected header text: " + expectedText + " but got: " + actualText);
    }

    @Then("user print address information from {string} section of the data file")
    public void user_print_address_information_from_section(String section) {
        User currentUser = context().getCurrentUser();
        Assert.assertNotNull(currentUser, "Current user not set. Ensure you logged in with JSON credentials.");

        if ("address".equalsIgnoreCase(section) || "${address}".equalsIgnoreCase(section)) {
            if (currentUser.getAddress() != null) {
                String addressInfo = String.format(
                        "\n========== Address Information ==========\n" +
                                "Street: %s\n" +
                                "City: %s\n" +
                                "State: %s\n" +
                                "Zip: %s\n" +
                                "==========================================\n",
                        currentUser.getAddress().getStreet(),
                        currentUser.getAddress().getCity(),
                        currentUser.getAddress().getState(),
                        currentUser.getAddress().getZip());
                System.out.println(addressInfo);
            } else {
                System.out.println("\n========== No Address Data ==========");
                System.out.println("Address information not available for this user");
                System.out.println("=====================================\n");
            }
        } else {
            throw new IllegalArgumentException("Unknown section: " + section);
        }
    }

    @Then("an error message should be displayed")
    public void an_error_message_should_be_displayed() {
        Assert.assertTrue(loginPage().errorMessage().isVisible(), "Error message should be visible");
    }

    @Then("the user should be redirected to the inventory page")
    public void the_user_should_be_redirected_to_the_inventory_page() {
        String url = page().url();
        Assert.assertTrue(url.contains("/inventory.html"), "Expected to be on inventory page but was: " + url);
    }

    @And("the inventory page title should be displayed")
    public void the_inventory_page_title_should_be_displayed() {
        // Saucedemo inventory page has title span.title
        Locator heading = page().locator("span.title");
        Assert.assertTrue(heading.isVisible(), "Inventory page title should be visible");
    }
}

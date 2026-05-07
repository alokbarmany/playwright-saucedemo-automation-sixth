package com.playwright.saucedemo.pages.login;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class LoginPage {
    private final Page page;

    private final Locator usernameInput;
    private final Locator passwordInput;
    private final Locator loginButton;
    private final Locator errorContainer;

    public LoginPage(Page page) {
        this.page = page;

        this.usernameInput = page.locator("#user-name");
        this.passwordInput = page.locator("#password");
        this.loginButton = page.locator("#login-button");
        this.errorContainer = page.locator("[data-test='error']");
    }

    public void open(String baseUrl) {
        page.navigate(baseUrl);
        usernameInput.waitFor();
    }

    public void loginAs(String username, String password) {
        usernameInput.fill(username);
        passwordInput.fill(password);
        page.waitForTimeout(3000); // Small delay to ensure inputs are processed before clicking login
        loginButton.click();
    }

    public boolean isLoginButtonVisible() {
        return loginButton.isVisible();
    }

    public Locator errorMessage() {
        return errorContainer;
    }

    public String readUsernameValue() {
        return usernameInput.inputValue();
    }

    public String readPasswordValue() {
        return passwordInput.inputValue();
    }
}

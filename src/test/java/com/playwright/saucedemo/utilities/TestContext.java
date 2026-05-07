package com.playwright.saucedemo.utilities;

import com.microsoft.playwright.Page;
import com.playwright.saucedemo.models.User;
import com.playwright.saucedemo.pages.login.LoginPage;

public class TestContext {
    private Page page;
    private LoginPage loginPage;
    private User currentUser;
    private String dataFilePath;

    public Page getPage() {
        return page;
    }

    public void setPage(Page page) {
        this.page = page;
    }

    public LoginPage getLoginPage() {
        return loginPage;
    }

    public void setLoginPage(LoginPage loginPage) {
        this.loginPage = loginPage;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }

    public String getDataFilePath() {
        return dataFilePath;
    }

    public void setDataFilePath(String dataFilePath) {
        this.dataFilePath = dataFilePath;
    }
}

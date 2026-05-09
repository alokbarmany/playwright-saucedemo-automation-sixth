package com.playwright.saucedemo.stepdefinitions.hooks;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.options.LoadState;
import com.playwright.saucedemo.pages.login.LoginPage;
import com.playwright.saucedemo.utilities.ConfigLoader;
import com.playwright.saucedemo.utilities.DataIterator;
import com.playwright.saucedemo.utilities.JsonDataReader;
import com.playwright.saucedemo.utilities.ScenarioExecutionPlanner;
import com.playwright.saucedemo.utilities.TagParser;
import com.playwright.saucedemo.utilities.TestContext;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

public class Hooks {

    private static final String DEFAULT_ENV = "qa";
    private static final ThreadLocal<TestContext> CONTEXT = new ThreadLocal<>();

    private Playwright playwright;
    private Browser browser;
    private BrowserContext context;
    private Page page;

    private TestContext testContext;

    public static TestContext getTestContext() {
        return CONTEXT.get();
    }

    @Before
    public void setUp(Scenario scenario) {
        testContext = new TestContext();

        // Load configuration (synchronized internally, loads only once)
        String env = System.getProperty("env", DEFAULT_ENV);
        ConfigLoader.load(env);

        // Extract data file path from scenario tags
        java.util.Collection<String> tags = scenario.getSourceTagNames();
        System.out.println("\n========== Scenario Tags ==========");
        System.out.println("Scenario: " + scenario.getName());
        System.out.println("Tags: " + tags);
        System.out.println("==================================\n");

        String dataFilePath = null;
        for (String tag : tags) {
            dataFilePath = TagParser.extractDataFilePath(tag);
            if (dataFilePath != null) {
                break;
            }
        }

        if (dataFilePath != null) {
            dataFilePath = TagParser.resolveEnvPath(dataFilePath, env);
            testContext.setDataFilePath(dataFilePath);
            String scenarioName = scenario.getName();
            int selectedUserIndex = ScenarioExecutionPlanner.nextIndex(scenarioName);
            DataIterator.setCurrentIndex(selectedUserIndex);

            try {
                JsonDataReader.loadAllTestData(dataFilePath);
                JsonDataReader.setCurrentRow(selectedUserIndex);
            } catch (Exception e) {
                throw new RuntimeException("Failed to load test data from file: " + dataFilePath, e);
            }
            
            System.out.println("✓ Data file path set: " + dataFilePath);
            System.out.println("✓ Selected user index: " + selectedUserIndex);
        } else {
            System.out.println("✗ No data file tag found in scenario");
            JsonDataReader.clearTestData();
        }

        // Get configuration from ConfigLoader
        String browserName = ConfigLoader.getProperty("browser.name", "chromium");
        boolean headless = ConfigLoader.getPropertyAsBoolean("execution.headless");
        String baseUrl = ConfigLoader.getProperty("base.url");

        playwright = Playwright.create();
        
        // Launch browser based on configuration
        if ("firefox".equalsIgnoreCase(browserName)) {
            browser = playwright.firefox().launch(
                    new BrowserType.LaunchOptions().setHeadless(headless));
        } 
        else if ("webkit".equalsIgnoreCase(browserName)) {
            browser = playwright.webkit().launch(
                    new BrowserType.LaunchOptions().setHeadless(headless));
        } 
        else if ("safari".equalsIgnoreCase(browserName)) {
            browser = playwright.webkit().launch(
                    new BrowserType.LaunchOptions().setHeadless(headless));
        }
        else if ("edge".equalsIgnoreCase(browserName)) {
            browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions().setHeadless(headless).setChannel("msedge"));
        } 
        else if ("chrome".equalsIgnoreCase(browserName)) {
            browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions().setHeadless(headless).setChannel("chrome"));
        }
        else {
            // Default to chromium
            browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions().setHeadless(headless));
        }

        context = browser.newContext();
        page = context.newPage();

        if (baseUrl != null && !baseUrl.isEmpty()) {
            page.navigate(baseUrl);
            page.waitForLoadState(LoadState.NETWORKIDLE);
        }

        testContext.setPage(page);
        testContext.setLoginPage(new LoginPage(page));

        CONTEXT.set(testContext);
    }

    @After
    public void tearDown() {
        try {
            if (context != null)
                context.close();
            if (browser != null)
                browser.close();
            if (playwright != null)
                playwright.close();
        } finally {
            JsonDataReader.clearTestData();
            DataIterator.clear();
            CONTEXT.remove();
        }
    }
}

# playwright-saucedemo-automation (Playwright + Java + TestNG + Cucumber) — Native POM Structure

This repo layout is designed for **native Page Object Model (POM)** with **Playwright** as the UI engine, **Cucumber** for BDD, and **TestNG** for test execution.

## Java package naming (per your request)
- Base package: `com.playwright.saucedemo`

## Recommended folder structure

```text
playwright-saucedemo-automation/
  pom.xml
  .gitignore
  README.md

  src/
    test/
      java/
        com/
          playwright/
            saucedemo/
              constants/
                Urls.java
                TimeoutConstants.java
                AppConstants.java

              models/
                User.java
                Product.java

              utilities/
                ConfigLoader.java
                WaitUtils.java
                ScreenshotUtils.java
                TestContext.java

              playwright/
                PlaywrightManager.java
                BrowserFactory.java
                PageFactory.java              // creates/returns Playwright Page/Context (optional)

              pages/
                base/
                  BasePage.java              // shared navigation/assert helpers
                login/
                  LoginPage.java
                inventory/
                  InventoryPage.java
                cart/
                  CartPage.java
                common/
                  HeaderNav.java             // optional shared UI
                  CartBadge.java            // optional shared UI
                  ProductCard.java         // optional shared UI

              stepdefinitions/
                hooks/
                  Hooks.java                // @Before/@After: create context/page, navigate baseUrl, teardown
                  ScreenshotHook.java        // optional: attach screenshots to reports

                steps/
                  LoginSteps.java
                  InventorySteps.java
                  CartSteps.java
                  CommonSteps.java          // optional glue for cross-feature steps

              runners/
                CucumberTestRunner.java
                (optional) SmokeTestRunner.java

              (optional) api/
                ApiClient.java
                endpoints/
                  LoginEndpoint.java

      resources/
        feature/
          login.feature
          inventory.feature
          cart.feature

        config/
          config.properties               // baseUrl, browser, headless, timeouts

        testdata/
          users.json                      // optional
          products.csv                    // optional

  target/                                # Maven output (ignore in git)
  playwright-report/                   # if you generate reports
```

## Native POM rules of thumb

- **Selectors & UI interactions live in Page Objects**
  - `pages/*` contains locators and methods like `loginAs(...)`, `addToCart(...)`, etc.
- **Step definitions orchestrate flows only**
  - `stepdefinitions/steps/*` should call page methods and perform high-level assertions.
  - Avoid putting locator logic inside step definitions.
- **Lifecycle is centralized in Hooks**
  - `stepdefinitions/hooks/Hooks.java` manages browser/context/page setup and teardown per scenario.

## Quick mapping (saucedemo example)

- `pages/login/LoginPage.java`
  - methods: `setUsername(...)`, `setPassword(...)`, `submit()`, `getErrorMessage()`

- `pages/inventory/InventoryPage.java`
  - methods: `addProductToCart(productName)`, `openCart()`, `getProducts()`

- `pages/cart/CartPage.java`
  - methods: `getCartItems()`, `removeItem(...)`, `checkout()`

---

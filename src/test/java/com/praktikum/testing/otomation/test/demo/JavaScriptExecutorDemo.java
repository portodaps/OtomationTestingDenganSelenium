package com.praktikum.testing.otomation.test.demo;

import com.praktikum.testing.otomation.utils.ScreenshotUtil;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;

public class JavaScriptExecutorDemo {
    private WebDriver driver;
    private JavascriptExecutor js;
    private WebDriverWait wait;

    @BeforeMethod
    public void setUp() {
        WebDriverManager.firefoxdriver().setup();
        FirefoxOptions options = new FirefoxOptions();
        // options.addArguments("-headless=new"); // uncomment for CI/headless runs
        driver = new FirefoxDriver(options);
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        js = (JavascriptExecutor) driver;
    }

    @Test
    public void demonstrateJavaScriptExecution() {
        System.out.println("\n=== JAVASCRIPT EXECUTOR DEMO ===");
        driver.get("https://the-internet.herokuapp.com/login");

        // 1. Get page title via JavaScript
        System.out.println("\n1. Getting page title via JavaScript:");
        String title = (String) js.executeScript("return document.title;");
        System.out.println(" Title: " + title);

        // 2. Scroll to footer element
        System.out.println("\n2. Scrolling to element:");
        WebElement footer = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("#page-footer")));
        js.executeScript("arguments[0].scrollIntoView(true);", footer);
        System.out.println(" Scrolled to footer");
        sleepMillis(800);

        // 3. Scroll to top
        System.out.println("\n3. Scrolling to top:");
        js.executeScript("window.scrollTo(0, 0);");
        System.out.println(" Scrolled to top");
        sleepMillis(500);

        // 4. Highlight username field
        System.out.println("\n4. Highlighting element:");
        WebElement usernameField = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("username")));
        js.executeScript("arguments[0].style.border='3px solid red';", usernameField);
        System.out.println(" Username field highlighted");
        sleepMillis(600);

        // 5. Capture innerHTML before click, then click via JS
        System.out.println("\n5. Clicking via JavaScript:");
        WebElement loginButton = driver.findElement(By.cssSelector("button[type='submit']"));
        String innerHTMLBeforeClick = (String) js.executeScript("return arguments[0].innerHTML;", loginButton);
        System.out.println(" Button innerHTML before click: " + innerHTMLBeforeClick);

        js.executeScript("arguments[0].click();", loginButton);
        System.out.println(" Login button clicked (via JS)");
        sleepMillis(600);

        // 6. Enter text using JavaScript (useful if elements become stale or replaced)
        System.out.println("\n6. Entering text via JavaScript:");
        // set username value via JS (works even if element is replaced)
        js.executeScript("document.getElementById('username').value = arguments[0];", "testuser");
        System.out.println(" Username entered via JS");

        // 7. Get element properties (re-locate element to avoid stale references)
        System.out.println("\n7. Getting element properties:");
        WebElement newLoginButton = driver.findElement(By.cssSelector("button[type='submit']"));
        String innerHTMLAfter = (String) js.executeScript("return arguments[0].innerHTML;", newLoginButton);
        System.out.println(" Button innerHTML after click: " + innerHTMLAfter);

        // 8. Additional JS examples: URL, viewport, change title
        System.out.println("\n8. Additional JavaScript Operations:");
        String currentUrl = (String) js.executeScript("return window.location.href;");
        System.out.println(" Current URL: " + currentUrl);

        long viewportWidth = ((Number) js.executeScript("return window.innerWidth;")).longValue();
        long viewportHeight = ((Number) js.executeScript("return window.innerHeight;")).longValue();
        System.out.println(" Viewport size: " + viewportWidth + "x" + viewportHeight);

        js.executeScript("document.title = 'Modified by Selenium';");
        String modifiedTitle = (String) js.executeScript("return document.title;");
        System.out.println(" Modified title: " + modifiedTitle);

        System.out.println("\nJavaScript execution test PASSED\n");
    }

    @Test
    public void demonstrateAdvancedJavaScriptOperations() {
        System.out.println("\n=== ADVANCED JAVASCRIPT OPERATIONS ===");
        driver.get("https://the-internet.herokuapp.com/login");

        // 1. Create and add new element via JavaScript
        System.out.println("\n1. Creating new element via JavaScript:");
        js.executeScript(
                "var newDiv = document.createElement('div');" +
                        "newDiv.innerHTML = '<h3>Added by Selenium JavaScript</h3>';" +
                        "newDiv.style.backgroundColor = 'yellow';" +
                        "newDiv.style.padding = '10px';" +
                        "newDiv.style.margin = '10px';" +
                        "document.body.prepend(newDiv);"
        );
        System.out.println(" Added new div element via JS");
        sleepMillis(700);

        // 2. Remove first <h2> element (if present)
        System.out.println("\n2. Removing element via JavaScript:");
        js.executeScript(
                "var element = document.querySelector('h2'); if (element) { element.remove(); }"
        );
        System.out.println(" Removed h2 element via JS");
        sleepMillis(500);

        // 3. Modify styles
        System.out.println("\n3. Modifying styles via JavaScript:");
        js.executeScript(
                "var ex = document.querySelector('.example'); " +
                        "if (ex) { ex.style.backgroundColor = 'lightblue'; ex.style.padding = '20px'; }"
        );
        System.out.println(" Modified styles via JS");
        sleepMillis(400);

        // 4. Execute async JavaScript (callback)
        System.out.println("\n4. Executing async JavaScript:");
        Object asyncResult = js.executeAsyncScript(
                "var callback = arguments[arguments.length - 1];" +
                        "setTimeout(function() {" +
                        "  document.title = 'Async Title Change';" +
                        "  callback('Async operation completed');" +
                        "}, 1000);"
        );
        System.out.println(" Async JavaScript executed, result: " + asyncResult);

        System.out.println("\nAdvanced JavaScript operations test PASSED\n");
    }

    @Test
    public void demonstrateScreenshotCapture() {
        System.out.println("\n=== SCREENSHOT CAPTURE DEMO ===");
        driver.get("https://the-internet.herokuapp.com/login");
        System.out.println(" Navigated to login page");

        // Capture screenshot 1 - Initial page
        ScreenshotUtil.captureScreenshot(driver, "login_page_initial");

        // Fill form with valid credentials
        WebElement username = wait.until(ExpectedConditions.elementToBeClickable(By.id("username")));
        username.clear();
        username.sendKeys("tomsmith");

        WebElement password = driver.findElement(By.id("password"));
        password.clear();
        password.sendKeys("SuperSecretPassword!");

        // Capture screenshot 2 - Form filled
        ScreenshotUtil.captureScreenshot(driver, "login_page_filled");

        // Click login
        WebElement submit = driver.findElement(By.cssSelector("button[type='submit']"));
        submit.click();

        // Wait for successful login
        wait.until(ExpectedConditions.urlContains("/secure"));

        // Capture screenshot 3 - After login
        ScreenshotUtil.captureScreenshot(driver, "secure_page_success");

        // Additional: Capture page after JS modification
        js.executeScript("document.body.style.backgroundColor = 'lightgreen';");
        ScreenshotUtil.captureScreenshot(driver, "page_with_js_modifications");

        System.out.println("\nScreenshot capture test PASSED");
        System.out.println("Check folder: src/test/resources/screenshots/\n");
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            sleepMillis(1000);
            driver.quit();
        }
    }

    // small helper to avoid repeating try/catch
    private void sleepMillis(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {
        }
    }
}

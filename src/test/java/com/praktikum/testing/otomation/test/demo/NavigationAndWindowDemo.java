package com.praktikum.testing.otomation.test.demo;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.Set;

public class NavigationAndWindowDemo {
    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeMethod
    public void setUp() {
        WebDriverManager.firefoxdriver().setup();
        FirefoxOptions options = new FirefoxOptions();
        // options.addArguments("-headless=new"); // uncomment for headless
        driver = new FirefoxDriver(options);
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @Test
    public void demonstrateNavigation() {
        System.out.println("\n=== NAVIGATION COMMANDS ===");

        // Navigate to page
        driver.get("https://the-internet.herokuapp.com/");
        System.out.println("Navigated to homepage");
        System.out.println("Current URL: " + driver.getCurrentUrl());

        // Click on a link
        driver.findElement(By.linkText("Form Authentication")).click();
        System.out.println("Clicked Form Authentication link");
        System.out.println("Current URL: " + driver.getCurrentUrl());

        // Navigate back
        driver.navigate().back();
        System.out.println("Navigated back");
        System.out.println("Current URL: " + driver.getCurrentUrl());

        // Navigate forward
        driver.navigate().forward();
        System.out.println("Navigated forward");
        System.out.println("Current URL: " + driver.getCurrentUrl());

        // Refresh page
        driver.navigate().refresh();
        System.out.println("Page refreshed");

        // Navigate to specific URL
        driver.navigate().to("https://the-internet.herokuapp.com/dropdown");
        System.out.println("Navigated to dropdown page");
        System.out.println("Current URL: " + driver.getCurrentUrl());

        System.out.println("\nNavigation test PASSED\n");
    }

    @Test
    public void demonstrateMultipleWindows() {
        System.out.println("\n=== MULTIPLE WINDOWS HANDLING ===");

        // Navigate to multiple windows page
        driver.get("https://the-internet.herokuapp.com/windows");

        // Store original window handle
        String originalWindow = driver.getWindowHandle();
        System.out.println("Original window handle: " + originalWindow);

        // Verify only one window is open
        Assert.assertEquals(driver.getWindowHandles().size(), 1);

        // Click link to open new window
        driver.findElement(By.linkText("Click Here")).click();
        System.out.println("Clicked to open new window");

        // Small pause to allow new window to open
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Get all window handles
        Set<String> allWindows = driver.getWindowHandles();
        System.out.println("Total windows open: " + allWindows.size());

        // Switch to new window
        for (String windowHandle : allWindows) {
            if (!windowHandle.equals(originalWindow)) {
                driver.switchTo().window(windowHandle);
                System.out.println("Switched to new window");
                break;
            }
        }

        // Verify new window content
        String newWindowText = driver.findElement(By.tagName("h3")).getText();
        System.out.println("New window heading: " + newWindowText);
        Assert.assertEquals(newWindowText, "New Window");

        // Close new window
        driver.close();
        System.out.println("Closed new window");

        // Switch back to original window
        driver.switchTo().window(originalWindow);
        System.out.println("Switched back to original window");

        // Verify we're back on original page
        String originalHeading = driver.findElement(By.tagName("h3")).getText();
        Assert.assertEquals(originalHeading, "Opening a new window");

        System.out.println("\nMultiple windows test PASSED\n");
    }

    @Test
    public void demonstrateIframes() {
        System.out.println("\n=== IFRAME HANDLING ===");

        driver.get("https://the-internet.herokuapp.com/iframe");

        // Wait for iframe and switch to it
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(By.id("mce_0_ifr")));
        System.out.println("Switched to iframe");

        // Use JS/TinyMCE API to set content (preferred) with fallback to innerHTML
        JavascriptExecutor js = (JavascriptExecutor) driver;
        String htmlContent = "<p>Testing iframe interaction with Selenium!</p>";
        String setContentScript =
                "if (window.tinyMCE && tinyMCE.activeEditor) {" +
                        "  tinyMCE.activeEditor.setContent(arguments[0]);" +
                        "} else if (window.tinyMCE && tinyMCE.get('mce_0')) {" +
                        "  tinyMCE.get('mce_0').setContent(arguments[0]);" +
                        "} else {" +
                        "  var el = document.getElementById('tinymce');" +
                        "  if(el) el.innerHTML = arguments[0];" +
                        "}";
        js.executeScript(setContentScript, htmlContent);
        System.out.println("Entered new text in iframe via JS/TinyMCE API (or fallback)");

        // Verify text changed (try TinyMCE API first, fallback to DOM textContent)
        String getTextScript =
                "if (window.tinyMCE && tinyMCE.activeEditor) {" +
                        "  return tinyMCE.activeEditor.getContent({format: 'text'});" +
                        "} else if (window.tinyMCE && tinyMCE.get('mce_0')) {" +
                        "  return tinyMCE.get('mce_0').getContent({format: 'text'});" +
                        "} else {" +
                        "  var el = document.getElementById('tinymce');" +
                        "  return el ? el.textContent : null;" +
                        "}";
        Object result = js.executeScript(getTextScript);
        String newText = result == null ? "" : result.toString().trim();
        System.out.println("Verified iframe text (raw): " + newText);

        Assert.assertEquals(newText, "Testing iframe interaction with Selenium!");

        // Switch back to main content
        driver.switchTo().defaultContent();
        System.out.println("Switched back to main content");

        WebElement heading = driver.findElement(By.tagName("h3"));
        Assert.assertEquals(heading.getText(), "An iFrame containing the TinyMCE WYSIWYG Editor");

        System.out.println("\nIframe test PASSED\n");
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            try {
                Thread.sleep(2000); // short pause to observe before quitting (optional)
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            driver.quit();
        }
    }
}

package com.praktikum.testing.otomation.test.demo;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;

public class WaitStrategiesDemo {

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeMethod
    public void setUp() {
        WebDriverManager.firefoxdriver().setup();

        FirefoxOptions options = new FirefoxOptions();
        // options.addArguments("--headless");  // kalau mau headless

        driver = new FirefoxDriver(options);
        driver.manage().window().maximize();

        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @Test
    public void demonstrateImplicitWait() {
        System.out.println("\n=== IMPLICIT WAIT DEMO ===");

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        driver.get("https://the-internet.herokuapp.com/dynamic_loading/1");

        driver.findElement(By.cssSelector("#start button")).click();

        WebElement finish = new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.id("finish")));

        Assert.assertEquals(finish.getText().trim(), "Hello World!");

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));
        System.out.println("Implicit wait PASSED\n");
    }

    @Test
    public void demonstrateExplicitWait() {
        System.out.println("\n=== EXPLICIT WAIT DEMO ===");

        driver.get("https://the-internet.herokuapp.com/dynamic_loading/1");

        driver.findElement(By.cssSelector("#start button")).click();

        WebElement finish = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("finish"))
        );

        Assert.assertEquals(finish.getText().trim(), "Hello World!");

        System.out.println("Explicit wait PASSED\n");
    }

    @Test
    public void demonstrateExplicitWaitConditions() {
        System.out.println("\n=== VARIOUS WAIT CONDITIONS ===");

        driver.get("https://the-internet.herokuapp.com/dynamic_loading/2");
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        driver.findElement(By.cssSelector("#start button")).click();

        // 1. Presence
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("finish")));

        // 2. Visibility
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("finish")));

        // 3. Navigation + title wait
        driver.get("https://the-internet.herokuapp.com/login");
        wait.until(ExpectedConditions.titleContains("The Internet"));

        // 4. Clickable
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button[type='submit']")));

        // 5. Title contains
        wait.until(ExpectedConditions.titleContains("The Internet"));

        // 6. URL contains
        wait.until(ExpectedConditions.urlContains("login"));

        // 7. Text presence
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.tagName("h2"), "Login Page"));

        // 8. Username field enabled
        wait.until(ExpectedConditions.elementToBeClickable(By.id("username")));

        System.out.println("Wait conditions PASSED\n");
    }

    @Test
    public void demonstrateFluentWait() {
        System.out.println("\n=== FLUENT WAIT DEMO ===");

        driver.get("https://the-internet.herokuapp.com/dynamic_loading/1");
        driver.findElement(By.cssSelector("#start button")).click();

        Wait<WebDriver> fluentWait = new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(10))
                .pollingEvery(Duration.ofMillis(500))
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class);

        WebElement finish = fluentWait.until(d -> {
            WebElement el = d.findElement(By.id("finish"));
            if (el.isDisplayed() && !el.getText().isEmpty()) {
                return el;
            }
            return null;
        });

        Assert.assertEquals(finish.getText().trim(), "Hello World!");

        System.out.println("Fluent wait PASSED\n");
    }

    @Test
    public void demonstrateFluentWaitWithExpectedConditions() {
        System.out.println("\n=== FLUENT WAIT WITH EXPECTED CONDITIONS ===");

        driver.get("https://the-internet.herokuapp.com/dynamic_loading/2");
        driver.findElement(By.cssSelector("#start button")).click();

        Wait<WebDriver> fluentWait = new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(10))
                .pollingEvery(Duration.ofMillis(300))
                .ignoring(NoSuchElementException.class);

        WebElement element = fluentWait.until(
                drv -> ExpectedConditions.visibilityOfElementLocated(By.id("finish")).apply(drv)
        );

        Assert.assertEquals(element.getText().trim(), "Hello World!");

        System.out.println("Fluent wait + ExpectedConditions PASSED\n");
    }

    @Test
    public void compareWaitStrategies() {
        System.out.println("\n=== COMPARING WAIT STRATEGIES ===");
        System.out.println("1. Implicit Wait");
        System.out.println("2. Explicit Wait");
        System.out.println("3. Fluent Wait");
        System.out.println("\nBEST: Explicit Wait for most cases\n");
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}

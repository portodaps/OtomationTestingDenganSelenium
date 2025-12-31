package com.praktikum.testing.otomation.pages.demo;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object Model for Secure Page (after successful login)
 * URL: https://the-internet.herokuapp.com/secure
 */
public class SecurePage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    // Locators
    private final By pageHeading = By.tagName("h2");
    private final By flashMessage = By.id("flash");
    private final By logoutButton = By.cssSelector("a[href='/logout']");
    private final By subheading = By.tagName("h4");

    public SecurePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // Page Actions
    public void clickLogoutButton() {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(logoutButton));
        element.click();
    }

    // Verification methods
    public String getPageHeading() {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(pageHeading));
        return element.getText().trim();
    }

    public String getFlashMessage() {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(flashMessage));
        return element.getText().trim();
    }

    public String getSubheading() {
        WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(subheading));
        return element.getText().trim();
    }

    public boolean isLogoutButtonDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(logoutButton)).isDisplayed();
    }

    public boolean isOnSecurePage() {
        return driver.getCurrentUrl().contains("/secure");
    }
}

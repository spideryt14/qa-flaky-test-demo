package com.mosharof.flaky.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object for the dynamic fixture.
 *
 * <p>Two anti-flake habits live here:
 * <ol>
 *   <li><b>Stable locators</b> — {@code data-testid} attributes instead of
 *       brittle XPath tied to layout/text that changes often.</li>
 *   <li><b>Explicit waits</b> — wait for the exact condition the test needs
 *       (visible / text present) instead of {@code Thread.sleep(...)}.
 *       Sleep is flaky both ways: too short on a slow machine, wasted time
 *       on a fast one.</li>
 * </ol>
 */
public class DynamicPage {

    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By loadButton = By.cssSelector("[data-testid='load-button']");
    private final By status = By.cssSelector("[data-testid='status']");
    private final By message = By.cssSelector("[data-testid='message']");

    public DynamicPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, TIMEOUT);
    }

    public void clickLoad() {
        wait.until(ExpectedConditions.elementToBeClickable(loadButton)).click();
    }

    /** Waits until the delayed message is actually visible, then returns its text. */
    public String waitForMessageText() {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(message));
        return element.getText();
    }

    /** Waits until the status label shows the expected text. */
    public void waitForStatus(String expectedText) {
        wait.until(ExpectedConditions.textToBe(status, expectedText));
    }

    public String statusText() {
        return driver.findElement(status).getText();
    }
}

package com.mosharof.flaky.base;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.net.URL;
import java.time.Duration;

/**
 * Fresh browser per test method.
 *
 * <p>Shared, reused driver state is a classic flaky-test cause: one test
 * leaves the page (or cookies, or a modal) in a state the next test does
 * not expect. A clean driver per test removes that whole class of flake.
 */
public abstract class BaseTest {

    protected WebDriver driver;

    @BeforeMethod
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--window-size=1280,800");

        driver = new ChromeDriver(options);
        // No implicit wait on purpose: mixing implicit + explicit waits
        // makes timeouts unpredictable. This project uses explicit
        // WebDriverWait everywhere (see DynamicPage).
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    /** Opens the local dynamic fixture page (no network, fully deterministic). */
    protected void openFixture() {
        URL fixture = getClass().getResource("/fixtures/dynamic.html");
        if (fixture == null) {
            throw new IllegalStateException("fixtures/dynamic.html not found on classpath");
        }
        driver.get(fixture.toExternalForm());
    }
}

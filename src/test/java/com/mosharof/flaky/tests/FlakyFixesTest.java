package com.mosharof.flaky.tests;

import com.mosharof.flaky.base.BaseTest;
import com.mosharof.flaky.pages.DynamicPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * The fixture page adds its message ~1.5s after the click.
 *
 * <p>The flaky version of these tests would look like:
 * <pre>{@code
 * page.clickLoad();
 * Thread.sleep(1000);                       // sometimes enough, sometimes not
 * Assert.assertEquals(page.messageText(), "Loaded successfully");
 * }</pre>
 * On a fast laptop that passes; on a loaded CI machine it fails randomly —
 * the definition of a flaky test. The fixed version waits for the condition
 * itself, so machine speed no longer matters.
 */
public class FlakyFixesTest extends BaseTest {

    @Test(description = "Explicit wait handles a delayed element without Thread.sleep")
    public void explicitWaitHandlesDelayedElement() {
        openFixture();
        DynamicPage page = new DynamicPage(driver);

        page.clickLoad();

        Assert.assertEquals(page.waitForMessageText(), "Loaded successfully");
    }

    @Test(description = "Wait for the exact text change instead of guessing a delay")
    public void waitForStatusTextChange() {
        openFixture();
        DynamicPage page = new DynamicPage(driver);

        Assert.assertEquals(page.statusText(), "Ready");

        page.clickLoad();
        page.waitForStatus("Done");

        Assert.assertEquals(page.statusText(), "Done");
    }
}

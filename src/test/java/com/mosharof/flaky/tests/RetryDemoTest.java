package com.mosharof.flaky.tests;

import com.mosharof.flaky.support.RetryAnalyzer;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Demonstrates TestNG's retry mechanism with a simulated transient failure:
 * the first attempt fails, the retry passes.
 *
 * <p>In a real suite this pattern is only a safety net. If you see the
 * "[RetryAnalyzer] Retrying..." line often, do not celebrate the green
 * build — investigate why the first attempt keeps failing.
 */
public class RetryDemoTest {

    private static final AtomicInteger ATTEMPTS = new AtomicInteger(0);

    @Test(retryAnalyzer = RetryAnalyzer.class,
            description = "Transient failure recovers on retry")
    public void transientFailureRecoversOnRetry() {
        int attempt = ATTEMPTS.incrementAndGet();
        System.out.println("[RetryDemoTest] Attempt " + attempt);

        // Simulate a one-off transient problem on the first attempt only.
        Assert.assertTrue(attempt > 1,
                "Simulated transient failure on attempt " + attempt);
    }
}

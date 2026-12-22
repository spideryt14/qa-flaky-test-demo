package com.mosharof.flaky.support;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Retries a failed test up to {@link #MAX_RETRIES} extra times.
 *
 * <p><b>Use with care.</b> A retry is a safety net for genuinely transient
 * problems (a one-off network hiccup, a slow CI machine) — it is NOT a fix.
 * If a test needs its retry regularly, the test (or the app) has a real
 * problem: find the root cause, fix the wait/locator/data, and only then
 * keep the retry as insurance. Retrying everything hides real bugs and
 * makes the suite slow.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    public static final int MAX_RETRIES = 2;

    private int retryCount = 0;

    @Override
    public boolean retry(ITestResult result) {
        if (retryCount < MAX_RETRIES) {
            retryCount++;
            System.out.printf("[RetryAnalyzer] Retrying '%s' (attempt %d of %d)%n",
                    result.getMethod().getMethodName(), retryCount + 1, MAX_RETRIES + 1);
            return true;
        }
        return false;
    }
}

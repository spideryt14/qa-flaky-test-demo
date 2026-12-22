# QA Flaky Test Demo

A small **Selenium + Java + TestNG** project that shows why automated tests
go *flaky* (pass sometimes, fail sometimes, with no code change) — and how
to fix them properly instead of just re-running until green.

Built by **Mosharof Hossain**, QA Automation Tester (Selenium / Java /
TestNG / Postman), Riyadh.

## The problem

The demo page (`src/test/resources/fixtures/dynamic.html`) simulates a slow
async UI: after clicking **Load message**, the result only appears ~1.5
seconds later.

The flaky way to test it:

```java
page.clickLoad();
Thread.sleep(1000);                 // sometimes enough, sometimes not
Assert.assertEquals(page.messageText(), "Loaded successfully");
```

On a fast laptop this passes. On a busy CI machine it fails randomly.
That randomness is what makes a test flaky — and flaky tests destroy trust
in the whole suite, because nobody believes a red build anymore.

## The fixes demonstrated

| # | Flaky cause | Fix in this project | Where |
|---|-------------|---------------------|-------|
| 1 | Fixed `Thread.sleep` waits | Explicit `WebDriverWait` for the exact condition (element visible, text present) | `pages/DynamicPage.java` |
| 2 | Brittle locators (layout XPath, visible text) | Stable `data-testid` CSS locators | `pages/DynamicPage.java` |
| 3 | Mixing implicit + explicit waits | Implicit wait set to zero; explicit waits only | `base/BaseTest.java` |
| 4 | Shared browser state between tests | Fresh headless Chrome per test method | `base/BaseTest.java` |
| 5 | Genuinely transient failures (network hiccup, slow CI) | TestNG `IRetryAnalyzer`, max 2 retries — as a safety net, not a fix | `support/RetryAnalyzer.java` |

> ⚠️ **Retries are not a fix.** If a test needs its retry regularly, find
> the root cause (wait, locator, test data, or a real app bug). Retrying
> everything hides real bugs and slows the suite down.

## Project structure

```
qa-flaky-test-demo/
├── pom.xml
├── testng.xml
├── .github/workflows/test.yml      # CI: mvn test on every push/PR
└── src/test/
    ├── java/com/mosharof/flaky/
    │   ├── base/BaseTest.java       # fresh headless Chrome per test
    │   ├── pages/DynamicPage.java   # Page Object: stable locators + explicit waits
    │   ├── support/RetryAnalyzer.java
    │   └── tests/
    │       ├── FlakyFixesTest.java  # delayed element + text-change waits
    │       └── RetryDemoTest.java   # simulated transient failure → retry passes
    └── resources/fixtures/dynamic.html   # local page, no network needed
```

## How to run

Requirements: **JDK 17+**, **Maven**, and **Chrome** installed
(Selenium Manager downloads the matching ChromeDriver automatically).

```bash
mvn test
```

Run a single class:

```bash
mvn test -Dtest=FlakyFixesTest
```

The tests run headless against a local HTML fixture, so they need no
network and give the same result on any machine — which is the point.

## What each test proves

1. **`explicitWaitHandlesDelayedElement`** — the message appears after a
   delay; an explicit wait passes regardless of machine speed, where a
   fixed sleep would flake.
2. **`waitForStatusTextChange`** — waits for the status label to become
   `Done` instead of guessing how long loading takes.
3. **`transientFailureRecoversOnRetry`** — first attempt fails on purpose
   (simulated transient problem), TestNG retries it, second attempt passes.
   Watch for the `[RetryAnalyzer] Retrying...` line in the output.

## Interview talking points

- "A flaky test is worse than a failing test — a failing test tells you
  something, a flaky test teaches the team to ignore failures."
- "First I reproduce and find the root cause: timing, locator, shared
  state, test data, or environment. Most flakes I see are timing —
  fixed sleeps instead of condition-based waits."
- "Retries are the last step, not the first: fix the wait/locator, then
  keep a small retry budget as insurance for real transient issues, and
  track how often retries are actually used."

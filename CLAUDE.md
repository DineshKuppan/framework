# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

A TestNG framework for Web (Selenium 4) and API (Rest Assured) tests with Allure reporting. Java 21, single Maven module. The engine lives in `src/main/java/dev/bytes2gram/core`; tests, page objects, API clients and models live in `src/test/java/dev/bytes2gram`. `SPEC.md` holds the architecture rationale and decisions D1–D7.

## Commands

```bash
mvn clean verify -Dheadless=true                       # all suites + enforcer + format check
mvn clean test -Dsuite=src/test/resources/suites/web.xml    # or api.xml; default is all.xml
mvn test -Dtest=HerokuAppTest#checkboxesCanBeToggled   # single method (-Dtest overrides the suite file)
mvn fmt:format                                         # google-java-format; `verify` fails on unformatted code
mvn allure:serve                                       # report from target/allure-results
```

- Tests hit live sites (the-internet.herokuapp.com, httpbin.org), so they need network access.
- Config: `-Denv=dev|qa|stage` (default `qa`) picks `src/test/resources/config/<env>.properties`; any key (`browser`, `headless`, `gridUrl`, `baseUrl`, `apiBaseUrl`, `explicitWaitSeconds`) can be overridden with `-D`. Surefire forwards command-line `-D` values to the test JVM.
- `maven-enforcer-plugin` runs `dependencyConvergence`. When a new dependency causes a version conflict, pin the transitive version in `<dependencyManagement>` (see the slf4j pin) instead of excluding it.

## Architecture

- **Listeners are auto-registered** through `src/main/resources/META-INF/services/org.testng.ITestNGListener` (`WebDriverLifecycleListener`, `EnvironmentWriter`). `allure-testng` registers itself the same way, so never add `AllureTestNg` to suite XML or `@Listeners`: results would be duplicated.
- **WebDriver lifecycle:** `WebDriverLifecycleListener` (an `IInvokedMethodListener`) starts a driver only for test methods annotated `@NeedBrowser`. It runs on the test's own thread, and `DriverManager` keeps the driver in a `ThreadLocal`. In `afterInvocation` it attaches failure artifacts *before* `quit()`, then always calls `DriverManager.quit()`, which `remove()`s the slot in a `finally`. Tests get the driver only through `DriverManager.getDriver()`, which throws if no driver is bound.
- **Browser creation:** `DriverFactory` maps `BrowserType` to a `DriverStrategy` subclass. The template method in `DriverStrategy.create` decides local vs `RemoteWebDriver` (from `gridUrl`) once for all browsers. To add a browser, add a strategy and a map entry.
- **Config:** OWNER `FrameworkConfig`, loaded once by `ConfigProvider` (`@LoadPolicy(MERGE)`; system props > env vars > env file > defaults). Use `ConfigProvider.require(value, key)` for mandatory keys.
- **Web:** pages extend `BasePage`, use `By` constants and explicit waits only (no `PageFactory`/`@FindBy`, no `Thread.sleep`, no implicit waits), and return the next page from navigation methods. Annotate actions with `@Step`.
- **API:** clients extend `ApiClient`, whose `request()` builds a *new* spec each call from `RequestSpecFactory.base()` (with `AllureRestAssured`), so no ThreadLocal is needed. Clients check transport status with `ResponseSpecs.success()` and contain no business assertions. Auth goes through `AuthProvider`; `BearerTokenAuth` caches tokens in `TokenCache` (atomic `ConcurrentHashMap.compute`). Models are Java records with Jackson annotations, not Lombok.
- **Thread-safety rules:** no non-final static fields; every `ThreadLocal` needs a `remove()` in `finally`; never cache pages or clients in statics. Parallel mode (`parallel="methods"`, 4 threads) is set in the suite XML, not surefire. `selftest/DriverIsolationTest` guards driver isolation.
- **Library-version gotchas:** Allure is 3.x, where attachments are `Allure.attachment(name, type, content, AttachmentOptions)` and each is recorded as its own step. Rest Assured is 7.x.

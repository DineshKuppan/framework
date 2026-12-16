# SPEC — Framework Re-architecture (Web + API, TestNG, Allure)

Status: **APPROVED and IMPLEMENTED (M0–M7)** on 2026-12-16, with the recommended answers to D1–D7 (D5: httpbin.org sample). See §6 for where the implementation differs from the plan.
Scope: the whole repository at commit `0153da6` (30 tracked files, 21 Java classes, 1 test class, no CI config).

Evidence was taken from the source and from `mvn dependency:analyze` and `mvn dependency:tree -Dverbose` (run on 2026-12-16; the project compiles today on JDK 24 with `--release 11`).

---

## 0. Decisions needed before implementation

| # | Decision | Recommendation | Why |
|---|----------|----------------|-----|
| D1 | Java baseline | **Java 21** (`maven.compiler.release=21`) | LTS, records, pattern matching and virtual threads not needed but supported by every plugin in this plan; 17 is the floor you asked for. Choose 25 only if your CI images already have it. |
| D2 | Selenium 3.11 → 4.x | **Upgrade** to current 4.x via `selenium-bom` | 3.11 is from 2018, has no Selenium Manager (driver binaries must be installed by hand), no CDP/BiDi console-log access, and pulls Jetty 9.4 + Guava 23 conflicts. Required for console-log attachments (Phase 4). |
| D3 | Typed element wrappers + `@FindBy` `PageFactory` | **Remove**; use `By` locators + explicit waits in a `BasePage` | The custom decorator is currently broken (see A5), PageFactory proxies hide waits and produce stale elements, and the wrappers add nothing that a 5-line helper in `BasePage` doesn't. |
| D4 | SimpleSe JSON page objects (`simple-se-pageobjects`) | **Remove** | Referenced only by commented-out code; a second page-object paradigm violates "one way to do it". |
| D5 | API under test | **Needs your input**: which API should the sample API tests target? | No API code exists today (Rest Assured is declared but unused), so the API layer in §6 is new code. Without a real target I'll build the engine plus one sample against a public echo API (e.g. `https://httpbin.org`) clearly marked as a sample. |
| D6 | Assertions | **AssertJ** for new tests; TestNG `Assert` allowed only in legacy code until migrated | Fluent, better failure messages, soft assertions are thread-safe per instance. |
| D7 | Module layout | **Single Maven module**, enforced package boundaries | Only ~20 classes exist; a multi-module split (framework-core / tests) is premature (YAGNI). Revisit if a second test repo starts consuming the engine. |

---

## 1. Current State Audit

### 1.1 Architecture & correctness defects

| ID | Location | Problem | Impact |
|----|----------|---------|--------|
| A1 | `pom.xml` surefire `suiteXmlFiles` | Points to `suites/testng-suite.xml`, which doesn't exist. | `mvn clean test` (README's documented command) runs nothing useful / fails. |
| A2 | `listeners/DriverListener.afterInvocation` | Calls `DriverManager.getDriver().quit()` with no null check, no `finally`, and **never calls `ThreadLocal.remove()`**. | NPE masks the real failure when driver creation fails; stale driver references leak across pooled threads. |
| A3 | `drivers/DriverFactory.createInstance` | Returns `null` for unknown browser names; `toUpperCase()` without `Locale.ROOT`; if-chain instead of polymorphism. | Typos surface as NPEs later; adding a browser/grid requires editing the factory (OCP violation). No remote/grid support (commented-out stub). |
| A4 | `listeners/DriverListener.beforeInvocation` | Suite parameter `browserName` silently overrides `@NeedBrowser(name=…)`. `HerokuAppSuite.xml` sets `firefox`, so tests annotated `chrome` run on Firefox. | Surprising precedence; config is split between annotations and XML. |
| A5 | `internals/CustomElementFactory` | Reflectively calls package-private constructors (`Label(WebElement)` etc.) from another package without `setAccessible`. | `new HomePage(driver)` → `IllegalAccessException` wrapped in `RuntimeException`. The custom decorator path is effectively broken. |
| A6 | `pagefactory/PageFactory` | `private static HomePage homePage` cached forever. | **Static state leak**: second test/thread receives a page bound to the first (already quit) driver. Also shadows Selenium's own `PageFactory` name. |
| A7 | `pagefactory/HomePage` | App-specific page object lives in `src/main` (framework jar). | Domain code shipped in the engine; violates core/test separation. |
| A8 | `listeners/TestNGListenerInvoker` + `META-INF/services/listeners.txt` | A home-grown second ServiceLoader that re-dispatches only `IInvokedMethodListener`. Uses deprecated `Class.newInstance()`. | Indirection without benefit — TestNG's own ServiceLoader (`META-INF/services/org.testng.ITestNGListener`) already does this. |
| A9 | `HerokuAppTest` | Default package; `System.err.println` instead of an assertion in `pageFactoryTest`; large commented-out blocks. | Not a test (can't fail on wrong heading); noise. |
| A10 | Reporting | Extent (`testng-extentsreport` → `extentreports` 3.x) registered via ServiceLoader **and** `allure-testng` auto-registers via its own ServiceLoader. | Two reporters run on every test; neither attaches screenshots/logs on failure. |
| A11 | Build | `fmt-maven-plugin` binds `format` to every build. | Builds mutate sources; CI can't detect unformatted code. |
| A12 | Build | AspectJ weaver `1.9.9.1` (supports up to Java 18) while the machine runs JDK 24. | Allure `@Step`/`@Attachment` weaving will fail or warn on modern JDKs. |

No `Thread.sleep`, no `@Before*/@After*` hooks, no `ITestContext` usage, and no `DataProvider`s exist today, so §5 is design for new code rather than repair.

### 1.2 Dead code / orphaned files

| Item | Reason |
|------|--------|
| `src/test/resources/capabilities.json` | Never read. |
| `src/test/resources/pageobjects/HomePage.json` | Only used by commented-out SimpleSe code (D4). |
| `src/main/.../pagefactory/PageFactory.java` | Static cache (A6); replaced by constructors. |
| `src/main/.../internals/*` (3 classes) | Broken decorator path (A5, D3). |
| `src/main/.../elements/*` (10 classes) | Only `Label` is referenced, via the broken path (D3). |
| `src/main/.../listeners/TestNGListenerInvoker.java`, `listeners.txt` | A8. |
| `src/main/.../drivers/Browser.java` values `IE`, `JBROWSERDRIVER` | IE is retired; jBrowserDriver is unmaintained since 2018. |
| Commented-out code in `DriverFactory`, `HerokuAppTest` | Dead. |
| `pom.xml` properties `slf4jVersion` (1.7.5, unused, contradicts `slf4j.version`), `junit.version`, `skipTests`, `testng.file.name` default | Unused or wrong. |

### 1.3 Dependency audit (`mvn dependency:analyze` + `tree -Dverbose`)

**Declared but unused** (no import anywhere): `simple-se-pageobjects`, `javafaker`, `commons-io`, `guava`, `gson`, `commons-collections4` (a **milestone** release, `4.5.0-M1`), `owner`, `univocity-parsers`, `commons-lang3`, `rest-assured`, `json-path`, `hamcrest`, `allure-junit-platform` (no JUnit in this project), `allure-environment-writer`, `lombok`, `selenium-server`.
(`testng-extentsreport` / `extentreports` / `slf4j-simple` are flagged too but are used at runtime via ServiceLoader/SLF4J binding.)

**Used but undeclared:** `selenium-api`, `-support`, `-remote-driver`, `-chrome-driver`, `-firefox-driver`, `-safari-driver`, `-ie-driver` (all via `selenium-java` aggregate — acceptable once on the BOM).

**Version conflicts resolved by "nearest wins" (risky):**

| Artifact | Requested by | Resolved | Risk |
|----------|--------------|----------|------|
| `jcommander` | TestNG 7.10.2 wants 1.82 | **1.72** (from Selenium 3.11) | TestNG CLI/arg parsing runs on an older JCommander than it was built for. |
| `httpclient` / `httpmime` | Rest Assured 5.4 wants 4.5.13 | **4.5.3** | Rest Assured on an HttpClient with known CVEs and behaviour differences. |
| `testng` | `allure-environment-writer` → 6.14.3, `extentsreport` → 6.10 | 7.10.2 | Old adapters compiled against TestNG 6 APIs. |
| `allure-testng` | `allure-environment-writer` → 2.8.1 | 2.27.0 | Same. |
| `guava` | Selenium 3.11 → 23.x; jbrowserdriver → 20 | 33.0.0-jre | Selenium 3 is not tested against Guava 33. |
| `slf4j-api` | various 1.7.x | 2.0.13 | Fine once a single 2.x binding is used. |

---

## 2. Target Architecture

### 2.1 Package layout

```
src/main/java/dev/bytes2gram/core/            ← engine, no app-specific code
├── config/       FrameworkConfig (OWNER interface), ConfigProvider
├── driver/       BrowserType, DriverStrategy (interface), ChromeStrategy, FirefoxStrategy,
│                 EdgeStrategy, SafariStrategy, RemoteStrategy, DriverFactory, DriverManager
├── web/          BasePage, Waits
├── api/          RequestSpecFactory, AuthProvider (interface), TokenCache, ApiClient (base)
├── reporting/    AllureAttachments, EnvironmentWriter
├── listeners/    WebDriverLifecycleListener
├── annotations/  @NeedBrowser (kept, see 2.3)
└── exceptions/   FrameworkException, ConfigurationException, DriverInitializationException

src/main/resources/META-INF/services/org.testng.ITestNGListener   ← only our listener(s)

src/test/java/dev/bytes2gram/
├── web/pages/        HomePage, … (moved from src/main)
├── web/tests/        HerokuAppTest
├── api/clients/      <Service>Client  (fluent, returns POJOs/Response, no assertions)
├── api/models/       request/response POJOs (Lombok @Builder/@Value + Jackson)
├── api/tests/
└── data/             test-data factories

src/test/resources/
├── config/{dev,qa,stage}.properties
├── allure.properties              (allure.results.directory=target/allure-results)
└── suites/{web,api,all}.xml
```

**Rule:** `core` never imports from `src/test`; tests never call `DriverFactory` directly (only `DriverManager.getDriver()`). Justification: SRP + DIP — tests depend on the engine's small public surface, not its construction details.

### 2.2 Configuration (OWNER — already a dependency, currently unused)

```java
@Sources({ "system:properties", "system:env", "classpath:config/${env}.properties" })
public interface FrameworkConfig extends Config {
  @DefaultValue("chrome") String browser();
  @DefaultValue("false")  boolean headless();
  @DefaultValue("")       String gridUrl();      // empty ⇒ local
  String baseUrl();
  String apiBaseUrl();
  @DefaultValue("10")     int explicitWaitSeconds();
}
```

Run: `mvn test -Denv=qa -Dbrowser=firefox -Dheadless=true -DgridUrl=http://selenoid:4444/wd/hub`.
Why OWNER: typed, layered (system props override file), cached by `ConfigCache` (thread-safe singleton without hand-written locking), and it is already on the classpath — no new dependency. **Precedence is single and explicit**: `-D` > env var > env file > `@DefaultValue`. This replaces both the suite `browserName` parameter and annotation names as the browser source (fixes A4).

### 2.3 Driver creation — Strategy + Factory (OCP)

```java
public interface DriverStrategy { WebDriver create(FrameworkConfig cfg); }

public final class DriverFactory {
  private static final Map<BrowserType, DriverStrategy> LOCAL = Map.of(
      CHROME, new ChromeStrategy(), FIREFOX, new FirefoxStrategy(),
      EDGE, new EdgeStrategy(), SAFARI, new SafariStrategy());
  public static WebDriver create(FrameworkConfig cfg) {
    return cfg.gridUrl().isBlank()
        ? LOCAL.get(BrowserType.from(cfg.browser())).create(cfg)   // from() throws ConfigurationException on unknown
        : new RemoteStrategy().create(cfg);                         // Grid / Selenoid / Docker
  }
}
```

- Each strategy builds its own `*Options` (headless, window size, logging prefs). Adding a browser = one class + one map entry; core logic untouched.
- Selenium Manager (built into Selenium 4) resolves driver binaries → no WebDriverManager dependency.
- `@NeedBrowser` stays as the **opt-in marker** ("this test needs a browser"); its `name` attribute becomes an optional per-test override, applied only when `-Dbrowser` is not given. This keeps API tests from paying for a browser.

### 2.4 Web layer

- `BasePage(WebDriver driver)` holds a `WebDriverWait` built from config; protected helpers: `click(By)`, `type(By, String)`, `text(By)`, `isVisible(By)`, `waitUntil(ExpectedCondition)`. All waits explicit; **`Thread.sleep` is banned** (enforced by review + a simple `grep` check in CI).
- Page methods are annotated `@Step("…")` and return the next page (fluent POM). Reusable fragments (header, table) become component classes taking a root `By`.
- Pages are created with `new`, per test, from `DriverManager.getDriver()` — no static caches (fixes A6).

### 2.5 API layer (new)

- `RequestSpecFactory.base()` returns a **new** `RequestSpecification` each call from `RequestSpecBuilder` (baseUri from config, JSON content type, `new AllureRestAssured()` filter, logging on failure). Why fresh per call: `RequestSpecification` is mutable; building per request is cheaper and simpler than a `ThreadLocal` and makes cross-thread pollution impossible.
- `AuthProvider` interface (`String token()`); implementations e.g. `OAuthClientCredentialsProvider`. `TokenCache` = `ConcurrentHashMap<String, Token>` keyed by `env:user`, refreshed via `compute(...)` when `expiresAt` is within a safety margin — atomic per key, no global lock.
- Service clients (`UserClient.create(UserRequest) → UserResponse`) contain no assertions; tests assert with AssertJ. POJOs use Lombok `@Value @Builder @Jacksonized` + Jackson (rest-assured's default mapper). **Gson is dropped** so there's one JSON library.

---

## 3. Dependency & Reporting Migration Plan

### 3.1 `pom.xml` target state

`<dependencyManagement>` imports BOMs: **`selenium-bom`**, **`allure-bom`**, **`jackson-bom`**. Exact versions are pinned to the latest stable releases at implementation time (M1) and recorded in `<properties>`.

| Action | Artifact | Reason |
|--------|----------|--------|
| Remove | `selenium-server` | Only needed to *run* a grid, not to talk to one. |
| Remove | `jbrowserdriver` | Unmaintained; drags Selenium 3.8 / Guava 20 / old Jetty. |
| Remove | `simple-se-pageobjects`, `javafaker`, `commons-io`, `guava`, `gson`, `commons-collections4`, `univocity-parsers`, `commons-lang3` | Unused (§1.3). Re-add individually when a real use appears (YAGNI). |
| Remove | `testng-extentsreport`, `extentreports` | Phase 4. |
| Remove | `allure-junit-platform` | No JUnit. |
| Remove | `allure-environment-writer` | Pulls TestNG 6 + Allure 2.8; replaced by a ~15-line `EnvironmentWriter` writing `environment.properties`. |
| Upgrade | `selenium-java` 3.11 → 4.x (BOM) | D2. |
| Upgrade | `rest-assured` 5.4 → latest 5.x, scope **compile** | The API engine lives in `src/main`. |
| Keep/upgrade | `testng`, `owner`, `lombok` (provided, version that supports the chosen JDK), `slf4j-api` + `slf4j-simple` | Used. |
| Add | `allure-testng`, `allure-rest-assured` (via BOM) | Phase 4. |
| Add | `jackson-databind` (via BOM), `assertj-core` | Single JSON lib; D6. |
| Remove | `json-path`, `hamcrest` explicit declarations | Come transitively with rest-assured; not used directly. |

Add `maven-enforcer-plugin` with `dependencyConvergence` + `requireJavaVersion` so the §1.3 conflicts cannot silently return.

### 3.2 Build plugins

| Plugin | Configuration |
|--------|---------------|
| `maven-compiler-plugin` | `<release>${java.version}</release>` (replaces source/target), Lombok annotation-processor path. Drop `fork`/`alwaysNew` (slower, no benefit). |
| `maven-surefire-plugin` | `suiteXmlFiles` → `${suite}` property defaulting to `src/test/resources/suites/all.xml` (fixes A1). `argLine` = `-javaagent:${org.aspectj:aspectjweaver:jar}` resolved via `maven-dependency-plugin:properties` (no hard-coded local-repo path). `systemPropertyVariables` pass `env`, `browser`, `headless`, `gridUrl`. |
| `aspectjweaver` | Latest 1.9.x that supports the chosen JDK (fixes A12). |
| `allure-maven` | `mvn allure:serve` / `allure:report`, results dir `target/allure-results`. |
| `fmt-maven-plugin` | Goal `check` bound to `verify` (CI fails on unformatted code); devs run `mvn fmt:format` (fixes A11). |
| `maven-enforcer-plugin` | As above. |

Parallelism lives in the suite XML (`parallel="methods" thread-count="4" data-provider-thread-count="4"`), not surefire, so the same suite behaves identically from the IDE and Maven.

### 3.3 Extent → Allure

1. Delete Extent dependencies and the `ExtentTestNgFormatter` line in `META-INF/services/org.testng.ITestNGListener`. There are no `ExtentTest`/`ExtentReports` calls or spark/HTML configs in code, so nothing else to strip.
2. **Do not** register `AllureTestNg` in suite XML or our service file — `allure-testng` self-registers via its own ServiceLoader entry; registering twice duplicates every result.
3. Tests: `@Epic` / `@Feature` / `@Story` / `@Severity` / `@Owner`; page and client methods: `@Step`.
4. Failure attachments (web): in `WebDriverLifecycleListener.afterInvocation`, **before** quitting the driver, if `!testResult.isSuccess()`: screenshot (PNG), page source (HTML), browser console log (Chrome/Edge via logging prefs / BiDi; skipped with a debug log on browsers that don't support it). Why here and not `onTestFailure`: TestNG calls `afterInvocation` before result listeners, so this is the last point the driver is guaranteed alive, and doing capture + quit in one place removes ordering dependencies between listeners.
5. Failure attachments (API): `AllureRestAssured` filter attaches every request/response (method, URL, headers, body, status) to the current step automatically.
6. `EnvironmentWriter` (in an `ISuiteListener.onStart`) writes env, browser, base URLs, Java/Selenium versions to `allure-results/environment.properties`.

---

## 4. Concurrency & Thread-Safety Design

| State | Holder | Lifecycle |
|-------|--------|-----------|
| `WebDriver` | `DriverManager`: `private static final ThreadLocal<WebDriver>` with `get()` that throws `FrameworkException("No driver bound — is the test annotated @NeedBrowser?")` instead of returning null | Created in `beforeInvocation` for `@NeedBrowser` test methods; in `afterInvocation`: `try { attachArtifactsIfFailed(); } finally { try { driver.quit(); } finally { DriverManager.remove(); } }` |
| Config | OWNER `ConfigCache` | Immutable after first load; safe to share. |
| `RequestSpecification` | None — built fresh per request | No cleanup needed. |
| Auth tokens | `TokenCache` (`ConcurrentHashMap`, atomic `compute`) | Process lifetime; entries expire by timestamp. |
| Last request/response | Not stored — Allure filter attaches inline | No `static Response` anywhere. |
| Allure attachments | Allure's own per-thread lifecycle (`Allure.getLifecycle()`) | Attach only from the test thread (inside `afterInvocation`, which runs on the test's thread). |
| Per-test scratch data | Local variables / `ITestResult.setAttribute` | Scoped to one invocation; no `ITestContext` attributes for per-test data (shared across all methods of a `<test>` → races under `parallel="methods"`). |
| Suite-wide shared data (if ever needed) | `ITestContext`/`ISuite` attribute holding a `ConcurrentHashMap` created once in `onStart` | Read-mostly. |

**Rules enforced in review:** no non-`final` `static` fields in `core` or tests; any `ThreadLocal` must have a matching `remove()` in a `finally`; page/client instances are never cached in statics.

**Why `IInvokedMethodListener` and not `@BeforeMethod` in a base class:** it works for every test without inheritance (tests don't need to extend a `BaseTest`), and TestNG invokes it on the same thread as the test method under all `parallel` modes.

**Verification of thread safety (M4):** a test class with `@Test(invocationCount = 8, threadPoolSize = 4)` that records `driver` identity hash + thread id and asserts each invocation got a distinct, non-quit driver; plus a run of the full suite with `parallel="methods" thread-count="4"` three times in a row with zero flakes.

---

## 5. Refactoring Roadmap

Each milestone is one commit (or small PR), compiles, and ends with `mvn clean verify` green (web tests run headless against the-internet.herokuapp.com).

| M | Milestone | Changes | Verify |
|---|-----------|---------|--------|
| M0 | Baseline | Fix suite path (A1), make `pageFactoryTest` assert, set Java release per D1. No structural change. | `mvn clean verify -Dsuite=…/HerokuAppSuite.xml` green — establishes the safety net. |
| M1 | POM hygiene (non-Selenium) | Remove unused deps (§3.1), Extent removal, BOMs, enforcer, compiler/surefire/fmt/aspectj/allure-maven config. | `mvn verify` green; `mvn dependency:analyze` shows no unused declared deps; enforcer passes. |
| M2 | Dead code removal | Delete files in §1.2, `TestNGListenerInvoker` + `listeners.txt`; register `DriverListener` directly in the TestNG service file. | Green; `git grep` finds no commented-out code blocks. |
| M3 | Selenium 4 + config + driver strategy | OWNER config + env files, `DriverStrategy` family, `DriverFactory`, hardened `DriverManager`, custom exceptions. Remove `jbrowserdriver`, `selenium-server`. | Green on chrome and firefox (`-Dbrowser=`), headless; unknown browser fails fast with `ConfigurationException`. |
| M4 | Lifecycle + Allure failure artifacts | `WebDriverLifecycleListener` (replaces `DriverListener`) with try/finally/remove + screenshot/DOM/console attachments; `EnvironmentWriter`. | Deliberately failing test shows 3 attachments in `allure serve`; concurrency test from §4 passes. |
| M5 | Web layer | `BasePage`, `Waits`, move `HomePage` to `src/test`, fluent pages with `@Step`, delete `elements/` + `internals/`, `@Epic/@Feature/...` on tests, AssertJ. | Green; Allure shows step tree. |
| M6 | API layer | `RequestSpecFactory`, `AuthProvider`, `TokenCache`, sample client + POJOs + tests for the target from D5, `api.xml` suite. | Green; Allure shows request/response attachments; `parallel="methods"` run of API suite green. |
| M7 | Docs | Update `README.md` and `CLAUDE.md` (commands, config flags, architecture). | Docs match the commands that actually work. |

Out of scope unless requested: CI pipeline file, Docker/Selenoid compose file, multi-module split.

---

## 6. Implementation notes (deviations from the plan)

| Plan | Implemented | Why |
|------|-------------|-----|
| Lombok `@Value @Builder @Jacksonized` POJOs | **Java records** + Jackson annotations; Lombok removed | Records are immutable, need no annotation processor, and Jackson 2.12+ maps them natively, so one less dependency. |
| `selenium-java` aggregate | Individual modules (`api`, `support`, `remote-driver`, `chrome/firefox/edge/safari-driver`) | Satisfies `dependency:analyze` and avoids pulling every CDP version. |
| Separate `RemoteStrategy` | Grid support in the `DriverStrategy.create` template method | Reuses each browser's options for remote sessions, so they don't need duplicating. |
| `AuthProvider.token()` | `AuthProvider.authenticate(RequestSpecification)` + `BearerTokenAuth` | Supports non-bearer schemes (basic, API key) without changing clients. |
| Allure 2.x API | **Allure 3.2**: `Allure.attachment(..., AttachmentOptions)` | Latest stable; each attachment appears as its own step under the test. |
| — | `ResponseSpecs.success()` (2xx check before deserializing) | Prevents a 4xx/5xx body being parsed as a model, which gives a confusing error. |
| Library versions "pinned at M1" | Selenium 4.55.0, TestNG 7.12.0, Rest Assured 7.0.0, Allure 3.2.0, Jackson 2.23.1, AspectJ 1.9.27, OWNER 1.0.12; slf4j pinned to 2.0.20 for convergence | Latest stable releases on 2026-12-16. |

Verified: `mvn clean verify -Dheadless=true` green on three consecutive runs (14 tests across web, API and the parallel driver-isolation self-test). A temporary deliberately failing web test (since deleted) produced screenshot, page source and console-log attachments, and `-Dbrowser=netscape` fails fast with `ConfigurationException`. Firefox, Edge, Safari and Grid paths compile but were **not** run, because only Chrome is installed on the dev machine.

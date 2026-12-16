# Test Automation Framework

TestNG framework for Web (Selenium 4) and API (Rest Assured) tests, with Allure reporting and parallel execution out of the box.

- Annotate a test method with `@NeedBrowser` and a per-thread WebDriver is started before it and quit after it, with no base class needed.
- Failed web tests get a screenshot, page source and browser console log attached to the Allure report automatically.
- API calls are recorded in Allure (request, response, headers, status) through the `AllureRestAssured` filter.
- Environments (`dev`, `qa`, `stage`), browsers and Selenium Grid are chosen through configuration, not code.

## Prerequisites

- JDK 21+
- Maven 3.6.3+
- A local browser (Chrome by default). Selenium Manager downloads the matching driver automatically.

## Running

```bash
mvn clean verify                                   # all suites (web + API + framework self-test), then format check
mvn clean test -Dsuite=src/test/resources/suites/web.xml
mvn clean test -Dsuite=src/test/resources/suites/api.xml
mvn test -Dtest=HerokuAppTest#homePageShowsWelcomeHeading

mvn allure:serve                                   # open the Allure report from target/allure-results
mvn fmt:format                                     # apply google-java-format (the build fails on unformatted code)
```

## Configuration

Values come from `src/test/resources/config/<env>.properties`. Any key can be overridden with `-Dkey=value`.

| Key | Default | Meaning |
|-----|---------|---------|
| `env` | `qa` | Selects `config/<env>.properties` |
| `browser` | `chrome` | `chrome`, `firefox`, `edge`, `safari` |
| `headless` | `false` | Headless Chromium/Firefox |
| `gridUrl` | unset (local) | Selenium Grid / Selenoid hub URL |
| `baseUrl` | per env | Web app under test |
| `apiBaseUrl` | per env | API under test |
| `explicitWaitSeconds` | `10` | Explicit wait timeout |

Example: `mvn clean verify -Denv=stage -Dbrowser=firefox -Dheadless=true -DgridUrl=http://localhost:4444`

Browser precedence for a test: `-Dbrowser`, then `@NeedBrowser(name = "...")`, then the configured `browser`.

The sample targets are https://the-internet.herokuapp.com (web) and https://httpbin.org (API). Point the env files at your own systems.

See `SPEC.md` for the architecture and design decisions.

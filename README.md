# Web Automation Framework for Java

[![Web](https://github.com/EswaranSundarrajan-SDET/Web-Automation-Framework-Java/actions/workflows/web.yml/badge.svg?branch=main)](https://github.com/EswaranSundarrajan-SDET/Web-Automation-Framework-Java/actions/workflows/web.yml)
[![API](https://github.com/EswaranSundarrajan-SDET/Web-Automation-Framework-Java/actions/workflows/api.yml/badge.svg?branch=main)](https://github.com/EswaranSundarrajan-SDET/Web-Automation-Framework-Java/actions/workflows/api.yml)
[![Acceptance](https://github.com/EswaranSundarrajan-SDET/Web-Automation-Framework-Java/actions/workflows/acceptance.yml/badge.svg?branch=main)](https://github.com/EswaranSundarrajan-SDET/Web-Automation-Framework-Java/actions/workflows/acceptance.yml)

Write Gherkin scenarios for web UI and HTTP APIs. TestNG runs scenarios in parallel. Selenium uses a separate local or Grid session per UI scenario. REST Assured builds an independent request on each attempt. Cucumber and ExtentReports record the results.

[Framework structure and execution flow](AUTOMATION_FRAMEWORK.md) · [Acceptance checks](ACCEPTANCE.md) · [Approved screenshots](docs/review/README.md)

## Start with the API suite

Install JDK 17 and Maven 3.9.x and verify the Java version with `mvn -v`. Run from the project root. The quoted arguments work in PowerShell and Bash.

```sh
mvn clean test "-Dtest=BookingApiTest,ApiClientTest"
```

The suite runs three booking scenarios against [Restful Booker](https://restful-booker.herokuapp.com) and six local HTTP checks. It requires no browser. Each demo scenario creates its own booking. Updates use a token. The suite never deletes a booking. Use an isolated test service for real data.

## Run hybrid UI and API scenarios

```sh
mvn clean test "-Dtest=BookingUiApiTest" "-Dbrowser=chrome"
```

The [hybrid feature](src/test/resources/features/integration/booking-ui-api.feature) exercises three paths against Restful Booker. Each scenario has its own booking ID and one browser, even when run in parallel.

| Tag | What the test verifies |
|---|---|
| `@api-to-ui` | REST Assured creates the booking. The browser fetches it by ID and displays the saved fields. |
| `@ui-to-api` | Selenium fills and submits a form. REST Assured uses the ID from the confirmation to verify the entire saved record. |
| `@round-trip` | Selenium creates the booking. The API changes its guest name. The browser refreshes and checks the same booking and its unchanged fields. |

The [browser form and confirmation view](src/test/resources/fixtures/booking.js) are test fixtures that make real requests. Authentication for PATCH stays in Java. Replace `BookingPage` with your application's page object when adopting this pattern.

Run just the hybrid scenarios with `mvn clean test "-Dtest=AutomationTest" "-Dcucumber.filter.tags=@hybrid"`. The original `@integration` tag also selects them. Select one path by substituting its tag from the table.

## Run web tests

Install Chrome, Firefox or Edge. Node.js and npm provide the pinned axe accessibility script. Install it once per checkout. Selenium Manager can download matching local drivers.

```sh
npm install --no-save --ignore-scripts axe-core@4.10.3
mvn clean test "-Dtest=AutomationTest" "-Dcucumber.filter.tags=@web" "-Dbrowser=chrome"
```

To execute UI-only, API-only and hybrid scenarios together with one Cucumber and Extent report, run `mvn clean test "-Dtest=AutomationTest"` after installing axe. For a two-slot Grid, add `"-Dexecution.mode=grid" "-Dtest.threads=2"`.

The web scenarios use [The Internet](https://the-internet.herokuapp.com) and a [local controls fixture](src/test/resources/fixtures/controls.html). A plain `mvn clean test` runs the web, API and integration scenarios, plus framework tests. The two opt-in Grid tests report skips unless explicitly enabled.

| Run | Command |
|---|---|
| Headed Firefox | `mvn test "-Dtest=AutomationTest" "-Dcucumber.filter.tags=@web" "-Dbrowser=firefox" "-Dheadless=false"` |
| Web and API smoke tests | `mvn test "-Dtest=AutomationTest" "-Dcucumber.filter.tags=@smoke"` |
| Framework tests without demo services | `mvn test "-Dtest=FrameworkValidationTest,ApiClientTest,ExtentHtmlTest"` |
| Scenario retry proof | `mvn test "-Dtest=AutomationTest" "-Dcucumber.filter.tags=@retry-acceptance" "-Dscenario.retry.count=1"` |

## Run on Selenium Grid

Use Docker Compose with enough memory for the hub and three nodes. Wait for two slots per browser at [Grid UI](http://localhost:4444/ui). The web suite needs the axe script installed above.

```sh
docker compose -f docker-compose.grid.yml up -d
mvn clean test "-Dtest=AutomationTest,ParallelGridTest,FrameworkValidationTest" "-Dcucumber.filter.tags=@web or @grid-download" "-Dexecution.mode=grid" "-Dbrowser=chrome" "-Dtest.threads=2" "-Dverify.grid.parallel=true"
mvn test "-Dtest=AutomationTest" "-Dcucumber.filter.tags=@visual" "-Dexecution.mode=grid" "-Dbrowser=chrome"
docker compose -f docker-compose.grid.yml down
```

Replace `chrome` with `firefox` or `edge` to exercise another node. Use the pinned Linux Grid images for visual checks. A local browser may render different fonts and controls.

## Read the results

Open `target/extent.html` for an offline, expandable view of attempts, steps and failure screenshots. Open `target/cucumber.html` for the Cucumber view. Machine-readable results are in `target/cucumber.json` and `target/surefire-reports/`. A later Cucumber invocation replaces the HTML and JSON files. CI preserves the regression results, the three browser-specific hybrid reports and the Chrome combined report (`combined-ui-api`) before running later checks.

Public demo services may reset or go offline. Changing `web.url` or `api.url` alone works only for a compatible application. Adapt the sample pages, steps, payloads and assertions before using a different application. The sample credentials are public demo values. For a compatible private service, set `BOOKER_USERNAME` and `BOOKER_PASSWORD` in your environment. Keep private credentials out of Gherkin, screenshots, logs and uploaded reports.

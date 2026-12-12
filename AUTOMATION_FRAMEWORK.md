# Web Automation Framework — Java

## Overview
Hybrid Web UI and API automation using Java 17, Selenium 4, REST Assured, Cucumber BDD, TestNG, Maven and Extent Reports. No mobile automation.

## Framework structure
```text
Web-Automation-Framework-Java/
├── pom.xml
├── README.md
├── AUTOMATION_FRAMEWORK.md
├── .gitignore
├── .github/workflows/
│   ├── web.yml
│   └── api.yml
└── src/
    ├── main/java/com/automation/framework/
    │   ├── api/ApiClient.java
    │   ├── config/Config.java
    │   ├── drivers/DriverFactory.java
    │   └── ui/UiActions.java
    └── test/
        ├── java/com/automation/tests/
        │   ├── pages/LoginPage.java
        │   ├── steps/LoginSteps.java
        │   ├── steps/BookingSteps.java
        │   ├── hooks/TestHooks.java
        │   ├── runners/AutomationTest.java
        │   └── reporting/ExtentListener.java
        └── resources/
            ├── testdata/booking.json
            ├── testdata/booking-update.json
            └── features/
            ├── web/login.feature
            └── api/booking.feature
```

## Component responsibilities
| Component | Responsibility |
|---|---|
| Config | Reads JVM system properties with defaults. |
| DriverFactory | Creates and releases one ThreadLocal browser per UI scenario. |
| UiActions | Explicit waits, click, input, dropdown, hover, alerts, frames, windows, JavaScript and open shadow DOM. |
| ApiClient | Generic GET, POST, PUT and PATCH requests with headers and optional JSON body; no booking-specific endpoints. |
| LoginPage | Application-specific locators and login actions. |
| LoginSteps / BookingSteps | Bind Gherkin steps to actions and assertions. |
| TestHooks | Starts browser for @web scenarios; captures failure screenshots and quits browser. |
| AutomationTest | Cucumber TestNG runner with parallel data provider. |
| ExtentListener | Cucumber event listener for scenario and step reporting. |
| web.yml / api.yml | Separate GitHub Actions workflows and report uploads. |
| pom.xml | Dependencies, Java compiler and Maven Surefire configuration. |

## Architecture
```mermaid
flowchart TD
    M[Maven Surefire] --> T[TestNG runner]
    T --> C[Cucumber scenarios]
    C --> H{Scenario tag}
    H -->|@web| D[Before hook: start browser]
    D --> S[LoginSteps]
    S --> P[LoginPage]
    P --> U[UiActions]
    U --> W[Selenium WebDriver]
    W --> X[The Internet web application]
    H -->|@api| B[BookingSteps]
    B --> A[Generic ApiClient]
    A --> R[REST Assured]
    R --> Y[RESTful Booker service]
    X --> V[Assertions]
    Y --> V
    V --> Z[Scenario completion]
    Z --> Q[UI only: screenshot on failure and quit]
    Z --> E[Cucumber and Extent reporting]
```

## Web UI execution flow
1. Maven Surefire invokes the TestNG Cucumber runner.
2. Cucumber selects scenarios using tags and creates scenario-specific step objects.
3. The @Before("@web") hook creates the browser in ThreadLocal.
4. LoginSteps creates LoginPage, which uses UiActions and the current driver.
5. Selenium opens the login page, enters credentials and submits.
6. TestNG assertions verify the visible result message.
7. The @After("@web") hook attaches a screenshot on failure and quits the browser in a finally block.
8. Cucumber and Extent listeners record execution results.

## API execution flow
```mermaid
sequenceDiagram
    participant S as BookingSteps
    participant A as ApiClient
    participant R as REST Assured
    participant E as RESTful Booker
    S->>A: POST /booking
    A->>R: Build isolated request
    R->>E: HTTP request
    E-->>R: JSON response
    R-->>A: Response
    A-->>S: Response and booking ID
    S->>A: GET booking or authenticated PUT/PATCH
    A->>R: Execute
    R->>E: HTTP request
    E-->>S: Response through client layers
    S->>S: Assert status and booking name
```
Each API scenario creates its own booking. PUT/PATCH obtain a demo authentication token and send it in a Cookie header. API-only scenarios do not start a browser. DELETE is excluded; demo bookings are not cleaned up by this suite.

## Parallel execution
```mermaid
flowchart TD
    T[TestNG parallel DataProvider] --> W1[Worker 1: UI scenario]
    T --> W2[Worker 2: UI scenario]
    T --> W3[Worker 3: API scenario]
    T --> W4[Worker 4: API scenario]
    W1 --> D1[ThreadLocal browser 1]
    W2 --> D2[ThreadLocal browser 2]
    W3 --> A1[Independent booking and request]
    W4 --> A2[Independent booking and request]
    D1 --> R[Reports]
    D2 --> R
    A1 --> R
    A2 --> R
```
Four data-provider threads are configured. DriverFactory removes the ThreadLocal entry after quitting. API requests are constructed independently without changing global REST Assured settings. Parallel runtime behavior passed CI on commit b32ef609.

## Configuration and execution
Prerequisites: Java 17, Maven, and Chrome/Firefox/Edge for UI tests.
```bash
mvn clean test -Dcucumber.filter.tags="@web or @api"
mvn clean test -Dcucumber.filter.tags="@web"
mvn clean test -Dcucumber.filter.tags="@api"
mvn clean test -Dcucumber.filter.tags="@smoke"
mvn test -Dbrowser=firefox -Dheadless=false
mvn test -Dtimeout=20
```
| Property | Default |
|---|---|
| browser | chrome |
| headless | true |
| timeout | 15 seconds |
| web.url | https://the-internet.herokuapp.com |
| api.url | https://restful-booker.herokuapp.com |

## CI and reporting
GitHub Actions runs separate web and API workflows on push, pull request and manual dispatch. Each installs Java 17, runs Maven with the relevant tag and uploads HTML reports even after a failed test run.

Reports: target/cucumber.html, target/cucumber.json, target/extent.html. Failure screenshots are attached to Cucumber scenarios.

## Current limitations
Core regression passed on commit b32ef609: 73 passed, one intentional skip. Full release acceptance still requires the evidence below. Public demo endpoints can be unavailable or reset data.

## Common API client
API step definitions call ApiClient directly. No application-specific client class is required. The generic send method supports query and path parameters; authentication is supplied via headers. Booking JSON payloads live in test resources. GET retries and shared operation exceptions are implemented. Mutating requests are not automatically retried.

## Resilience
- Retry.run provides bounded retries with interruption handling and preserves original causes in AutomationException.
- UI visibleWithFallback(primary, alternatives...) uses explicit waits and retries transient lookup failures. Click itself is not replayed.
- GET retries transport failures and HTTP 502/503/504; POST, PUT and PATCH are not replayed. Exhausted transient GET responses raise AutomationException.
- Configure ui.retry.attempts (default 2) and api.retry.attempts (default 3).
- This is deterministic fallback, not AI-based self-healing. UI action boundaries preserve exception causes.

## Selenium Grid and CI parallel execution
Local execution remains the default. Start the multi-browser Grid using `docker compose -f docker-compose.grid.yml up -d`. Wait for browser nodes to register at http://localhost:4444/ui before running:

```bash
mvn clean test -Dcucumber.filter.tags="@web" -Dexecution.mode=grid -Dgrid.url=http://localhost:4444 -Dbrowser=chrome -Dtest.threads=2
```

Use firefox or edge for other browsers. Stop the Grid using `docker compose -f docker-compose.grid.yml down`. Each node has two slots; overriding CPU-based limits requires sufficient host resources. GitHub Actions runs three independent standalone Grid services via browser matrix, two scenario workers per job, with separate report artifacts. API workflow remains independent. Concurrent sessions were verified in all three browser jobs on commit b32ef609.

```mermaid
flowchart TD
 A[GitHub Actions] --> B[Chrome Grid job]
 A --> C[Firefox Grid job]
 A --> D[Edge Grid job]
 A --> E[Independent API workflow]
 B --> F[Two TestNG workers]
 C --> G[Two TestNG workers]
 D --> H[Two TestNG workers]
```

## Expanded UI framework
UiActions now covers selection, keyboard/mouse, alerts, frames, windows, tables, upload, scrolling, screenshots and nested open shadow roots. WaitHelper centralizes explicit conditions. BasePage shares scenario-local actions. TestDataReader reads JSON/properties. Retry logs through Log4j2; Extent consumes Cucumber image attachments. ControlsPage and controls.feature exercise ten additional demo controls. FileHelper supports local completion and managed Grid transfer. Date picker, custom application widgets, accessibility and visual baselines require additional fixtures. Scenario retries and exception boundaries are implemented; parallel isolation passed CI.

## Quality validation
The existing control suite is supplemented by deterministic radio, shadow DOM and fallback locator scenarios. FrameworkValidationTest checks retry recovery, exhaustion, permanent failures and screenshot comparison. CI installs axe-core 4.10.3 and runs the accessibility fixture. Local accessibility execution requires `npm install --no-save --ignore-scripts axe-core@4.10.3`. Visual regression is opt-in via `mvn test -Dcucumber.filter.tags="@visual"`; place a reviewed screenshot for the selected browser in visual-baselines/<browser>.png. Baselines are never automatically approved. This pixel comparator requires stable viewport, fonts and browser versions. Advanced controls and parallel isolation passed CI.

### Advanced controls and Grid downloads
AdvancedControls supports native date inputs, exact autocomplete options and keyboard range controls. Managed Grid downloads require se:downloadsEnabled and a Grid node with managed downloads enabled. The @grid-download scenario validates downloaded content; CI includes it and publishes a consolidated browser test-count summary. Visual baseline approval remains manual. Custom calendars and application-specific controls require page-level adapters.

### Remaining reliability features
UI action boundaries now preserve exception causes using ExceptionHandler. Scenario retry defaults to zero; explicitly tag a safe scenario @retryable and pass -Dscenario.retry.count=1 (maximum two). Do not retry non-idempotent scenarios. ParallelGridTest uses two worker threads and barriers to assert simultaneous independent session IDs; CI enables it. Docker Compose enables managed downloads. Capture visual candidates with `mvn test -Dcucumber.filter.tags="@visual-candidate"`, review target/visual-candidates/<browser>.png, then copy an approved candidate to visual-baselines/<browser>.png. No baseline is automatically approved.

## Release acceptance
Core regression evidence: commit b32ef609, web run 48981901291, API run 48981900892. New acceptance workflow verifies actual scenario retry and runs OWASP dependency-check with CVSS >= 7 blocking. Configure NVD_API_KEY if needed for feed access. Web CI captures Extent report preview and visual candidates and performs 20 repeated Grid session lifecycle checks per browser. Review candidate PNGs before approving baselines. A generated preview is not human visual approval. Dependency audit covers Maven dependencies, not all container or OS packages. See ACCEPTANCE.md for evidence and limitations.

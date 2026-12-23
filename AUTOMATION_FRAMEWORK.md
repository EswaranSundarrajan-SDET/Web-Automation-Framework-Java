# Java API + UI automation structure

The package tree combines both Maven source roots. The reusable code is in [src/main/java](src/main/java/com/automation). The application code and tests are in [src/test/java](src/test/java/com/automation). For example, `ApiClient` ships with the framework while `AuthApi` and `BookingApi` live in the test source root.

```text
com.automation
├── api
│   ├── ApiClient.java
│   ├── AuthApi.java
│   └── BookingApi.java
├── base
│   ├── BasePage.java
│   └── BaseTest.java
├── models
│   ├── BookingRequest.java
│   ├── BookingResponse.java
│   └── LoginRequest.java
├── pages
│   ├── BookingPage.java
│   ├── ControlsPage.java
│   └── LoginPage.java
├── tests
│   ├── api
│   │   ├── ApiClientTest.java
│   │   └── BookingApiTest.java
│   ├── frameworkvalidation
│   │   ├── ExtentHtmlTest.java
│   │   ├── FrameworkValidationTest.java
│   │   ├── GridLifecycleTest.java
│   │   ├── ParallelGridTest.java
│   │   └── ReportPreviewIT.java
│   ├── hooks
│   │   └── TestHooks.java
│   ├── integration
│   │   └── BookingUiApiTest.java
│   ├── reporting
│   │   ├── ExtentHtml.java
│   │   └── ExtentListener.java
│   ├── runners
│   │   ├── AutomationTest.java
│   │   └── ScenarioRetry.java
│   └── steps
│       ├── BookingSteps.java
│       ├── ControlsSteps.java
│       ├── LoginSteps.java
│       ├── QualitySteps.java
│       └── RetryAcceptanceSteps.java
└── utils
    ├── ConfigReader.java
    ├── DriverFactory.java
    ├── FileHelper.java
    ├── Retry.java
    ├── TestDataFactory.java
    ├── TestDataReader.java
    ├── errors
    │   ├── AutomationException.java
    │   └── ExceptionHandler.java
    ├── locators
    │   └── LocatorDefinition.java
    └── ui
        ├── AccessibilityHelper.java
        ├── AdvancedControls.java
        ├── UiActions.java
        ├── VisualHelper.java
        └── WaitHelper.java
```

## Test resources

```text
src/test/resources
├── features
│   ├── api
│   │   └── booking.feature
│   ├── integration
│   │   └── booking-ui-api.feature
│   └── web
│       ├── controls.feature
│       ├── framework-validation.feature
│       ├── login.feature
│       └── retry-acceptance.feature
├── fixtures
│   ├── booking.js
│   └── controls.html
├── log4j2.xml
└── testdata
    ├── booking-update.json
    └── booking.json
```

The project root contains [pom.xml](pom.xml), [docker-compose.grid.yml](docker-compose.grid.yml), [approved images](visual-baselines), [review evidence](docs/review/README.md) and [CI workflows](.github/workflows). Maven creates the `target/` directory during execution.

## Package responsibilities

| Package | Responsibility |
|---|---|
| `api` | `ApiClient` builds REST Assured requests. `AuthApi` obtains a token. `BookingApi` owns booking paths, HTTP verbs and typed responses. |
| `base` | `BasePage` exposes scenario-local UI actions and waits. `BaseTest` shares Cucumber glue, parallel TestNG data providers, retry policy and reporting. |
| `pages` | `LoginPage` and `ControlsPage` wrap The Internet. `BookingPage` submits bookings, reads confirmations and refreshes persisted data in the hybrid scenarios. |
| `models` | Java records map the login, booking payload and creation response. The response includes the server-assigned ID. |
| `utils` | Configuration, browser lifecycle, retry, local and managed downloads, classpath resource loading and typed test data. |
| `utils.ui` | Explicit waits, keyboard and mouse actions, windows, alerts, frames, tables, upload, open shadow roots, native dates, autocomplete, sliders, accessibility and pixel comparisons. |
| `utils.errors`, `utils.locators` | Preserve the cause of operation failures and group reviewed fallback locators. |
| `tests` | Focused API and integration runners, the combined runner, hooks, step definitions, reporting and framework validation. |

## Execution flow

```mermaid
flowchart TD
  M[Maven Surefire] --> T[BaseTest and TestNG]
  T --> C{Cucumber scenario}
  C -->|Web| D[TestHooks starts WebDriver]
  D --> P[Page objects and UI actions]
  C -->|API| B[BookingSteps]
  B --> A[BookingApi and AuthApi]
  A --> R[ApiClient and REST Assured]
  C -->|Hybrid| I[Share the booking ID across UI and API]
  P --> V[Verify results]
  I --> V
  R --> V
  V --> H[Attach failure evidence and release browser]
  H --> E[Cucumber and Extent reports]
```

### Choose one Cucumber entry point

| Entry point | Scope |
|---|---|
| `AutomationTest` | Default suite with `@web or @api or @hybrid or @integration`. Set `-Dcucumber.filter.tags` to override the default. An empty selection fails. |
| `BookingApiTest` | All scenarios under `features/api`. Each scenario creates its own booking. The read, PATCH and PUT flows verify response fields and a fresh GET. |
| `BookingUiApiTest` | All scenarios under `features/integration`. The `@hybrid` and `@integration` tags select the same three cross-channel scenarios. |

Surefire excludes the two focused runners during default discovery to avoid replaying scenarios. Select either with `-Dtest=BookingApiTest` or `-Dtest=BookingUiApiTest`. Each invocation writes the same report paths. Run the combined entry point when one report must cover multiple suites.

### Hybrid execution

`BookingSteps` keeps the server-issued ID, request, response and page object on the scenario instance. REST Assured and Selenium share that ID. Assertions compare the saved data with the expected Java record. The browser receives no authentication token. Each form submission includes a unique first name so a read of another parallel scenario's record fails the comparison.

| Test tag | Write | Independent verification |
|---|---|---|
| `@api-to-ui` | REST Assured POST | Browser GET followed by Selenium assertions |
| `@ui-to-api` | Browser form POST | REST Assured GET using the ID shown on screen |
| `@round-trip` | Browser form POST and authenticated API PATCH | REST Assured GET and a browser refresh for the same ID |

```mermaid
sequenceDiagram
    participant S as BookingSteps
    participant B as BookingPage
    participant A as BookingApi
    participant R as Restful Booker
    S->>B: Enter and submit booking
    B->>R: Browser POST /booking
    R-->>B: Booking and ID
    B-->>S: Read ID from confirmation
    S->>A: Change the guest name
    A->>R: PATCH /booking/{id}
    A->>R: GET /booking/{id}
    R-->>A: Persisted booking
    A-->>S: Check saved fields
    S->>B: Refresh the current booking
    B->>R: Browser GET /booking/{id}
    R-->>B: Updated booking
    B-->>S: Compare visible fields
```

The browser visits `/ping` to establish the service origin and mounts [booking.js](src/test/resources/fixtures/booking.js) in that tab. The view uses an actual HTML form, submits once, and fetches fresh booking data on refresh. This is a test-owned UI for exercising the real booking service. Replace the page object to test an external website.

Use `@web` for UI-only scenarios, `@api` for browser-free API scenarios, and `@hybrid` for scenarios that cross both layers. Tag new hybrid scenarios with `@integration` too for compatibility with that selector. `TestHooks` starts one browser even if both tags are present. Reuse Cucumber steps across the feature folders. Keep mutable state on the scenario instance and keep endpoint details in the API classes.

### Concurrency and recovery

Each scenario has its own step objects. `DriverFactory` stores one browser per active UI thread. `TestHooks` captures a failure screenshot before teardown, and the factory clears its thread-local reference even if quit fails. The API-only runner starts no browser.

An explicit wait can look up a replacement element if the original goes stale or is disabled. The final click happens once. REST Assured uses a fresh specification for each GET attempt. A transport exception or a 502, 503 or 504 response can trigger another GET. POST, PUT and PATCH each have one framework attempt. Use `@retryable` only on scenarios that can safely repeat.

## Runtime configuration

| Setting | Default | Meaning |
|---|---|---|
| `browser` | `chrome` | Use `chrome`, `firefox` or `edge` in lowercase. |
| `headless` | `true` | Set to `false` to inspect a local session. |
| `execution.mode` | `local` | Select `grid` for RemoteWebDriver. |
| `grid.url` | `http://localhost:4444` | Grid root with a working `/status` endpoint. |
| `test.threads` | 4 | Parallel Cucumber workers. Web CI uses two per browser. |
| `web.url` | `https://the-internet.herokuapp.com` | Login and controls service. |
| `api.url` | `https://restful-booker.herokuapp.com` | Booking service. Use `BOOKER_USERNAME` and `BOOKER_PASSWORD` for private test environments. |
| `timeout` | 15 seconds | Explicit element wait per lookup attempt. |
| `api.timeout` | 20 seconds | HTTP connect, request and read timeouts. |
| `ui.retry.attempts` / `api.retry.attempts` | 2 / 3 | Total attempts, including the first one. |
| `scenario.retry.count` | 0 | Extra attempts for `@retryable`, capped at 2. |
| `axe.path` | `node_modules/axe-core/axe.min.js` | Script used by `@accessibility` on the controls fixture. |
| `visual.threshold` | 0.0001 | Maximum fraction of changed pixels, or 0.01%. Dimensions must match. |
| `verify.grid.parallel` / `verify.grid.lifecycle` | `false` | Enable the named Grid tests explicitly on a dedicated Grid. |
| `grid.lifecycle.cycles` | 100 in the CI web workflow; 20 for the earlier baseline run | Number of sessions created and closed in the cleanup check. The workflow supports 20, 50 or 100 cycles.

See [run commands](README.md) and [acceptance evidence](ACCEPTANCE.md).

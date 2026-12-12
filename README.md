# Web-Automation-Framework-Java

Java 17 hybrid Web UI + API automation using Selenium, REST Assured, Cucumber, TestNG and Maven.

## Architecture
```mermaid
flowchart TD
 F[Feature files] --> S[Step definitions]
 S --> P[Page objects]
 S --> A[Generic REST Assured client]
 P --> U[UI actions]
 U --> D[ThreadLocal WebDriver]
 H[Scenario hooks] --> D
 S --> R[Cucumber and Extent reports]
```
Reusable code lives in src/main/java/com/automation/framework; application-specific pages, steps, hooks, runners and reporting live in src/test/java/com/automation/tests. Feature files are split by web and api.

## Run
Install Java 17, Maven and a supported browser for UI tests.
- All: `mvn clean test -Dcucumber.filter.tags="@web or @api"`
- UI: `mvn test -Dcucumber.filter.tags="@web"`
- API: `mvn test -Dcucumber.filter.tags="@api"`
- Firefox: `mvn test -Dbrowser=firefox`
- Headed: `mvn test -Dheadless=false`

UI uses the-internet.herokuapp.com; API uses restful-booker.herokuapp.com. Override with web.url and api.url system properties. Public demo services may be unavailable or reset data. API tests create independent bookings; deletion is intentionally excluded. Four parallel scenario threads are configured. API scenarios do not start a browser. Reports: target/cucumber.html and target/extent.html. Separate CI workflows run UI and API.

Explicit waits poll for transient stale elements during lookup; bounded lookup retries and explicit fallback locators are implemented; whole-scenario retries are opt-in. No mobile automation. Compilation and runtime validation are required.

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

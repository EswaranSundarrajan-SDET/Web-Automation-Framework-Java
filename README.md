# Web-Automation-Framework-Java

Java 17 hybrid Web UI + API automation using Selenium, REST Assured, Cucumber, TestNG and Maven.

## Architecture
```mermaid
flowchart TD
 F[Feature files] --> S[Step definitions]
 S --> P[Page objects]
 S --> B[Booking client]
 P --> U[UI actions]
 U --> D[ThreadLocal WebDriver]
 B --> A[Generic REST Assured client]
 H[Scenario hooks] --> D
 S --> R[Cucumber and Extent reports]
```
Reusable code lives in src/main/java/com/automation/framework; application-specific pages, clients, steps, hooks, runners and reporting live in src/test/java/com/automation/tests. Feature files are split by web and api.

## Run
Install Java 17, Maven and a supported browser for UI tests.
- All: `mvn clean test`
- UI: `mvn test -Dcucumber.filter.tags="@web"`
- API: `mvn test -Dcucumber.filter.tags="@api"`
- Firefox: `mvn test -Dbrowser=firefox`
- Headed: `mvn test -Dheadless=false`

UI uses the-internet.herokuapp.com; API uses restful-booker.herokuapp.com. Override with web.url and api.url system properties. Public demo services may be unavailable or reset data. API tests create independent bookings; deletion is intentionally excluded. Four parallel scenario threads are configured. API scenarios do not start a browser. Reports: target/cucumber.html and target/extent.html. Separate CI workflows run UI and API.

Explicit waits poll for transient stale elements during lookup; automatic scenario retries and self-healing are not implemented. No mobile automation. Compilation and runtime validation are required.

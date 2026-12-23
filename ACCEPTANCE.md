# Java framework acceptance

Use all three workflows for the same commit. GitHub displays the latest run of each on the [Actions page](https://github.com/EswaranSundarrajan-SDET/Web-Automation-Framework-Java/actions). A successful browser summary alone covers only the regression phase.

| Check | Evidence |
|---|---|
| Web regression | [Web workflow](.github/workflows/web.yml) runs Chrome, Firefox and Edge on separate two-slot Grids. Each job executes 17 scenarios, four framework tests and one parallel-session test. The summary rejects absent results, failures, errors and skips. |
| API and integrations | [API workflow](.github/workflows/api.yml) runs the three booking scenarios and six local HTTP checks. Each browser job runs three `@hybrid` scenarios through `BookingUiApiTest` with two workers. CI checks both directions, the round trip, a distinct WebDriver session for each scenario and matching Extent counts. The API-only job fails if a browser starts. Chrome checks for at least 22 unique scenarios across all three feature folders in a combined run. |
| Extent HTML | `ExtentHtmlTest` checks escaped text, failure screenshots, result counts and the runtime classpath. `ReportPreviewIT` opens the report in each browser, counts scenarios and steps against Cucumber JSON, expands a scenario and saves a PNG. |
| Retry | The isolated probe fails deliberately on attempt one and succeeds on attempt two. CI checks both markers, exactly one retry cycle and both results in the Extent report. TestNG records the first attempt as skipped. |
| Visual comparison | The owner approved [the three fixture images and report previews](docs/review/README.md) on 14 December 2026. Each browser compares a fresh screenshot to its own committed file. Missing files, changed dimensions or more than 0.01% changed pixels fail the check. |
| Resource cleanup | Every cycle must produce a new session ID, navigate, quit, clear the thread-local driver and restore all slots on a ready Grid. The isolated test requests garbage collection and checks weak references and JDK HTTP selector counts. |
| Dependency audit | [Acceptance workflow](.github/workflows/acceptance.yml) runs OWASP Dependency-Check for runtime and test dependencies. The CVSS threshold is 7. Feed or scan failures fail the job. |
| Documentation | [The structure check](.github/scripts/check_structure.py) compares both published trees with the source roots and checks local links, runner names and Java packages. |

## Evidence and interpretation

The [extended Grid run](https://github.com/EswaranSundarrajan-SDET/Web-Automation-Framework-Java/actions/runs/49217852973) exercised 50 distinct sessions per browser before the package move. It restored both slots on every cycle. Its memory samples prompted the additional post-cleanup checks. These are bounded lifecycle tests. They do not certify indefinite uptime or profile browser-native memory.

The production-certification pull request run on commit `3d01186fd8318b08931e673b51b1448a437dbc83` completed 100 distinct sessions per browser. Chrome, Firefox and Edge each restored both Grid slots, cleared the thread-local driver, returned to the 13–14 thread baseline, and retained zero driver references. Heap samples varied during execution (Chrome 15/23/26/16 MiB, Firefox 23/37/77/48 MiB, Edge 15/29/67/39 MiB at cycles 10/20/50/100). This is a stronger bounded test, not a long-duration leak guarantee.

The NVD feed completed successfully on the production-certification run. The Sonatype OSS Index analyzer was disabled because its required credentials were not configured; this is a coverage limitation, not a clean OSS Index result. The NVD report contained only findings below the configured CVSS 7 blocking threshold, including bundled JavaScript findings and an OpenTelemetry CPE match requiring review. Do not treat the successful threshold gate as a zero-finding report.

CI saves `web-reports-<browser>`, `booking-integration-<browser>`, `combined-ui-api`, `acceptance-images-<browser>`, `api-reports`, `retry-evidence` and `dependency-audit`. Download artifacts from the specific run before they expire. The generated demo reports contain scenario data and can include screenshots. Restrict artifact access before using private data.

### Reproduce the checks

Use a dedicated Grid with no other clients. Select 20, 50 or 100 sessions when manually running the web workflow. These commands use Chrome and PowerShell-compatible quoting.

```sh
mvn test "-Dtest=GridLifecycleTest" "-Dverify.grid.lifecycle=true" "-Dexecution.mode=grid" "-Dbrowser=chrome" "-Dgrid.lifecycle.cycles=50"
mvn test "-Dtest=AutomationTest" "-Dcucumber.filter.tags=@visual-candidate" "-Dexecution.mode=grid" "-Dbrowser=chrome"
mvn test "-Dtest=AutomationTest" "-Dcucumber.filter.tags=@visual" "-Dexecution.mode=grid" "-Dbrowser=chrome"
mvn test "-Dtest=ExtentHtmlTest" org.owasp:dependency-check-maven:check
python .github/scripts/check_structure.py
```

A capture writes `target/visual-candidates/<browser>.png`. A failed comparison writes `target/visual-diffs/<browser>.png`. Review a new candidate before replacing any file in `visual-baselines/`. CI never updates the approved files.

## Dependency review

The Maven test runtime loads only selected Java classes from ExtentReports 5.1.2. The upstream archive contains an old Spark JavaScript bundle. Surefire omits the archive and loads the extracted classes without the Spark reporter or web assets. The framework renders the Extent model as an offline HTML document using native disclosure controls and a script-blocking content security policy.

[One scoped exception](config/dependency-check.xml) applies to CVE-2020-7746 in that excluded file only and expires on 15 March 2027. Reassess it before expiry or any reporter change. The audit still inspects the original archive. Lower-scoring findings remain visible, including other Spark assets, an unused Cucumber timeline component and an OpenTelemetry identification that [refers to the JavaScript package](https://github.com/advisories/GHSA-8988-4f7v-96qf). Review the JSON for the exact commit.

Run through Maven for the filtered test classpath. A direct IDE TestNG launcher may load the complete upstream archive. The scan covers Maven dependencies. It does not cover every runner, OS, browser or container package. The optional Sonatype analyzer needs separate credentials. Cucumber 8 marks its TestNG adapter for future removal, so review the runner before any major Cucumber upgrade.

## Security certification status

The acceptance workflow requires the protected repository Actions secret `SONATYPE_GUIDE_PAT` and fails clearly when it is absent. Dependency-Check uses the Sonatype Guide compatibility API and passes the token through its environment-variable setting; the token is never committed. See [security review and remediation status](docs/security/SECURITY-REVIEW.md) for the exact CVE inventory, applicability questions, evidence requirements and completion checklist. A successful NVD threshold check is not a clean multi-source scan. Do not suppress findings without artifact- and version-specific evidence. Security certification remains pending until both NVD and authenticated Sonatype scans complete and every finding has a documented disposition.

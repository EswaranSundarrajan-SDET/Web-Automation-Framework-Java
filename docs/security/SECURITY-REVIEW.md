# Security review and remediation status

## Scope and evidence

This review is based on the Dependency-Check JSON artifact from production-certification run 50496977975 (commit 39e494d0eae966ada379f597dc2d07a11302a96b), plus the Maven classpath configuration and the GitHub Actions workflow.

The report contains 83 dependencies and 10 vulnerability entries. The NVD feed completed. The Sonatype OSS Index analyzer was disabled because credentials were absent. This report is not a complete multi-source certification.

## Findings and disposition

| Finding | Detected component | Assessment | Required disposition |
|---|---|---|---|
| CVE-2026-17495 | `cucumber-core-8.1.0.jar`, embedded `vis-timeline-graph2d.min.js`, Moment.js 2.29.4 | The embedded Moment version is in the affected range (2.29.2 through 2.30.1). The advisory is for server-side npm use of attacker-controlled non-string locale values. This is a bundled test-dependency asset, not a separately declared npm runtime dependency. Do not dismiss solely because of the package format. | Confirm whether the Cucumber timeline asset is ever loaded or served by this test harness. Prefer removing/replacing the unused asset or updating the upstream dependency when available. Until verified, retain as an open test-dependency finding. |
| CVE-2016-10735, CVE-2018-14040, CVE-2018-14041, CVE-2018-14042, CVE-2019-11358, CVE-2019-8331, CVE-2020-11022, CVE-2020-11023 | `extentreports-5.1.2.jar`, bundled `spark-script.js` (Bootstrap, Chart.js, jQuery) | The project uses the Extent event model only. Maven excludes the upstream Extent JAR from Surefire's runtime classpath and unpacks selected Java model classes. The project does not use Spark reporter templates or browser assets. The dependency archive is still scanned, so Dependency-Check reports the bundled assets. | Keep the classpath exclusion and ExtentHtmlTest regression check. Before adding a scoped suppression, preserve evidence that Spark assets are absent from the test runtime and generated report. Reassess on any reporter/classpath change. |
| CVE-2026-54285 | `opentelemetry-api-1.68.0.jar` | The advisory identifies the npm package `@opentelemetry/core` (JavaScript), while the detected PURL is Maven `io.opentelemetry:opentelemetry-api`. This appears to be a CPE false positive, not a confirmed Java-library match. | Validate against the authoritative CVE product/package mapping and the Maven artifact metadata. If confirmed non-applicable, add a narrowly scoped suppression for this exact Maven artifact and CVE with this rationale. |

## Sonatype Guide integration

The acceptance workflow now requires the protected repository Actions secret `SONATYPE_GUIDE_PAT`. It passes the token to OWASP Dependency-Check through `ossIndexPasswordEnvironmentVariable`, sets the Sonatype Guide compatibility API URL, and explicitly enables the analyzer.

Do not put the token in source, workflow literals, command-line arguments, build logs, or artifacts. Add the secret in the repository's Actions secrets settings. The workflow intentionally fails with an actionable message if the secret is absent; a skipped analyzer must not be reported as a clean scan.

Sonatype Guide PAT migration and Dependency-Check configuration references:
- https://dependency-check.github.io/DependencyCheck/analyzers/oss-index-analyzer.html
- https://dependency-check.github.io/DependencyCheck/dependency-check-maven/configuration.html
- https://help.sonatype.com/en/using-guide-personal-access-tokens-with-oss-index-api-integrations.html

## Completion criteria

- [ ] Add `SONATYPE_GUIDE_PAT` as a repository Actions secret.
- [ ] Run the acceptance security workflow and verify the Sonatype analyzer actually executed, authenticated, and returned component results.
- [ ] Resolve any Sonatype findings; record package, fixed version, severity, reachability and disposition.
- [ ] Resolve the Cucumber embedded Moment.js finding through removal, replacement, or an evidence-backed narrowly scoped exception.
- [ ] Confirm the Extent Spark assets are not present in the Surefire runtime or generated HTML; retain the existing regression test.
- [ ] Validate the OpenTelemetry CPE match and suppress only if authoritative evidence confirms the Java Maven artifact is not affected.
- [ ] Re-run NVD and Sonatype scans; attach the JSON and HTML reports to the PR.
- [ ] Obtain an independent human review. The PR author must not approve their own PR.

## Current status

The workflow integration is implemented but has not been verified with a real Sonatype Guide token. The vulnerability dispositions above are triage, not blanket acceptance or automatic suppression. Security certification remains pending until the completion criteria are met.

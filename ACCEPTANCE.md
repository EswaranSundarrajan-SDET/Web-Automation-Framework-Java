# Release acceptance

Previous verified core regression: b32ef609945f0ca20c8be9d7daa2d14290317db5; 73 passed, 1 intentional skip, zero failures. Web run 48981901291; API run 48981900892.

| Gate | Evidence required |
|---|---|
| Extent report | Nonempty HTML, browser-rendered PNG, human review |
| Scenario retry | First failure, second success, retry log, successful isolated Maven run |
| Visual baseline | Browser-specific candidate reviewed and explicitly approved |
| Resource lifecycle | 20 cycles per browser, ThreadLocal removed, Grid slots empty |
| Dependency audit | OWASP report and no CVSS >= 7 findings; investigate feed errors |
| Documentation | Commands, tags, structure and limitations consistent with code |

New gates are pending execution. Do not mark approved until evidence exists. Lifecycle checks are bounded, not a long-duration memory profiling guarantee. Public demo endpoints are not production systems.

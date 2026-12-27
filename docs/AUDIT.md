# Audit and change log

Baseline: original `main` checked out for this work. This is a focused source and behavior review, not a penetration test or an exhaustive vulnerability assessment.

| Finding | Impact | Resolution |
| --- | --- | --- |
| No actual prediction/strategy/execution despite README claims | Misleading architecture; impossible to demonstrate described flow | README now reflects implemented behavior; structured four-stage Java workflow; no execution claims |
| LLM was sole risk decision-maker | Non-reproducible prose, no validated output or objective score | Versioned deterministic policy; optional model restricted to narration |
| Money stored as `double` | Binary floating point unsuitable for exact currency comparisons | `BigDecimal`, two-decimal request validation and explicit rounding |
| Due date was only a day of month | Month/year boundary ambiguity | ISO dates; year rollover tests; past/out-of-horizon dates rejected |
| No expected income amount/history/essential spending | Incomplete coverage and drift analysis | Explicit input contract, historical mean, drift threshold and projected funds |
| Random accounts on every request | Demonstrations could not be repeated | Named, fixed synthetic scenarios; editable custom sandbox |
| Python didn't check HTTP status or validate payload | Error responses could be treated as valid account data | HTTP errors propagate; snapshot contract checked; controlled CLI exit codes |
| Python backend/model addresses hardcoded | Difficult to configure outside one machine | Environment variables and CLI flags; bounded HTTP/model timeouts |
| Repository tracked a full `venv` and IDE configuration | Thousands of generated/platform-specific files | Removed from index; ignored going forward; existing local files retained |
| No tests, UI, health endpoint or CI | No verification or recruiter demo | JUnit/MockMvc, Playwright, dashboard, Actuator and Actions |
| Missing request validation and body bound | Invalid values, resource exhaustion | Jakarta Bean Validation, custom date bounds, Problem Details and a 32 KiB streaming body bound |
| Old Boot dependency stack and Faker workaround | Unnecessary transitive dependencies and aging runtime stack | Spring Boot 3.5.16; remove Faker and manual SnakeYAML override |
| No deployment artifact | Environment setup was manual | Runnable jar, non-root multi-stage Dockerfile, manual Pages workflow |

The unused original account model and generator are removed. The `contoller` typo disappears with the new `controller` package. `/risk-snapshot` retains its path but deliberately changes its payload; external consumers would need migration.

The static UI never interprets account/model text as HTML: dynamic content uses `textContent`/DOM APIs. Assets are local; the backend sends CSP, frame denial and nosniff headers. No permissive cross-origin API policy is introduced.

Remaining scope: no database, bank data, automatic actions, authenticated workflow, historical audit ledger, statistical concept-drift algorithm, learned predictor, probability calibration, production load test, independent security review or CI supply-chain pinning to immutable action/image digests. Version changes alone do not establish a clean CVE audit. Optional Python model dependencies are bounded ranges, not a fully audited lock.

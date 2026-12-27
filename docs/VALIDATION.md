# Validation record

Local implementation checks, December 27, 2026. See the test source and rerun commands in README for the precise assertions.

| Check | Result |
| --- | --- |
| Java 21 / Gradle 8.5, Spring Boot 3.5.16 compilation | Passed |
| JUnit policy and MockMvc API suite | 14 tests passed |
| Runnable Boot jar | Built and started; health UP |
| Python standard-library client tests | 4 passed |
| Python CLI against running Java API | Passed; HIGH, score 100, shortfall 350, suggested delay 2 |
| Playwright Chromium suite | 5 passed, including a real static server under a subdirectory |
| npm install dependency audit | 0 reported vulnerabilities in the small browser-test dependency tree at installation time |
| Desktop/mobile screenshots | Captured and visually reviewed |
| Docker image build/runtime | Passed in hosted CI: non-root, 512 MiB, custom port, real API smoke checks |
| Optional LangGraph/Ollama narration | Not run: no model/runtime provisioned |
| Hosted CI / public deployment | Passed; Java API and dashboard verified at https://risk-sentinel-iv6r.onrender.com/ |

Browser coverage includes live API custom assessment, reset, search/filter, static mode, export, failed custom-assessment recovery, mobile overflow, and an actual static server under a Pages-like subdirectory.

Screenshots: [desktop](screenshots/dashboard-desktop.png), [mobile](screenshots/dashboard-mobile.png).

Limitations: no production traffic/load test, no live bank connection, no real financial outcome evaluation, no independent security/accessibility audit, no Firefox/Safari run. Java/Python transitive dependencies and container images have not received a complete CVE scan. A passing npm audit does not establish whole-system security. CI is configured, but its hosted outcome must be checked independently.

Hosted CI initially failed during browser dependency installation because `ubuntu-latest` resolved to Ubuntu 26.04, unsupported by Playwright 1.58.2. The workflow now pins Ubuntu 24.04. Final hosted results must be checked on the updated head.

Public deployment verification: the smoke script passed health, dashboard, security headers, six scenarios, custom assessments, invalid money and oversized requests. In a browser, changing Alex Morgan’s balance from 420 to 2000 changed HIGH / 100 / $350 shortfall to WATCH / 20 / $0 shortfall. Reset and a fresh page load restored the baseline. See [release evidence](RELEASE.md).

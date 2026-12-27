# Risk Sentinel: interview walkthrough

Use this guide to understand and demonstrate the work. Make claims you can support by opening code or running the demo. Review every change before describing it as your own implementation work.

## 1. Start with the problem

“An account can appear healthy while its income is quietly decreasing or its payday shifts beyond an autopay date. I built a synthetic decision-support sandbox that checks these conditions before payment and explains what needs review.”

Scope the claim: this is a reproducible portfolio prototype, not a bank integration or a deployed credit model.

## 2. Explain the original gaps

The original Java endpoint returned random records. Python fetched one and asked a local model for prose. There was no structured risk contract, historical baseline, robust payment date, test suite, or UI. The README described more autonomy than the code implemented.

Open `docs/AUDIT.md`. Pick three concrete fixes: `double` to `BigDecimal`, day-of-month to full dates, and unstructured LLM decisions to deterministic assessment fields. Explain their user impact before naming classes.

## 3. Walk the request end to end

1. A user selects one of six synthetic scenarios.
2. The browser fetches `/api/v1/sentinel/scenarios` and renders the account input and assessment.
3. Changing form inputs sends JSON to `/api/v1/sentinel/assess`.
4. `RequestLimit` bounds body size before parsing. Jakarta Bean Validation checks amount precision/ranges, names and history length.
5. `RiskController` delegates to `RiskEngine`; date validation enforces the assessment horizon.
6. `RiskEngine` calculates baseline, drift, available funds, shortfall and policy score.
7. The response contains reasons, recommendation, policy version and execution trace.
8. The UI updates the selected decision brief. Portfolio cards remain the original scenario portfolio, explicitly labelled.
9. An export captures the exact assessed input with its result for review. No payment is executed.

## 4. Know the tools and why they are here

| Tool/technology | Role | Tradeoff to explain |
| --- | --- | --- |
| Java 21 records | Typed request/result objects | Concise immutable data carriers; annotations still required for validity |
| Spring Boot 3.5 | HTTP API, JSON serialization, dependency management | Familiar deployment model; heavier startup than a static site |
| BigDecimal | Exact currency and explicit rounding | More verbose; avoids binary rounding surprises |
| Jakarta Bean Validation | API input constraints | Field validation is separate from cross-field date rules |
| Spring Actuator | Health endpoint | Health is not a substitute for error-rate and latency monitoring |
| Vanilla HTML/CSS/JS | Responsive same-origin dashboard | Low build/runtime complexity; manual DOM/state management is reasonable at this size |
| JUnit + MockMvc | Policy tests and request/response contracts | MockMvc does not replace a running browser or network test |
| Playwright | Browser flows, mobile size, errors, download | Chromium coverage; Safari/Firefox and a full accessibility audit are future checks |
| Gradle wrapper | Repeatable build entrypoint | Requires the selected JDK and first-run dependency downloads |
| GitHub Actions | CI and manual static publish | Hosted CI results must actually pass before merge/deploy |
| Docker | Build once/run as non-root | Image build/runtime still need validation on the deployment platform |
| Python CLI | Separate optional explanation client | Not a hosted Python API; core dashboard works without Python |
| LangGraph + Ollama | Optional local narration graph/model | Single narration node; no claim of autonomous multi-agent execution |

Do not say React, Kafka, Kubernetes, Postgres, Spring AI or a trained ML predictor are implemented here. They are not.

## 5. Explain the policy with numbers

Open **Alex Morgan / Silent income drift**.

- Deposits: 2400, 2500, 2300, 2400; mean = **2400**.
- Expected deposit = **1100**; drift ≈ **−54.2%**.
- Balance = **420**, essential spending = **120**.
- Payment = **650** on Dec 30; payday = Dec 31.
- Deposit arrives too late, so projected funds = 420 − 120 = **300**.
- Shortfall = 650 − 300 = **350**.
- Score = 65 shortfall + 20 drift + 15 timing = **100/100**.
- A two-day delay puts payment on Jan 1, after payday. It is a candidate for lender/account-owner review, not an executed change.

Then open **Casey Parker / Persistent funding gap**. Even adding the next deposit leaves the account underfunded, so the engine requests manual funding review instead of suggesting an ineffective delay.

## 6. Demonstrate a fix live

1. Select **Sam Rivera / Healthy account**: covered payment, LOW severity.
2. Set balance to 0 and expected deposit to 0; keep essential spending 400 and payment 650.
3. Click **Assess scenario**: projected funds = −400, shortfall = 1050, severity HIGH.
4. Explain negative projected funds as a budget deficit, not a persisted bank balance.
5. Reset to restore the original scenario.
6. Search for Jordan, filter HIGH risk, export an assessment, then show the decision trace.
7. Open `/?mode=demo` to demonstrate the static fallback. Explain why input editing is disabled there.

## 7. Answer the hard questions

**Is this really AI?**
The risk policy is deterministic. Optional LangGraph/Ollama narration is an AI component, but it is outside the decision path. I chose predictable, testable money decisions over asking an LLM to invent risk scores.

**Is this statistical drift detection?**
It is an illustrative relative-income change rule against a small historical mean. It is not PSI, KS, ADWIN, a distribution test, or a statistically significant concept-drift detector. For real monitoring I would first define the observed population, seasonality, labels, sample requirements, false-alert budget and evaluation protocol.

**Why not use an LLM for everything?**
Dates, currency and policy thresholds have objective rules. An LLM adds latency and non-determinism and can hallucinate or follow injected instructions. Here, narration failure cannot change the Java result or execute anything.

**What does 100/100 mean?**
All configured policy indicators fired. It does not mean 100% chance of default. Calibrating probabilities requires labelled outcomes, evaluation splits, leakage checks and monitoring absent from this demo.

**How do you handle payday on the same day as payment?**
Conservatively exclude the deposit because posting order is unknown. A lender/bank-specific confirmed ordering could change this assumption in a future policy version.

**Why a payment date rather than a day of month?**
Full dates avoid month/year rollover ambiguity. Recurring schedule generation and business-day adjustment are separate future concerns.

**Why no database?**
The current scope is stateless simulation. Persistence would be justified by real account history, authenticated users, review decisions or an audit requirement. Adding it prematurely would create deployment/operational work without improving the current demo.

**What happens when services fail?**
The dashboard can show labelled precomputed scenarios when the API is unavailable. A failed custom assessment preserves the previous successful result and shows an error. The Python CLI handles network errors and bounds explanation runtime. Nothing silently executes a payment.

**How would you scale it?**
The API is stateless, so replicas do not need shared session state. I would first measure latency, memory and throughput. Actual bank ingestion would need durable events, idempotent processing, retries with backoff, a dead-letter path and observability; those are proposed, not implemented.

**What would production add?**
Identity and authorization, consent, encrypted persistence, append-only audit records, policy governance, real cash-flow sources, concurrency/idempotency for action workflows, human approval, abuse controls, SLOs, alerting, recovery drills and security/model validation. The current project is production-prepared for synthetic showcasing, not ready for real financial decisions.

## 8. Explain testing as evidence

Show `RiskEngineTest`: coverage at exact money/threshold boundaries, same-day settlement, failed delay, year rollover and invalid dates. Show `RiskApiTest`: HTTP validation, malformed input, request limit, health and static fixture parity. Show browser tests: real requests, custom inputs, filtering, download, service failures and mobile overflow.

Hosted CI exposed a platform dependency: `ubuntu-latest` had moved to Ubuntu 26.04, unsupported by the pinned Playwright release. The workflow pins Ubuntu 24.04 to keep the browser environment compatible. Explain why a package lock alone does not pin an operating system.

Avoid saying “fully tested.” State which cases passed and the limits: no live Ollama, container runtime, cloud deployment, sustained load, real bank integration, Firefox/Safari or independent accessibility/security audit unless separately verified.

## 9. Explain deployment

The full Java API and dashboard are deployed together as a Docker service on Render at https://risk-sentinel-iv6r.onrender.com/. The root `render.yaml` records the free plan, health path, port and bounded JVM/Tomcat settings. Hosted CI builds and starts the image as a non-root user under a 512 MiB limit; the public smoke script and browser checks verify custom assessments after publication. Keeping UI and API together avoids separate browser cross-origin configuration. The free service sleeps when idle and can take about a minute to wake. GitHub Pages remains an optional static showcase; Cloud Run is an alternative deployment runbook, not the current host.

## 10. A concise closing statement

“The strongest part of this project is the boundary between objective decisions and optional AI explanation. Every recommendation has inputs, a policy version, reasons and tests. I can demonstrate a failure case, change an input, and explain the resulting decision without relying on opaque model prose.”

Practice: open the source for every noun in that statement. Be ready to change one threshold, regenerate fixtures, and run the regression suite. Attribute AI assistance honestly and focus on the decisions you understand and can defend.

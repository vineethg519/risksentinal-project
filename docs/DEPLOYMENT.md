# Deployment runbook

PR #1 is merged. The full Java API and dashboard are deployed at **https://risk-sentinel-iv6r.onrender.com/** using the root `render.yaml`. The public smoke checks and a browser custom-assessment flow passed. See [release evidence](RELEASE.md) for the deployed commit and service identifiers.

## Full interactive deployment on Render

The repository includes a [Render Blueprint](https://render.com/docs/blueprint-spec) for the existing Docker image, Java API, and dashboard on one origin. The selected plan is `free` (512 MB); no paid instance or database is requested. Free services sleep after 15 idle minutes and can take about a minute to wake. See [free-instance limits](https://render.com/docs/free); usage limits still apply.

1. Connect Render and select the destination workspace. Reuse an existing Risk Sentinel service if present.
2. Create a Blueprint from this repository's `main` branch and root `render.yaml`. Alternatively, use [Deploy to Render](https://render.com/deploy?repo=https://github.com/vineethg519/risksentinal-project).
3. Use the GitHub integration for automatic deployments after CI passes. A service connected only by a public repository URL may require manual deployments, as documented in [Render deploys](https://render.com/docs/deploys).
4. Keep `plan: free`, the configured container runtime, environment variables, and health path. Service names/subdomains may need a unique suffix.
5. Wait for the Docker build, Java tests, health check and service publication. Record the actual service ID, deployment ID, deployed commit and returned URL.
6. Verify the URL with `python3 scripts/smoke_deployment.py --base-url https://ACTUAL-HOSTNAME`.
7. In the public browser UI, confirm **Java API connected**, modify a scenario, assess, reset and export. Only share the URL after these checks pass.

The runtime permits hosting-specific `JAVA_TOOL_OPTIONS` instead of a hardcoded heap flag. The Render configuration caps heap/metaspace/code-cache, uses a smaller stack, and bounds Tomcat threads/connections for the small instance. GitHub CI builds and boots this production container under a 512 MiB memory limit, checks non-root execution and `$PORT`, then exercises real custom assessments and validation. This smoke check does not establish sustained-load capacity.

For rollback, deploy the previous known-good commit/image through Render and rerun the smoke check. Preserve the actual service URL. Optional Python/Ollama narration remains local and is outside the dashboard request path.

## 1. Review and verify locally

1. Review the implementation branch/PR and `docs/AUDIT.md`.
2. Install/select Java 21. On macOS: `export JAVA_HOME=$(/usr/libexec/java_home -v 21)`.
3. Run `./gradlew test bootJar` and `python3 -m unittest discover -s ai_brain -v`.
4. Run `npm ci`, `npx playwright install chromium`, and `npm test`. Playwright starts both the jar and a static test server.
5. Run `java -jar build/libs/risksentinal-project-1.0.0.jar`, then inspect http://localhost:8080 and `/actuator/health`.
6. Verify custom edits, reset, search, filters, mobile layout, exported JSON and failure behavior.
7. Check GitHub Actions after pushing. Local passing checks are not proof hosted CI passed.

## 2. First public showcase: GitHub Pages

This is the simplest durable recruiter link. [GitHub Pages hosts static HTML/CSS/JS](https://docs.github.com/en/pages/getting-started-with-github-pages/what-is-github-pages), so the Java API and optional Ollama model do not run there.

1. Merge the reviewed changes once CI passes.
2. Repository **Settings → Pages → Build and deployment → Source: GitHub Actions**.
3. Open **Actions → Publish static showcase → Run workflow** on the reviewed branch.
4. The workflow runs Java tests (including fixture parity), uploads `src/main/resources/static`, and publishes it.
5. Confirm the resulting URL in the deployment environment. For this repository, the expected project URL is `https://vineethg519.github.io/risksentinal-project/`; it is not live merely because this file names it.
6. Verify the **Static showcase** badge, six scenarios, filtering, mobile account selection and export. Custom fields must be disabled.
7. Add the verified URL to the repository's About/Website field and your resume.

All asset/fetch paths are relative so a repository subdirectory works. No SPA route rewrite is needed. Deploys are manual, serialized, and use the GitHub Pages environment. To roll back, rerun the workflow from a reviewed branch containing the prior good commit. The Java CSP filter only applies to the Java deployment; Pages controls its own response headers.

Regenerate fixture results when changing policy/scenarios:

```sh
./gradlew exportDemo
./gradlew test
```

Review and commit the JSON with the policy change. The published data contains synthetic identities and fixed dates only.

## 3. Full interactive cloud demo: one container

A proposed next target is [Google Cloud Run](https://docs.cloud.google.com/run/docs/quickstarts/deploy-container). The jar serves UI and API on one origin, avoiding cross-origin configuration. [Cloud Run can scale to zero](https://docs.cloud.google.com/run/docs/overview/what-is-cloud-run); the tradeoff is startup latency. Costs depend on traffic, build/storage and configuration; check current pricing and set budget alerts before deploying.

First validate Docker locally (daemon required):

```sh
docker build -t risk-sentinel:demo .
docker run --rm -p 8080:8080 --memory=768m risk-sentinel:demo
curl --fail http://localhost:8080/actuator/health
```

Stop any existing local jar on port 8080 first. The Docker build runs Java tests. Runtime is a non-root Java 21 process with graceful shutdown and `$PORT` support. Image tags are mutable; resolve and pin approved digests before a controlled production release.

For Cloud Run, choose an account/project/region with billing and suitable IAM permissions. The following is a proposed command template, not something already executed:

```sh
# Replace PROJECT_ID and REGION with your chosen values.
gcloud builds submit --project PROJECT_ID \
  --tag REGION-docker.pkg.dev/PROJECT_ID/portfolio/risk-sentinel:REVIEWED_COMMIT

gcloud run deploy risk-sentinel --project PROJECT_ID --region REGION \
  --image REGION-docker.pkg.dev/PROJECT_ID/portfolio/risk-sentinel:REVIEWED_COMMIT \
  --allow-unauthenticated --port 8080 --memory 768Mi \
  --min-instances 0 --max-instances 2 --concurrency 20 --timeout 30
```

The `portfolio` Artifact Registry repository and Cloud Build/Run/Artifact Registry APIs must exist/be enabled first. Review permissions, region support, current CLI flags and costs at deployment time. `--allow-unauthenticated` deliberately makes the synthetic sandbox public. Follow [Cloud Run deployment guidance](https://docs.cloud.google.com/run/docs/deploying) for the selected project.

After deploy: verify HTTPS, health, custom assessment and error handling from the public URL; record the image digest/revision; inspect logs; exercise a rollback to the prior revision. Set budgets, edge abuse controls and uptime/error/latency alerts. Maximum instances is a scaling guard, not a hard spending cap or a rate limiter. The proposed limits have not been load-tested.

Keep Ollama off the public critical path. If narration is later hosted, lock/audit its Python dependencies, validate a chosen model/runtime, add its own authentication and resource/time limits, and test model outage behavior separately.

## 4. Boundary before real financial production

This application is suitable for showcasing synthetic simulations once the deployment above is verified. Real financial use requires a separate design and review:

- Authentication/authorization, consent and data-retention rules.
- Verified bank/loan sources; recurring and business-day scheduling; richer cash-flow forecasts.
- Persistent review/audit records, policy governance and idempotent action workflows.
- Security/privacy review, dependency/image scanning, immutable supply-chain pins and secret management.
- Rate limiting/abuse controls, measured capacity, error/latency SLOs, alerting and recovery plans.
- Calibrated outcomes if a predictive model is introduced; fairness and model-risk assessment.

Do not describe this checklist as completed. There is intentionally no payment-execution endpoint.

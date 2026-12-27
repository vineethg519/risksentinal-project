# Public recruiter demo

**Live app:** https://risk-sentinel-iv6r.onrender.com/

The public service serves the existing Java API and dashboard, including editable custom assessments. It is not the precomputed static showcase. Data remains synthetic; no banking connection or payment execution exists.

## Deployment record

- Published December 27, 2026.
- PR #1 merged to `main`: `323754277fb042442ec3cd2b6c340d65d55c3f0c`.
- Deployed application/configuration commit: `8a0cc13307796172c514c2eea24f320c40f3e21a`.
- Render workspace: My Workspace.
- Blueprint: `risk-sentinel-portfolio`, ID `exs-dcokfcnlk1mc73f73m60`.
- Service: `risk-sentinel`, ID `srv-dcokfgcipgvc73fq8tlg`.
- Deployment: `dep-dcokfgkipgvc73fq8ugg`.
- Runtime: Docker / Java 21, non-root `sentinel` user; free instance in Oregon.
- Health path: `/actuator/health`; hosting port: `10000`.
- Source configuration: root `render.yaml`; source branch: `main`.
- [Passing hosted verification](https://github.com/vineethg519/risksentinal-project/actions/runs/52142997163): backend, browser and container jobs.

Release documentation can be newer than the deployed application commit. Use the commit above when reproducing this release.

## Verification performed

1. 14 Java policy/API tests, 4 Python client tests, and 5 browser tests passed.
2. Hosted CI built the Docker image and started it under a 512 MiB limit with port 10000, then verified non-root execution and the real API.
3. Render's Docker build ran the Java tests successfully.
4. The anonymous public smoke check passed: health UP, dashboard HTML/security headers, six scenarios, custom assessment, invalid-money rejection and the 32 KiB request limit.
5. The public browser showed **Java API connected**. Changing Alex Morgan's balance from 420 to 2000 changed the result from HIGH / 100 / $350 shortfall to WATCH / 20 / $0 shortfall. The form was reset and the page refreshed for handoff.

To rerun the public API checks:

```sh
python3 scripts/smoke_deployment.py --base-url https://risk-sentinel-iv6r.onrender.com/
```

## Share and demonstrate

Share the live app URL with recruiters. In a live walkthrough, select an account, explain its deposit baseline and payment timing, change an input, assess, reset, then show the execution trace and export.

The free service sleeps after inactivity; allow about a minute for a cold start before an interview. Usage limits apply. See [Render's free-plan documentation](https://render.com/docs/free). No paid instance or database was requested.

The service was connected using the public repository URL. Future deploys may require a manual deploy/sync unless the repository is connected through Render's GitHub integration. Use the [service dashboard](https://dashboard.render.com/web/srv-dcokfgcipgvc73fq8tlg) to inspect status, logs and deployment history. Keep the same service when updating so the recruiter URL stays stable.

const { test, expect } = require("@playwright/test");
test("live portfolio, search, filters, scenario and custom assessment", async ({
  page,
}) => {
  const errors = [];
  page.on("pageerror", (e) => errors.push(e.message));
  await page.goto("/");
  await expect(page.locator("#mode")).toHaveText("Java API connected");
  await expect(page.locator("#total")).toHaveText("6");
  await expect(page.locator("#high")).toHaveText("4");
  await expect(page.locator("#score")).toContainText("100");
  await page.getByRole("searchbox").fill("Jordan");
  await expect(page.locator("#rows tr")).toHaveCount(1);
  await page.getByRole("button", { name: "Inspect Jordan Lee" }).click();
  await expect(page.locator("#selected-description")).toContainText(
    "Jordan Lee",
  );
  await page.getByRole("searchbox").fill("");
  await page.getByLabel("Filter by risk").selectOption("LOW");
  await expect(page.locator("#rows tr")).toHaveCount(1);
  await page.getByRole("button", { name: "Inspect Sam Rivera" }).click();
  await expect(page.locator("#decision-severity")).toHaveText("Low risk");
  await page.getByLabel("Account balance ($)").fill("0");
  await page.getByLabel("Expected deposit ($)").fill("0");
  await page.getByRole("button", { name: "Assess scenario" }).click();
  await expect(page.locator("#decision-severity")).toHaveText("High risk");
  await expect(page.locator("#shortfall")).toHaveText("$1,050.00");
  await page.getByRole("button", { name: "Reset", exact: true }).click();
  await expect(page.locator("#decision-severity")).toHaveText("Low risk");
  expect(errors).toEqual([]);
});
test("static showcase stays usable without an API and exports the selected result", async ({
  page,
}) => {
  await page.goto("/?mode=demo");
  await expect(page.locator("#mode")).toHaveText("Static showcase");
  await expect(page.getByLabel("Account balance ($)")).toBeDisabled();
  await expect(
    page.getByRole("button", { name: "Assess scenario" }),
  ).toBeDisabled();
  await page.getByRole("button", { name: "Inspect Taylor Chen" }).click();
  await expect(page.locator("#decision-severity")).toHaveText("Watch");
  const download = page.waitForEvent("download");
  await page.getByRole("button", { name: "Export assessment JSON" }).click();
  expect((await download).suggestedFilename()).toBe("risk-sentinel-watch.json");
  await page.getByRole("searchbox").fill("no such account");
  await expect(page.locator("#rows")).toContainText("No accounts match");
});
test("API failure preserves previous decision and surfaces an error", async ({
  page,
}) => {
  await page.goto("/");
  await expect(page.locator("#mode")).toHaveText("Java API connected");
  await page.route("**/api/v1/sentinel/assess", (route) =>
    route.fulfill({
      status: 503,
      contentType: "application/problem+json",
      body: JSON.stringify({ detail: "Service temporarily unavailable" }),
    }),
  );
  await page.getByRole("button", { name: "Assess scenario" }).click();
  await expect(page.locator("#form-error")).toHaveText(
    "Service temporarily unavailable",
  );
  await expect(page.locator("#score")).toContainText("100");
  await expect(
    page.getByRole("button", { name: "Assess scenario" }),
  ).toBeEnabled();
});
test("automatic static fallback and mobile layout", async ({ page }) => {
  await page.setViewportSize({ width: 390, height: 844 });
  await page.route("**/api/v1/sentinel/scenarios", (route) => route.abort());
  await page.goto("/");
  await expect(page.locator("#mode")).toHaveText("Static showcase");
  await expect(page.locator("h1")).toBeVisible();
  expect(
    await page.evaluate(
      () => document.documentElement.scrollWidth <= window.innerWidth,
    ),
  ).toBe(true);
  await expect(page.locator("#trace .trace-item")).toHaveCount(4);
});

test("real static server supports a Pages-style subdirectory without Java API", async ({
  page,
}) => {
  await page.goto("http://127.0.0.1:8090/static/");
  await expect(page.locator("#mode")).toHaveText("Static showcase");
  await expect(page.locator("#total")).toHaveText("6");
  await page.setViewportSize({ width: 390, height: 844 });
  await page.getByRole("button", { name: "Inspect Jordan Lee" }).click();
  await expect(page.locator("#selected-description")).toContainText(
    "Jordan Lee",
  );
  expect(
    await page.evaluate(
      () => document.documentElement.scrollWidth <= window.innerWidth,
    ),
  ).toBe(true);
});

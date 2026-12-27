const { defineConfig } = require("@playwright/test");
module.exports = defineConfig({
  testDir: "./tests",
  fullyParallel: true,
  retries: process.env.CI ? 1 : 0,
  use: {
    baseURL: "http://127.0.0.1:8080",
    browserName: "chromium",
    trace: "retain-on-failure",
  },
  webServer: [
    {
      command: "java -jar build/libs/risksentinal-project-1.0.0.jar",
      url: "http://127.0.0.1:8080/actuator/health",
      reuseExistingServer: !process.env.CI,
      timeout: 60000,
    },
    {
      command:
        "python3 -m http.server 8090 --bind 127.0.0.1 --directory src/main/resources",
      url: "http://127.0.0.1:8090/static/",
      reuseExistingServer: !process.env.CI,
      timeout: 15000,
    },
  ],
});

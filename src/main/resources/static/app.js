const $ = (id) => document.getElementById(id);
const money = (value) =>
  new Intl.NumberFormat("en-US", {
    style: "currency",
    currency: "USD",
    maximumFractionDigits: 2,
  }).format(value);
const driftLabel = (value) =>
  `${value > 0 ? "+" : ""}${Number(value).toFixed(1)}%`;
const form = $("assessment-form");
let scenarios = [],
  selected,
  assessment,
  live = false,
  busy = false;
let currentInput;
const mode = new URLSearchParams(location.search).get("mode");
async function request(path, options = {}) {
  const response = await fetch(path, {
    ...options,
    signal: AbortSignal.timeout(12000),
  });
  const body = await response.json();
  if (!response.ok)
    throw new Error(
      body.errors?.join(" · ") ||
        body.detail ||
        `Request failed (${response.status}).`,
    );
  return body;
}
function element(tag, text, className) {
  const el = document.createElement(tag);
  if (text !== undefined) el.textContent = text;
  if (className) el.className = className;
  return el;
}
function badge(level) {
  return element(
    "span",
    { HIGH: "High risk", WATCH: "Watch", LOW: "Low risk" }[level],
    `badge ${level}`,
  );
}
function renderRows() {
  const query = $("search").value.toLowerCase(),
    filter = $("filter").value;
  const visible = scenarios.filter(
    (s) =>
      `${s.input.ownerName} ${s.title}`.toLowerCase().includes(query) &&
      (filter === "ALL" || s.assessment.severity === filter),
  );
  $("rows").replaceChildren();
  for (const s of visible) {
    const row = element("tr");
    if (s.id === selected?.id) row.className = "selected";
    const person = element("div", undefined, "person");
    person.append(
      element(
        "span",
        s.input.ownerName
          .split(" ")
          .map((n) => n[0])
          .join(""),
        "avatar",
      ),
    );
    const identity = element("div");
    identity.append(
      element("strong", s.input.ownerName),
      element("small", `SYNTHETIC · ${s.id.toUpperCase()}`),
    );
    person.append(identity);
    const personCell = element("td");
    personCell.append(person);
    row.append(
      personCell,
      element("td", s.title),
      element(
        "td",
        driftLabel(s.assessment.incomeDriftPercent),
        s.assessment.incomeDriftPercent <= -20 ? "drift-negative" : "",
      ),
      element("td", money(s.assessment.shortfall)),
    );
    const riskCell = element("td");
    riskCell.append(badge(s.assessment.severity));
    const action = element("td");
    const btn = element(
      "button",
      s.id === selected?.id ? "Selected ↗" : "Inspect ↗",
      "view-button",
    );
    btn.type = "button";
    btn.setAttribute("aria-label", `Inspect ${s.input.ownerName}`);
    btn.setAttribute("aria-pressed", String(s.id === selected?.id));
    btn.addEventListener("click", () => selectScenario(s));
    action.append(btn);
    row.append(riskCell, action);
    $("rows").append(row);
  }
  if (!visible.length) {
    const row = element("tr"),
      cell = element("td", "No accounts match your search.", "empty");
    cell.colSpan = 6;
    row.append(cell);
    $("rows").append(row);
  }
  $("results-count").textContent =
    `Showing ${visible.length} of ${scenarios.length} accounts`;
}
function renderMetrics() {
  $("total").textContent = scenarios.length;
  $("account-count").textContent = scenarios.length;
  $("high").textContent = scenarios.filter(
    (s) => s.assessment.severity === "HIGH",
  ).length;
  $("drift").textContent = scenarios.filter(
    (s) => s.assessment.incomeDriftPercent <= -20,
  ).length;
  $("gap").textContent = money(
    scenarios.reduce((sum, s) => sum + Number(s.assessment.shortfall), 0),
  );
}
function renderChart(input, result) {
  const values = [...input.depositHistory, input.expectedDeposit],
    max = Math.max(...values, Number(result.baselineDeposit), 1) * 1.25;
  const ns = "http://www.w3.org/2000/svg";
  const svg = document.createElementNS(ns, "svg");
  svg.setAttribute("viewBox", "0 0 570 168");
  svg.setAttribute("aria-hidden", "true");
  function add(tag, attrs, text) {
    const el = document.createElementNS(ns, tag);
    Object.entries(attrs).forEach(([k, v]) => el.setAttribute(k, v));
    if (text) el.textContent = text;
    svg.append(el);
    return el;
  }
  const y = (v) => 135 - (v / max) * 108;
  for (let j = 0; j < 3; j++) {
    const value = (max * j) / 2;
    add("line", { x1: 48, x2: 552, y1: y(value), y2: y(value), class: "grid" });
    add(
      "text",
      { x: 2, y: y(value) + 3 },
      `$${Math.round(value).toLocaleString("en-US")}`,
    );
  }
  add("line", {
    x1: 48,
    x2: 552,
    y1: y(result.baselineDeposit),
    y2: y(result.baselineDeposit),
    class: "baseline",
  });
  values.forEach((v, i) => {
    const width = 504 / values.length,
      x = 48 + i * width + width * 0.25;
    add("rect", {
      x,
      y: y(v),
      width: width * 0.5,
      height: Math.max(1, 135 - y(v)),
      rx: 3,
      class: `bar${i === values.length - 1 ? " last" : ""}`,
    });
    add(
      "text",
      { x: x + width * 0.25, y: 155, "text-anchor": "middle" },
      i === values.length - 1 ? "Expected" : `Deposit ${i + 1}`,
    );
  });
  $("chart").replaceChildren(svg);
  $("chart").setAttribute(
    "aria-label",
    `Historical deposits ${input.depositHistory.map(money).join(", ")}. Expected deposit ${money(input.expectedDeposit)}. Baseline ${money(result.baselineDeposit)}.`,
  );
  $("signal-text").textContent =
    `${driftLabel(result.incomeDriftPercent)} from the historical baseline`;
}
function renderDecision(result, input) {
  assessment = result;
  currentInput = structuredClone(input);
  $("decision-severity").replaceWith(
    Object.assign(badge(result.severity), { id: "decision-severity" }),
  );
  $("score").replaceChildren(
    document.createTextNode(result.riskScore),
    element("small", "/100"),
  );
  $("projected").textContent = money(result.projectedBalance);
  $("shortfall").textContent = money(result.shortfall);
  $("policy").textContent = result.policyVersion;
  $("reasons").replaceChildren(...result.reasons.map((r) => element("li", r)));
  $("recommendation").textContent = result.recommendation;
  $("trace").replaceChildren(
    ...result.trace.map((step, i) => {
      const block = element("div", undefined, "trace-item");
      block.append(
        element("span", `0${i + 1}`, "step-number"),
        element("strong", step.name),
        element("p", step.detail),
      );
      return block;
    }),
  );
  $("insight-title").textContent =
    result.severity === "HIGH"
      ? "A payment gap is forming."
      : result.severity === "WATCH"
        ? "A quiet shift worth watching."
        : "The payment buffer is healthy.";
  $("insight-body").textContent = result.reasons.join(" ");
  renderChart(input, result);
  $("download").disabled = false;
}
function selectScenario(s) {
  if (busy) return;
  selected = s;
  $("form-error").textContent = "";
  for (const name of [
    "currentBalance",
    "paymentAmount",
    "expectedDeposit",
    "essentialSpend",
    "paymentDate",
    "nextPayday",
  ])
    form.elements[name].value = s.input[name];
  for (const name of ["paymentDate", "nextPayday"]) {
    form.elements[name].min = s.input.asOfDate;
    const max = new Date(`${s.input.asOfDate}T00:00:00Z`);
    max.setUTCDate(max.getUTCDate() + 365);
    form.elements[name].max = max.toISOString().slice(0, 10);
  }
  $("selected-description").textContent =
    `${s.input.ownerName} · ${s.description}`;
  renderRows();
  renderDecision(s.assessment, s.input);
}
function setBusy(value) {
  busy = value;
  $("refresh").disabled = value;
  $("reset").disabled = value;
  $("assess").disabled = value || !live;
  form
    .querySelectorAll("input")
    .forEach((input) => (input.disabled = value || !live));
  document
    .querySelectorAll(".view-button")
    .forEach((b) => (b.disabled = value));
  $("download").disabled = value || !assessment;
}
async function load() {
  setBusy(true);
  $("notice").textContent = "Loading the synthetic portfolio…";
  try {
    if (mode === "demo") throw new Error("Static demo selected");
    scenarios = await request("./api/v1/sentinel/scenarios");
    live = true;
  } catch (error) {
    try {
      scenarios = await request("./demo-scenarios.json");
      live = false;
    } catch {
      setBusy(false);
      $("mode").textContent = "Unavailable";
      $("notice").textContent =
        "Unable to load the portfolio. Check the server and try Run assessment again.";
      return;
    }
  }
  $("mode").textContent = live ? "Java API connected" : "Static showcase";
  $("notice").textContent = live
    ? "SANDBOX · Java-backed assessments using synthetic data. Recommendations are never executed."
    : "STATIC SHOWCASE · Curated results generated by the Java engine. Start the backend to assess custom inputs.";
  $("lab-mode").textContent = live
    ? "Connected to the Java policy engine"
    : "Static mode · Start Java to edit inputs";
  setBusy(false);
  renderMetrics();
  selectScenario(scenarios.find((s) => s.id === selected?.id) || scenarios[0]);
}
form.addEventListener("submit", async (event) => {
  event.preventDefault();
  if (!live || busy || !selected) return;
  const input = { ...selected.input };
  for (const name of [
    "currentBalance",
    "paymentAmount",
    "expectedDeposit",
    "essentialSpend",
  ])
    input[name] = Number(form.elements[name].value);
  for (const name of ["paymentDate", "nextPayday"])
    input[name] = form.elements[name].value;
  $("form-error").textContent = "";
  setBusy(true);
  try {
    const result = await request("./api/v1/sentinel/assess", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(input),
    });
    renderDecision(result, input);
    $("notice").textContent =
      `Custom assessment completed for ${input.ownerName}. Portfolio summary remains the original six scenarios.`;
  } catch (error) {
    $("form-error").textContent = error.message;
    $("notice").textContent =
      "Assessment failed. The decision brief still shows the last successful result.";
  } finally {
    setBusy(false);
  }
});
$("refresh").addEventListener("click", () => {
  if (!busy) load();
});
$("reset").addEventListener("click", () => {
  if (selected) selectScenario(selected);
});
$("search").addEventListener("input", renderRows);
$("filter").addEventListener("change", renderRows);
$("download").addEventListener("click", () => {
  if (!assessment) return;
  const blob = new Blob(
    [
      JSON.stringify(
        {
          synthetic: true,
          mode: live ? "java-api" : "static-fixture",
          input: currentInput,
          assessment,
        },
        null,
        2,
      ),
    ],
    { type: "application/json" },
  );
  const url = URL.createObjectURL(blob);
  const a = element("a");
  a.href = url;
  a.download = `risk-sentinel-${selected.id}.json`;
  a.click();
  setTimeout(() => URL.revokeObjectURL(url), 1000);
});
document.querySelectorAll("nav a").forEach((a) =>
  a.addEventListener("click", () => {
    document.querySelector("nav .active")?.classList.remove("active");
    a.classList.add("active");
  }),
);
load();

package org.example.controller;

import jakarta.validation.Valid;
import org.example.model.Risk.*;
import org.example.service.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/sentinel")
public class RiskController {
    private final RiskEngine engine;
    private final ScenarioService scenarios;
    public RiskController(RiskEngine engine, ScenarioService scenarios) { this.engine = engine; this.scenarios = scenarios; }
    @GetMapping("/scenarios") public List<Scenario> scenarios() { return scenarios.scenarios(); }
    @PostMapping("/assess") public Assessment assess(@Valid @RequestBody Input input) { return engine.evaluate(input); }
    @GetMapping("/risk-snapshot") public Map<String, Object> snapshot() {
        var scenario = scenarios.scenarios().getFirst();
        return Map.of("input", scenario.input(), "assessment", scenario.assessment(), "synthetic", true);
    }
}

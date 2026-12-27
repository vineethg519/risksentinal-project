package org.example.service;
import org.example.model.Risk.*;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
@Service
public class ScenarioService {
    private final RiskEngine engine;
    public ScenarioService(RiskEngine engine) { this.engine = engine; }
    public List<Scenario> scenarios() {
        return List.of(
            make("income-drift", "Silent income drift", "A smaller paycheck quietly erodes the payment buffer.", "Alex Morgan", "420", "650", "2026-12-30", "2026-12-31", "1100", "120"),
            make("payday-mismatch", "Payday mismatch", "Healthy income, but the deposit lands after autopay.", "Jordan Lee", "380", "720", "2026-12-29", "2027-01-02", "2400", "180"),
            make("stable", "Healthy account", "A funded account with a stable deposit pattern.", "Sam Rivera", "1850", "650", "2026-12-30", "2026-12-29", "2400", "400"),
            make("watch", "Early warning", "Income is falling while the payment remains covered.", "Taylor Chen", "2200", "650", "2026-12-30", "2026-12-31", "1500", "300"),
            make("funding-gap", "Persistent funding gap", "Moving the payment date will not close the gap.", "Casey Parker", "100", "1800", "2026-12-30", "2026-12-31", "900", "250"),
            make("same-day", "Same-day settlement", "Deposit and payment share a date; ordering is uncertain.", "Riley Brooks", "200", "650", "2026-12-30", "2026-12-30", "2400", "100")
        );
    }
    private Scenario make(String id, String title, String description, String name, String balance, String payment, String due, String payday, String income, String spend) {
        var in = new Input(name, new BigDecimal(balance), new BigDecimal(payment), LocalDate.parse("2026-12-27"), LocalDate.parse(due), LocalDate.parse(payday), new BigDecimal(income), new BigDecimal(spend), List.of(new BigDecimal("2400"), new BigDecimal("2500"), new BigDecimal("2300"), new BigDecimal("2400")));
        return new Scenario(id, title, description, in, engine.evaluate(in));
    }
}

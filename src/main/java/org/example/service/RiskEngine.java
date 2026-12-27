package org.example.service;
import org.example.model.Risk.*;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
@Service
public class RiskEngine {
    public static final String POLICY = "2026-12-v1";
    public Assessment evaluate(Input in) {
        if (in.paymentDate().isBefore(in.asOfDate()) || in.nextPayday().isBefore(in.asOfDate()))
            throw new IllegalArgumentException("Payment date and next payday must be on or after the assessment date.");
        if (ChronoUnit.DAYS.between(in.asOfDate(), in.paymentDate()) > 365 || ChronoUnit.DAYS.between(in.asOfDate(), in.nextPayday()) > 365)
            throw new IllegalArgumentException("Payment date and next payday must be within 365 days of the assessment date.");
        var baseline = in.depositHistory().stream().reduce(BigDecimal.ZERO, BigDecimal::add).divide(BigDecimal.valueOf(in.depositHistory().size()), 2, RoundingMode.HALF_UP);
        var drift = in.expectedDeposit().subtract(baseline).multiply(BigDecimal.valueOf(100)).divide(baseline, 1, RoundingMode.HALF_UP);
        boolean sameDay = in.nextPayday().equals(in.paymentDate());
        boolean arrivesBefore = in.nextPayday().isBefore(in.paymentDate());
        var projected = in.currentBalance().add(arrivesBefore ? in.expectedDeposit() : BigDecimal.ZERO).subtract(in.essentialSpend()).setScale(2);
        var shortfall = in.paymentAmount().subtract(projected).max(BigDecimal.ZERO).setScale(2);
        boolean shortage = shortfall.signum() > 0;
        boolean drifted = in.expectedDeposit().compareTo(baseline.multiply(new BigDecimal("0.80"))) <= 0;
        boolean timing = !arrivesBefore && in.currentBalance().subtract(in.essentialSpend()).compareTo(in.paymentAmount()) < 0;
        int score = Math.min(100, (shortage ? 65 : 0) + (drifted ? 20 : 0) + (timing ? 15 : 0));
        String severity = shortage ? "HIGH" : drifted ? "WATCH" : "LOW";
        var reasons = new ArrayList<String>();
        reasons.add(shortage ? "Projected funds do not cover the scheduled payment." : "Projected funds cover the scheduled payment after essential spending.");
        if (drifted) reasons.add("Expected income is at least 20% below the historical deposit average.");
        if (sameDay) reasons.add("Same-day income is excluded because deposit settlement order is unknown.");
        else if (timing) reasons.add("The next deposit arrives after the payment date.");
        long delay = ChronoUnit.DAYS.between(in.paymentDate(), in.nextPayday()) + 1;
        boolean canDelay = shortage && !arrivesBefore && delay > 0 && delay <= 14 && projected.add(in.expectedDeposit()).compareTo(in.paymentAmount()) >= 0;
        String recommendation = !shortage ? (drifted ? "Monitor income trend and confirm the next deposit." : "Keep the current payment schedule; continue monitoring.")
            : canDelay ? "Review a " + delay + "-day payment delay with the account owner and lender. Approval is required."
            : "Request a manual funding review; a payment delay alone does not resolve the projected shortfall.";
        return new Assessment(POLICY, severity, score, baseline, drift, projected, shortfall, canDelay ? (int)delay : 0, recommendation, List.copyOf(reasons), List.of(
            new Step("Ingest", "complete", "Validated a synthetic account snapshot and " + in.depositHistory().size() + " historical deposits."),
            new Step("Analyze", "complete", "Compared expected income with the historical mean; drift is " + drift.toPlainString() + "%."),
            new Step("Project", "complete", "Reserved essential spending and counted only deposits before the payment date."),
            new Step("Recommend", "review", recommendation)));
    }
}

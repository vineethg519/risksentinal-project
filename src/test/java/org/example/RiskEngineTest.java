package org.example;
import org.example.model.Risk.*;
import org.example.service.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class RiskEngineTest {
    private final RiskEngine engine = new RiskEngine();
    private Input input(String balance, String payment, String payday, String deposit, String spend) {
        return new Input("Test Account",new BigDecimal(balance),new BigDecimal(payment),LocalDate.parse("2026-12-27"),LocalDate.parse("2026-12-30"),LocalDate.parse(payday),new BigDecimal(deposit),new BigDecimal(spend),List.of(new BigDecimal("2400"),new BigDecimal("2500"),new BigDecimal("2300")));
    }
    @Test void catchesIncomeDriftAndTiming() {
        var out=engine.evaluate(input("420","650","2026-12-31","1100","120"));
        assertEquals("HIGH",out.severity());assertEquals(100,out.riskScore());
        assertEquals(new BigDecimal("350.00"),out.shortfall());assertEquals(new BigDecimal("-54.2"),out.incomeDriftPercent());assertEquals(2,out.suggestedDelayDays());
    }
    @Test void includesDepositOnlyBeforePayment() {
        assertEquals("LOW",engine.evaluate(input("200","650","2026-12-29","2400","100")).severity());
        var sameDay=engine.evaluate(input("200","650","2026-12-30","2400","100"));
        assertEquals("HIGH",sameDay.severity());assertEquals(new BigDecimal("550.00"),sameDay.shortfall());assertEquals(1,sameDay.suggestedDelayDays());
        assertTrue(sameDay.reasons().stream().anyMatch(r->r.contains("settlement")));
    }
    @Test void exactCoverageIsNotAShortfall() {
        var out=engine.evaluate(input("750.10","650.10","2026-12-31","2400","100.00"));
        assertEquals("LOW",out.severity());assertEquals(0,out.shortfall().signum());assertEquals(0,out.riskScore());
    }
    @Test void doesNotSuggestDelayWhenFundingStillInsufficient() {
        assertEquals(0,engine.evaluate(input("100","1800","2026-12-31","900","250")).suggestedDelayDays());
        assertEquals(0,engine.evaluate(input("100","650","2027-01-15","2400","100")).suggestedDelayDays());
    }
    @Test void flagsDriftAtThresholdWithoutInventingFailureProbability() {
        var out=engine.evaluate(input("2000","650","2026-12-31","1920","100"));
        assertEquals("WATCH",out.severity());assertEquals(20,out.riskScore());
        assertEquals("LOW",engine.evaluate(input("2000","650","2026-12-31","1920.01","100")).severity());
    }
    @Test void handlesYearRolloverAndRejectsPastDates() {
        assertEquals(5,engine.evaluate(input("200","650","2027-01-03","2400","100")).suggestedDelayDays());
        assertThrows(IllegalArgumentException.class,()->engine.evaluate(input("200","650","2026-12-26","2400","100")));
        assertThrows(IllegalArgumentException.class,()->engine.evaluate(input("200","650","2028-01-01","2400","100")));
    }
    @Test void workflowHasFourTraceableStagesAndVersion() {
        var out=engine.evaluate(input("2000","650","2026-12-31","2400","100"));
        assertEquals(4,out.trace().size());assertEquals(RiskEngine.POLICY,out.policyVersion());
    }
}

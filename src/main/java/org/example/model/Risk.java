package org.example.model;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
public final class Risk {
    private Risk() {}
    public record Input(
        @NotBlank @Size(max=80) String ownerName,
        @NotNull @DecimalMin("0.00") @DecimalMax("10000000.00") @Digits(integer=8, fraction=2) BigDecimal currentBalance,
        @NotNull @DecimalMin("0.01") @DecimalMax("10000000.00") @Digits(integer=8, fraction=2) BigDecimal paymentAmount,
        @NotNull LocalDate asOfDate, @NotNull LocalDate paymentDate, @NotNull LocalDate nextPayday,
        @NotNull @DecimalMin("0.00") @DecimalMax("10000000.00") @Digits(integer=8, fraction=2) BigDecimal expectedDeposit,
        @NotNull @DecimalMin("0.00") @DecimalMax("10000000.00") @Digits(integer=8, fraction=2) BigDecimal essentialSpend,
        @NotNull @Size(min=3, max=12) List<@NotNull @DecimalMin("0.01") @DecimalMax("10000000.00") @Digits(integer=8, fraction=2) BigDecimal> depositHistory
    ) {}
    public record Step(String name, String status, String detail) {}
    public record Assessment(String policyVersion, String severity, int riskScore, BigDecimal baselineDeposit, BigDecimal incomeDriftPercent, BigDecimal projectedBalance, BigDecimal shortfall, int suggestedDelayDays, String recommendation, List<String> reasons, List<Step> trace) {}
    public record Scenario(String id, String title, String description, Input input, Assessment assessment) {}
}

package org.example.model;

import java.time.LocalDate;
import java.util.UUID;

public class SentinelModel {
    public record Account(
            UUID accountId,
            String ownerName,
            double currentBalance,
            IncomeFrequency incomeFrequency,
            LocalDate nextPayday
    ) {}

    public record LoanAutoPay(
            UUID loanId,
            UUID accountId,
            double amount,
            int dueDayOfMonth,
            String loanType
    ) {}

    public enum IncomeFrequency {
        WEEKLY, BI_WEEKLY, MONTHLY
    }
}

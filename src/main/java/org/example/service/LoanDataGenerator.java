package org.example.service;

import com.github.javafaker.Faker;
import org.example.model.SentinelModel;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class LoanDataGenerator {
    private final Faker faker = new Faker();

    public List<SentinelModel.Account> generateAccounts(int count) {
        List<SentinelModel.Account> accounts = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            accounts.add(new SentinelModel.Account(
                    UUID.randomUUID(),
                    faker.name().fullName(),
                    faker.number().randomDouble(2, 10, 5000),
                    faker.options().option(SentinelModel.IncomeFrequency.class),
                    LocalDate.now().plusDays(faker.number().numberBetween(1, 14))
            ));
        }
        return accounts;
    }

    public SentinelModel.LoanAutoPay createAutoPayForAccount(SentinelModel.Account account) {
        return new SentinelModel.LoanAutoPay(
                UUID.randomUUID(),
                account.accountId(),
                faker.number().randomDouble(2, 200, 800),
                faker.number().numberBetween(1, 28),
                faker.options().option("Auto Loan", "Personal Loan")
        );
    }
}
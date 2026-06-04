package org.example.contoller;

import org.example.service.LoanDataGenerator;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/sentinel")
public class SentinelDataController {

    private final LoanDataGenerator generator = new LoanDataGenerator();

    @GetMapping("/risk-snapshot")
    public Map<String, Object> getRiskData() {
        var account = generator.generateAccounts(1).get(0);
        var autoPay = generator.createAutoPayForAccount(account);

        return Map.of(
                "account", account,
                "obligation", autoPay,
                "timestamp", java.time.LocalDateTime.now().toString()
        );
    }
}
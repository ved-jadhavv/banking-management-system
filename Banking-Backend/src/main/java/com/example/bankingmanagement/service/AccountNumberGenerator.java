package com.example.bankingmanagement.service;

import com.example.bankingmanagement.repository.BankAccountRepository;
import org.springframework.stereotype.Component;
import java.security.SecureRandom;

@Component
public class AccountNumberGenerator {
    private final SecureRandom random = new SecureRandom();
    private final BankAccountRepository accountRepository;

    public AccountNumberGenerator(BankAccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public String generate() {
        for (int attempt = 0; attempt < 20; attempt++) {
            StringBuilder number = new StringBuilder("10");
            for (int i = 0; i < 10; i++) number.append(random.nextInt(10));
            String candidate = number.toString();
            if (!accountRepository.existsByAccountNumber(candidate)) return candidate;
        }
        throw new IllegalStateException("Could not generate a unique account number");
    }
}

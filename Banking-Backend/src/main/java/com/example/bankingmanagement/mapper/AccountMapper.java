package com.example.bankingmanagement.mapper;

import com.example.bankingmanagement.dto.response.AccountResponse;
import com.example.bankingmanagement.entity.BankAccount;
import org.springframework.stereotype.Component;

@Component
public class AccountMapper {
    public AccountResponse toResponse(BankAccount account) {
        return new AccountResponse(account.getId(), account.getAccountNumber(),
                account.getAccountType().name(), account.getStatus().name(),
                account.getBalance(), account.getUser().getFullName(), account.getCreatedAt());
    }
}

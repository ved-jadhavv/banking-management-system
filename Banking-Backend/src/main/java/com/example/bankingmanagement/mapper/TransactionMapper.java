package com.example.bankingmanagement.mapper;

import com.example.bankingmanagement.dto.response.TransactionResponse;
import com.example.bankingmanagement.entity.BankTransaction;
import org.springframework.stereotype.Component;

@Component
public class TransactionMapper {
    public TransactionResponse toResponse(BankTransaction transaction) {
        return new TransactionResponse(
                transaction.getId(), transaction.getReferenceNumber(), transaction.getAmount(),
                transaction.getType().name(), transaction.getStatus().name(), transaction.getDescription(),
                transaction.getFromAccount() == null ? null : transaction.getFromAccount().getAccountNumber(),
                transaction.getToAccount() == null ? null : transaction.getToAccount().getAccountNumber(),
                transaction.getCreatedAt());
    }
}

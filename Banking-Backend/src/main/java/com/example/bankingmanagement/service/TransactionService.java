package com.example.bankingmanagement.service;

import com.example.bankingmanagement.dto.response.TransactionResponse;
import com.example.bankingmanagement.entity.BankTransaction;
import com.example.bankingmanagement.entity.enums.TransactionType;
import java.time.Instant;
import com.example.bankingmanagement.exception.ResourceNotFoundException;
import com.example.bankingmanagement.exception.UnauthorizedOperationException;
import com.example.bankingmanagement.mapper.TransactionMapper;
import com.example.bankingmanagement.repository.BankTransactionRepository;
import com.example.bankingmanagement.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionService {
    private final BankTransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final TransactionMapper transactionMapper;

    public TransactionService(BankTransactionRepository transactionRepository, UserRepository userRepository,
                              TransactionMapper transactionMapper) {
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
        this.transactionMapper = transactionMapper;
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> getMyTransactions(String email, TransactionType type, Instant fromDate, Instant toDate, Pageable pageable) {
        Long userId = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found")).getId();
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("fromDate must be before or equal to toDate");
        }
        return transactionRepository.findForUser(userId, type, fromDate, toDate, pageable)
                .map(transactionMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public TransactionResponse getMyTransaction(String email, String reference) {
        Long userId = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found")).getId();
        BankTransaction transaction = transactionRepository.findByReferenceNumber(reference)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));
        boolean ownsFrom = transaction.getFromAccount() != null && transaction.getFromAccount().getUser().getId().equals(userId);
        boolean ownsTo = transaction.getToAccount() != null && transaction.getToAccount().getUser().getId().equals(userId);
        if (!ownsFrom && !ownsTo) throw new UnauthorizedOperationException("You cannot view this transaction");
        return transactionMapper.toResponse(transaction);
    }
}

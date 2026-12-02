package com.example.bankingmanagement.service;

import com.example.bankingmanagement.dto.request.TransferRequest;
import com.example.bankingmanagement.dto.response.TransactionResponse;
import com.example.bankingmanagement.entity.BankAccount;
import com.example.bankingmanagement.entity.BankTransaction;
import com.example.bankingmanagement.entity.enums.TransactionStatus;
import com.example.bankingmanagement.entity.enums.TransactionType;
import com.example.bankingmanagement.exception.InsufficientBalanceException;
import com.example.bankingmanagement.exception.AccountBlockedException;
import com.example.bankingmanagement.exception.ResourceNotFoundException;
import com.example.bankingmanagement.exception.UnauthorizedOperationException;
import com.example.bankingmanagement.mapper.TransactionMapper;
import com.example.bankingmanagement.repository.BankAccountRepository;
import com.example.bankingmanagement.repository.BankTransactionRepository;
import com.example.bankingmanagement.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.UUID;

@Service
public class TransferService {
    private final BankAccountRepository accountRepository;
    private final BankTransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final TransactionMapper transactionMapper;

    public TransferService(BankAccountRepository accountRepository, BankTransactionRepository transactionRepository,
                           UserRepository userRepository, TransactionMapper transactionMapper) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
        this.transactionMapper = transactionMapper;
    }

    @Transactional
    public TransactionResponse transfer(String email, TransferRequest request) {
        BigDecimal amount = request.amount();
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transfer amount must be greater than zero");
        }
        if (request.fromAccountNumber().equals(request.receiverAccountNumber())) {
            throw new IllegalArgumentException("Sender and receiver accounts must be different");
        }

        Long customerId = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found")).getId();
        BankAccount senderReference = accountRepository.findByAccountNumber(request.fromAccountNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Sender account not found"));
        BankAccount receiverReference = accountRepository.findByAccountNumber(request.receiverAccountNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Receiver account not found"));

        if (!senderReference.getUser().getId().equals(customerId)) {
            throw new UnauthorizedOperationException("You are not the owner of the sender account");
        }

        // Always lock in ascending primary-key order to reduce deadlock risk.
        BankAccount sender;
        BankAccount receiver;
        if (senderReference.getId() < receiverReference.getId()) {
            sender = lock(senderReference.getId());
            receiver = lock(receiverReference.getId());
        } else {
            receiver = lock(receiverReference.getId());
            sender = lock(senderReference.getId());
        }

        AccountService.requireActive(sender);
        AccountService.requireActive(receiver);
        if (!receiver.getUser().isEnabled()) {
            throw new AccountBlockedException("Recipient customer is inactive");
        }
        if (sender.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Insufficient balance for this transfer");
        }

        sender.setBalance(sender.getBalance().subtract(amount));
        receiver.setBalance(receiver.getBalance().add(amount));

        BankTransaction transaction = new BankTransaction();
        transaction.setReferenceNumber("TXN-" + UUID.randomUUID().toString().replace("-", "").toUpperCase());
        transaction.setAmount(amount);
        transaction.setType(TransactionType.TRANSFER);
        transaction.setStatus(TransactionStatus.SUCCESS);
        transaction.setDescription(request.description() == null ? "Account transfer" : request.description().trim());
        transaction.setFromAccount(sender);
        transaction.setToAccount(receiver);
        BankTransaction saved = transactionRepository.save(transaction);
        return transactionMapper.toResponse(saved);
    }

    private BankAccount lock(Long id) {
        return accountRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bank account not found"));
    }
}

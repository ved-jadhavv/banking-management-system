package com.example.bankingmanagement.service;

import com.example.bankingmanagement.dto.request.AdminAmountRequest;
import com.example.bankingmanagement.dto.request.AccountStatusRequest;
import com.example.bankingmanagement.dto.request.CustomerStatusRequest;
import com.example.bankingmanagement.dto.response.AccountResponse;
import com.example.bankingmanagement.dto.response.TransactionResponse;
import com.example.bankingmanagement.dto.response.UserResponse;
import com.example.bankingmanagement.entity.BankAccount;
import com.example.bankingmanagement.entity.BankTransaction;
import com.example.bankingmanagement.entity.enums.AccountStatus;
import com.example.bankingmanagement.entity.enums.TransactionStatus;
import com.example.bankingmanagement.entity.enums.TransactionType;
import com.example.bankingmanagement.exception.InsufficientBalanceException;
import com.example.bankingmanagement.exception.ResourceNotFoundException;
import com.example.bankingmanagement.mapper.AccountMapper;
import com.example.bankingmanagement.mapper.TransactionMapper;
import com.example.bankingmanagement.mapper.UserMapper;
import com.example.bankingmanagement.repository.BankAccountRepository;
import com.example.bankingmanagement.repository.BankTransactionRepository;
import com.example.bankingmanagement.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.UUID;

@Service
public class AdminService {
    private final UserRepository userRepository;
    private final BankAccountRepository accountRepository;
    private final BankTransactionRepository transactionRepository;
    private final UserMapper userMapper;
    private final AccountMapper accountMapper;
    private final TransactionMapper transactionMapper;

    public AdminService(UserRepository userRepository, BankAccountRepository accountRepository,
                       BankTransactionRepository transactionRepository, UserMapper userMapper,
                       AccountMapper accountMapper, TransactionMapper transactionMapper) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.userMapper = userMapper;
        this.accountMapper = accountMapper;
        this.transactionMapper = transactionMapper;
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> getCustomers(String search, Pageable pageable) {
        return userRepository.searchCustomers(search == null ? "" : search.trim(), pageable)
                .map(userMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<AccountResponse> getAccounts(Pageable pageable) {
        return accountRepository.findAll(pageable).map(accountMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> getTransactions(Pageable pageable) {
        return transactionRepository.findAllByOrderByCreatedAtDesc(pageable).map(transactionMapper::toResponse);
    }


    @Transactional
    public UserResponse updateCustomerStatus(Long customerId, CustomerStatusRequest request) {
        var customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        if (customer.getRole() != com.example.bankingmanagement.entity.enums.Role.CUSTOMER) {
            throw new IllegalArgumentException("Only customer accounts can be updated here");
        }
        customer.setEnabled(request.enabled());
        return userMapper.toResponse(customer);
    }

    @Transactional
    public AccountResponse updateAccountStatus(String accountNumber, AccountStatusRequest request) {
        BankAccount account = lockAccount(accountNumber);
        account.setStatus(request.status());
        return accountMapper.toResponse(account);
    }

    @Transactional
    public TransactionResponse deposit(String accountNumber, AdminAmountRequest request) {
        BankAccount account = lockAccount(accountNumber);
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalArgumentException("Cannot deposit to a blocked account");
        }
        BigDecimal amount = request.amount();
        account.setBalance(account.getBalance().add(amount));
        BankTransaction tx = createAdminTransaction(account, null, amount, TransactionType.DEPOSIT, request.description());
        return transactionMapper.toResponse(transactionRepository.save(tx));
    }

    @Transactional
    public TransactionResponse withdraw(String accountNumber, AdminAmountRequest request) {
        BankAccount account = lockAccount(accountNumber);
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalArgumentException("Cannot withdraw from a blocked account");
        }
        BigDecimal amount = request.amount();
        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Insufficient balance for this withdrawal");
        }
        account.setBalance(account.getBalance().subtract(amount));
        BankTransaction tx = createAdminTransaction(account, null, amount, TransactionType.WITHDRAWAL, request.description());
        return transactionMapper.toResponse(transactionRepository.save(tx));
    }

    private BankAccount lockAccount(String number) {
        BankAccount reference = accountRepository.findByAccountNumber(number)
                .orElseThrow(() -> new ResourceNotFoundException("Bank account not found"));
        return accountRepository.findByIdForUpdate(reference.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Bank account not found"));
    }

    private BankTransaction createAdminTransaction(BankAccount account, BankAccount receiver,
                                                  BigDecimal amount, TransactionType type, String description) {
        BankTransaction tx = new BankTransaction();
        tx.setReferenceNumber("TXN-" + UUID.randomUUID().toString().replace("-", "").toUpperCase());
        tx.setAmount(amount);
        tx.setType(type);
        tx.setStatus(TransactionStatus.SUCCESS);
        tx.setDescription(description == null || description.isBlank() ? "Admin " + type.name().toLowerCase() : description.trim());
        if (type == TransactionType.DEPOSIT) tx.setToAccount(account);
        else tx.setFromAccount(account);
        return tx;
    }
}

package com.example.bankingmanagement.service;

import com.example.bankingmanagement.dto.response.AccountResponse;
import com.example.bankingmanagement.dto.response.DashboardResponse;
import com.example.bankingmanagement.dto.response.TransactionResponse;
import com.example.bankingmanagement.entity.User;
import com.example.bankingmanagement.exception.ResourceNotFoundException;
import com.example.bankingmanagement.mapper.AccountMapper;
import com.example.bankingmanagement.mapper.TransactionMapper;
import com.example.bankingmanagement.repository.BankAccountRepository;
import com.example.bankingmanagement.repository.BankTransactionRepository;
import com.example.bankingmanagement.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
public class CustomerService {
    private final UserRepository userRepository;
    private final BankAccountRepository accountRepository;
    private final BankTransactionRepository transactionRepository;
    private final AccountMapper accountMapper;
    private final TransactionMapper transactionMapper;

    public CustomerService(UserRepository userRepository, BankAccountRepository accountRepository,
                           BankTransactionRepository transactionRepository, AccountMapper accountMapper,
                           TransactionMapper transactionMapper) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.accountMapper = accountMapper;
        this.transactionMapper = transactionMapper;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        List<AccountResponse> accounts = accountRepository.findAllForUser(user.getId())
                .stream().map(accountMapper::toResponse).toList();
        BigDecimal total = accounts.stream()
                .filter(account -> "ACTIVE".equals(account.status()))
                .map(AccountResponse::balance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        List<TransactionResponse> recent = transactionRepository.findForUser(user.getId(), null, null, null, PageRequest.of(0, 5))
                .map(transactionMapper::toResponse).getContent();
        return new DashboardResponse(user.getFullName(), accounts.size(), total, accounts, recent);
    }
}

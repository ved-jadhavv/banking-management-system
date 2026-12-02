package com.example.bankingmanagement.service;

import com.example.bankingmanagement.dto.request.CreateAccountRequest;
import com.example.bankingmanagement.dto.response.AccountResponse;
import com.example.bankingmanagement.entity.BankAccount;
import com.example.bankingmanagement.entity.User;
import com.example.bankingmanagement.entity.enums.AccountStatus;
import com.example.bankingmanagement.exception.AccountBlockedException;
import com.example.bankingmanagement.exception.ResourceNotFoundException;
import com.example.bankingmanagement.exception.UnauthorizedOperationException;
import com.example.bankingmanagement.mapper.AccountMapper;
import com.example.bankingmanagement.repository.BankAccountRepository;
import com.example.bankingmanagement.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class AccountService {
    private final BankAccountRepository accountRepository;
    private final UserRepository userRepository;
    private final AccountNumberGenerator accountNumberGenerator;
    private final AccountMapper accountMapper;

    public AccountService(BankAccountRepository accountRepository, UserRepository userRepository,
                          AccountNumberGenerator accountNumberGenerator, AccountMapper accountMapper) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
        this.accountNumberGenerator = accountNumberGenerator;
        this.accountMapper = accountMapper;
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> getMyAccounts(String email) {
        User user = getUser(email);
        return accountRepository.findAllForUser(user.getId()).stream().map(accountMapper::toResponse).toList();
    }

    @Transactional
    public AccountResponse createAccount(String email, CreateAccountRequest request) {
        User user = getUser(email);
        BankAccount account = new BankAccount();
        account.setAccountNumber(accountNumberGenerator.generate());
        account.setAccountType(request.accountType());
        account.setStatus(AccountStatus.ACTIVE);
        account.setBalance(java.math.BigDecimal.ZERO.setScale(2));
        account.setUser(user);
        return accountMapper.toResponse(accountRepository.save(account));
    }

    @Transactional(readOnly = true)
    public AccountResponse getMyAccount(String email, String accountNumber) {
        User user = getUser(email);
        BankAccount account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Bank account not found"));
        if (!account.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedOperationException("You cannot access another customer's account");
        }
        return accountMapper.toResponse(account);
    }

    @Transactional(readOnly = true)
    public User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public static void requireActive(BankAccount account) {
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new AccountBlockedException("Account " + account.getAccountNumber() + " is not active");
        }
    }
}

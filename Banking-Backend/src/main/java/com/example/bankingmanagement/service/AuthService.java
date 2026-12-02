package com.example.bankingmanagement.service;

import com.example.bankingmanagement.dto.request.LoginRequest;
import com.example.bankingmanagement.dto.request.RegisterRequest;
import com.example.bankingmanagement.dto.response.AuthResponse;
import com.example.bankingmanagement.entity.BankAccount;
import com.example.bankingmanagement.entity.User;
import com.example.bankingmanagement.entity.enums.AccountStatus;
import com.example.bankingmanagement.entity.enums.Role;
import com.example.bankingmanagement.exception.DuplicateResourceException;
import com.example.bankingmanagement.repository.BankAccountRepository;
import com.example.bankingmanagement.repository.UserRepository;
import com.example.bankingmanagement.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final BankAccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AccountNumberGenerator accountNumberGenerator;

    public AuthService(UserRepository userRepository, BankAccountRepository accountRepository,
                       PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager,
                       JwtService jwtService, AccountNumberGenerator accountNumberGenerator) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.accountNumberGenerator = accountNumberGenerator;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("An account with this email already exists");
        }

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.CUSTOMER); // Public registration can never create an administrator.
        user.setEnabled(true);
        userRepository.save(user);

        BankAccount account = new BankAccount();
        account.setAccountNumber(accountNumberGenerator.generate());
        account.setAccountType(request.accountType());
        account.setStatus(AccountStatus.ACTIVE);
        account.setBalance(java.math.BigDecimal.ZERO.setScale(2));
        account.setUser(user);
        accountRepository.save(account);

        return toAuthResponse(user);
    }

    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.password()));
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        if (!user.isEnabled()) throw new IllegalArgumentException("This user account is disabled");
        return toAuthResponse(user);
    }

    private AuthResponse toAuthResponse(User user) {
        return new AuthResponse(jwtService.generateToken(user), "Bearer", user.getId(),
                user.getFullName(), user.getEmail(), user.getRole().name());
    }
}

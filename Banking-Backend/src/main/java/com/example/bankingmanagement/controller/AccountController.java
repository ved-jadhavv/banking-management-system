package com.example.bankingmanagement.controller;

import com.example.bankingmanagement.dto.request.CreateAccountRequest;
import com.example.bankingmanagement.dto.response.AccountResponse;
import com.example.bankingmanagement.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {
    private final AccountService accountService;
    public AccountController(AccountService accountService) { this.accountService = accountService; }

    @GetMapping("/my")
    public List<AccountResponse> myAccounts(@AuthenticationPrincipal UserDetails principal) {
        return accountService.getMyAccounts(principal.getUsername());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse createAccount(@AuthenticationPrincipal UserDetails principal,
                                         @Valid @RequestBody CreateAccountRequest request) {
        return accountService.createAccount(principal.getUsername(), request);
    }

    @GetMapping("/{accountNumber}")
    public AccountResponse getMyAccount(@AuthenticationPrincipal UserDetails principal,
                                        @PathVariable String accountNumber) {
        return accountService.getMyAccount(principal.getUsername(), accountNumber);
    }
}

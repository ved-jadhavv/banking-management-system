package com.example.bankingmanagement.controller;

import com.example.bankingmanagement.dto.request.AccountStatusRequest;
import com.example.bankingmanagement.dto.request.AdminAmountRequest;
import com.example.bankingmanagement.dto.request.CustomerStatusRequest;
import com.example.bankingmanagement.dto.response.AccountResponse;
import com.example.bankingmanagement.dto.response.TransactionResponse;
import com.example.bankingmanagement.dto.response.UserResponse;
import com.example.bankingmanagement.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final AdminService adminService;
    public AdminController(AdminService adminService) { this.adminService = adminService; }

    @GetMapping("/customers")
    public Page<UserResponse> customers(@RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return adminService.getCustomers(search, pageRequest(page, size, "createdAt"));
    }

    @GetMapping("/accounts")
    public Page<AccountResponse> accounts(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return adminService.getAccounts(pageRequest(page, size, "createdAt"));
    }

    @GetMapping("/transactions")
    public Page<TransactionResponse> transactions(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return adminService.getTransactions(pageRequest(page, size, "createdAt"));
    }

    @PatchMapping("/customers/{customerId}/status")
    public UserResponse updateCustomerStatus(@PathVariable Long customerId,
                                             @Valid @RequestBody CustomerStatusRequest request) {
        return adminService.updateCustomerStatus(customerId, request);
    }

    @PatchMapping("/accounts/{accountNumber}/status")
    public AccountResponse updateStatus(@PathVariable String accountNumber,
                                        @Valid @RequestBody AccountStatusRequest request) {
        return adminService.updateAccountStatus(accountNumber, request);
    }

    @PostMapping("/accounts/{accountNumber}/deposit")
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse deposit(@PathVariable String accountNumber,
                                       @Valid @RequestBody AdminAmountRequest request) {
        return adminService.deposit(accountNumber, request);
    }

    @PostMapping("/accounts/{accountNumber}/withdraw")
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse withdraw(@PathVariable String accountNumber,
                                        @Valid @RequestBody AdminAmountRequest request) {
        return adminService.withdraw(accountNumber, request);
    }

    private PageRequest pageRequest(int page, int size, String sort) {
        return PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Direction.DESC, sort));
    }
}

package com.example.bankingmanagement.controller;

import com.example.bankingmanagement.dto.response.TransactionResponse;
import com.example.bankingmanagement.service.TransactionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import com.example.bankingmanagement.entity.enums.TransactionType;
import java.time.Instant;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    private final TransactionService transactionService;
    public TransactionController(TransactionService transactionService) { this.transactionService = transactionService; }

    @GetMapping("/my")
    public Page<TransactionResponse> myTransactions(@AuthenticationPrincipal UserDetails principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) TransactionType type,
            @RequestParam(required = false) Instant fromDate,
            @RequestParam(required = false) Instant toDate) {
        return transactionService.getMyTransactions(principal.getUsername(), type, fromDate, toDate,
                PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), Sort.by(Sort.Direction.DESC, "createdAt")));
    }

    @GetMapping("/{referenceNumber}")
    public TransactionResponse transactionDetails(@AuthenticationPrincipal UserDetails principal,
                                                   @PathVariable String referenceNumber) {
        return transactionService.getMyTransaction(principal.getUsername(), referenceNumber);
    }
}

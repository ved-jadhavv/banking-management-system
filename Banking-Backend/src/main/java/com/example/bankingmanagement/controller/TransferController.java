package com.example.bankingmanagement.controller;

import com.example.bankingmanagement.dto.request.TransferRequest;
import com.example.bankingmanagement.dto.response.TransactionResponse;
import com.example.bankingmanagement.service.TransferService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {
    private final TransferService transferService;
    public TransferController(TransferService transferService) { this.transferService = transferService; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse transfer(@AuthenticationPrincipal UserDetails principal,
                                        @Valid @RequestBody TransferRequest request) {
        return transferService.transfer(principal.getUsername(), request);
    }
}

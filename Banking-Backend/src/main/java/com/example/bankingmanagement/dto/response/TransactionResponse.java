package com.example.bankingmanagement.dto.response;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionResponse(Long id, String referenceNumber, BigDecimal amount,
                                  String type, String status, String description,
                                  String fromAccountNumber, String toAccountNumber,
                                  Instant createdAt) {}

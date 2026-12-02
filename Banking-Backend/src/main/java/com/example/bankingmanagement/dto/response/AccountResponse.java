package com.example.bankingmanagement.dto.response;

import java.math.BigDecimal;
import java.time.Instant;

public record AccountResponse(Long id, String accountNumber, String accountType,
                              String status, BigDecimal balance, String ownerName,
                              Instant createdAt) {}

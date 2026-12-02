package com.example.bankingmanagement.dto.request;

import com.example.bankingmanagement.entity.enums.AccountType;
import jakarta.validation.constraints.NotNull;

public record CreateAccountRequest(@NotNull AccountType accountType) {}

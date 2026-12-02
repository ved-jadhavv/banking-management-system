package com.example.bankingmanagement.dto.request;

import com.example.bankingmanagement.entity.enums.AccountStatus;
import jakarta.validation.constraints.NotNull;

public record AccountStatusRequest(@NotNull AccountStatus status) {}

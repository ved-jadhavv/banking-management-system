package com.example.bankingmanagement.dto.request;

import jakarta.validation.constraints.NotNull;

public record CustomerStatusRequest(@NotNull Boolean enabled) {}

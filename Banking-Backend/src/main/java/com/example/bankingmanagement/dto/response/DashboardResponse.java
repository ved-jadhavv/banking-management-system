package com.example.bankingmanagement.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record DashboardResponse(String customerName, int accountCount,
                                BigDecimal totalBalance,
                                List<AccountResponse> accounts,
                                List<TransactionResponse> recentTransactions) {}

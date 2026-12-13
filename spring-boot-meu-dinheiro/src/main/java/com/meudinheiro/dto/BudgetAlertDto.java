package com.meudinheiro.dto;

import com.meudinheiro.model.TransactionCategory;
import java.math.BigDecimal;

public record BudgetAlertDto(
    String id,
    String goalId,
    TransactionCategory category,
    String categoryLabel,
    String type, // "warning" | "danger"
    String message,
    BigDecimal spentAmount,
    BigDecimal limitAmount,
    double percentage
) {}

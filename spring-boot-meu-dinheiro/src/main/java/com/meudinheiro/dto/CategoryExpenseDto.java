package com.meudinheiro.dto;

import com.meudinheiro.model.TransactionCategory;
import java.math.BigDecimal;

public record CategoryExpenseDto(
    TransactionCategory category,
    String label,
    BigDecimal total,
    double percentage,
    long count,
    BigDecimal budgetLimit,
    String color
) {}

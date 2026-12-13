package com.meudinheiro.dto;

import java.math.BigDecimal;

public record MonthlySummaryDto(
    int month,
    int year,
    BigDecimal totalIncome,
    BigDecimal totalExpenses,
    BigDecimal netSavings,
    double savingsRate,
    BigDecimal creditCardTotal
) {}

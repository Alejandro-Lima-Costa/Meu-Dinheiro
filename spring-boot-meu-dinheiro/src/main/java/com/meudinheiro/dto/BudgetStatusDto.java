package com.meudinheiro.dto;

import com.meudinheiro.model.BudgetGoal;
import java.math.BigDecimal;

public record BudgetStatusDto(
    BudgetGoal goal,
    BigDecimal spent,
    double percentage,
    BigDecimal remaining,
    String status // "safe" | "warning" | "danger"
) {}

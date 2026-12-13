package com.meudinheiro.dto;

import java.math.BigDecimal;

public record PeriodComparisonDto(
    BigDecimal currentTotal,
    BigDecimal prevTotal,
    BigDecimal diffAmount,
    double percentageChange,
    boolean reduced
) {}

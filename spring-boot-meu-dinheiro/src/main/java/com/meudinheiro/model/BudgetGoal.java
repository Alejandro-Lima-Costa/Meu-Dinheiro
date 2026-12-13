package com.meudinheiro.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

@Entity
@Table(name = "budget_goals")
public class BudgetGoal {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true)
    private TransactionCategory category;

    @NotNull
    @Positive
    @Column(name = "monthly_limit", nullable = false, precision = 15, scale = 2)
    private BigDecimal monthlyLimit;

    @Column(name = "alert_threshold", nullable = false)
    private int alertThreshold = 80;

    @Column(nullable = false)
    private String period = "monthly";

    public BudgetGoal() {}

    public BudgetGoal(TransactionCategory category, BigDecimal monthlyLimit, int alertThreshold) {
        this.category = category;
        this.monthlyLimit = monthlyLimit;
        this.alertThreshold = alertThreshold;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public TransactionCategory getCategory() { return category; }
    public void setCategory(TransactionCategory category) { this.category = category; }

    public BigDecimal getMonthlyLimit() { return monthlyLimit; }
    public void setMonthlyLimit(BigDecimal monthlyLimit) { this.monthlyLimit = monthlyLimit; }

    public int getAlertThreshold() { return alertThreshold; }
    public void setAlertThreshold(int alertThreshold) { this.alertThreshold = alertThreshold; }

    public String getPeriod() { return period; }
    public void setPeriod(String period) { this.period = period; }
}

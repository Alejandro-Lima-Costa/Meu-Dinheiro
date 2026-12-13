package com.meudinheiro.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

@Entity
@Table(name = "credit_cards")
public class CreditCard {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @NotBlank
    @Column(nullable = false)
    private String name;

    @NotBlank
    @Column(nullable = false)
    private String institution;

    @Column(nullable = false)
    private String brand = "Mastercard";

    @NotNull
    @Column(name = "credit_limit", nullable = false, precision = 15, scale = 2)
    private BigDecimal limitAmount = BigDecimal.ZERO;

    @NotNull
    @Column(name = "current_invoice", nullable = false, precision = 15, scale = 2)
    private BigDecimal currentInvoice = BigDecimal.ZERO;

    @NotNull
    @Column(name = "available_limit", nullable = false, precision = 15, scale = 2)
    private BigDecimal availableLimit = BigDecimal.ZERO;

    @Column(name = "closing_day", nullable = false)
    private int closingDay = 5;

    @Column(name = "due_day", nullable = false)
    private int dueDay = 12;

    @Column(name = "last_four_digits", nullable = false)
    private String lastFourDigits = "0000";

    private String color = "#8B5CF6";

    @Column(name = "is_connected", nullable = false)
    private boolean connected = true;

    @Column(name = "last_sync_time")
    private String lastSyncTime = "Agora mesmo";

    public CreditCard() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getInstitution() { return institution; }
    public void setInstitution(String institution) { this.institution = institution; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public BigDecimal getLimitAmount() { return limitAmount; }
    public void setLimitAmount(BigDecimal limitAmount) { this.limitAmount = limitAmount; }

    public BigDecimal getCurrentInvoice() { return currentInvoice; }
    public void setCurrentInvoice(BigDecimal currentInvoice) { this.currentInvoice = currentInvoice; }

    public BigDecimal getAvailableLimit() { return availableLimit; }
    public void setAvailableLimit(BigDecimal availableLimit) { this.availableLimit = availableLimit; }

    public int getClosingDay() { return closingDay; }
    public void setClosingDay(int closingDay) { this.closingDay = closingDay; }

    public int getDueDay() { return dueDay; }
    public void setDueDay(int dueDay) { this.dueDay = dueDay; }

    public String getLastFourDigits() { return lastFourDigits; }
    public void setLastFourDigits(String lastFourDigits) { this.lastFourDigits = lastFourDigits; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public boolean isConnected() { return connected; }
    public void setConnected(boolean connected) { this.connected = connected; }

    public String getLastSyncTime() { return lastSyncTime; }
    public void setLastSyncTime(String lastSyncTime) { this.lastSyncTime = lastSyncTime; }
}

package com.meudinheiro.service;

import com.meudinheiro.dto.*;
import com.meudinheiro.model.*;
import com.meudinheiro.repository.*;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class FinanceService {

    private final TransactionRepository transactionRepository;
    private final BankAccountRepository bankAccountRepository;
    private final CreditCardRepository creditCardRepository;
    private final BudgetGoalRepository budgetGoalRepository;
    private final SecuritySettingsRepository securitySettingsRepository;

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    public FinanceService(
            TransactionRepository transactionRepository,
            BankAccountRepository bankAccountRepository,
            CreditCardRepository creditCardRepository,
            BudgetGoalRepository budgetGoalRepository,
            SecuritySettingsRepository securitySettingsRepository
    ) {
        this.transactionRepository = transactionRepository;
        this.bankAccountRepository = bankAccountRepository;
        this.creditCardRepository = creditCardRepository;
        this.budgetGoalRepository = budgetGoalRepository;
        this.securitySettingsRepository = securitySettingsRepository;
    }

    @PostConstruct
    public void initDefaults() {
        if (securitySettingsRepository.findById(1L).isEmpty()) {
            securitySettingsRepository.save(new SecuritySettings());
        }
        if (budgetGoalRepository.count() == 0) {
            budgetGoalRepository.saveAll(List.of(
                new BudgetGoal(TransactionCategory.ALIMENTACAO, new BigDecimal("1800.00"), 80),
                new BudgetGoal(TransactionCategory.MORADIA, new BigDecimal("3200.00"), 85),
                new BudgetGoal(TransactionCategory.TRANSPORTE, new BigDecimal("750.00"), 80),
                new BudgetGoal(TransactionCategory.LAZER, new BigDecimal("600.00"), 80),
                new BudgetGoal(TransactionCategory.ASSINATURAS, new BigDecimal("280.00"), 90),
                new BudgetGoal(TransactionCategory.SAUDE, new BigDecimal("500.00"), 80)
            ));
        }
    }

    public String formatCurrency(BigDecimal value, boolean privacyMode) {
        if (privacyMode) {
            return "R$ ••••••";
        }
        NumberFormat nf = NumberFormat.getCurrencyInstance(PT_BR);
        return nf.format(value != null ? value : BigDecimal.ZERO);
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAllByOrderByDateDesc();
    }

    public List<Transaction> getTransactionsByMonth(int month, int year) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());
        return transactionRepository.findByDateBetweenOrderByDateDesc(start, end);
    }

    public List<BankAccount> getAllAccounts() {
        return bankAccountRepository.findAll();
    }

    public List<CreditCard> getAllCards() {
        return creditCardRepository.findAll();
    }

    public List<BudgetGoal> getAllGoals() {
        return budgetGoalRepository.findAll();
    }

    public SecuritySettings getSecuritySettings() {
        return securitySettingsRepository.findById(1L)
                .orElseGet(() -> securitySettingsRepository.save(new SecuritySettings()));
    }

    public BigDecimal getTotalBankBalance() {
        return getAllAccounts().stream()
                .map(BankAccount::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Transactional
    public Transaction addTransaction(Transaction tx) {
        Transaction saved = transactionRepository.save(tx);

        if (tx.getAccountId() != null && !tx.getAccountId().equals("carteira-padrao")) {
            if (tx.getType() == TransactionType.EXPENSE && tx.getPaymentMethod() == PaymentMethod.CREDIT_CARD) {
                creditCardRepository.findById(tx.getAccountId()).ifPresent(card -> {
                    card.setCurrentInvoice(card.getCurrentInvoice().add(tx.getAmount()));
                    BigDecimal newAvail = card.getAvailableLimit().subtract(tx.getAmount());
                    card.setAvailableLimit(newAvail.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : newAvail);
                    creditCardRepository.save(card);
                });
            } else {
                bankAccountRepository.findById(tx.getAccountId()).ifPresent(acc -> {
                    if (tx.getType() == TransactionType.EXPENSE) {
                        acc.setBalance(acc.getBalance().subtract(tx.getAmount()));
                    } else {
                        acc.setBalance(acc.getBalance().add(tx.getAmount()));
                    }
                    bankAccountRepository.save(acc);
                });
            }
        }
        return saved;
    }

    @Transactional
    public void deleteTransaction(String id) {
        transactionRepository.findById(id).ifPresent(tx -> {
            if (tx.getAccountId() != null && !tx.getAccountId().equals("carteira-padrao")) {
                if (tx.getType() == TransactionType.EXPENSE && tx.getPaymentMethod() == PaymentMethod.CREDIT_CARD) {
                    creditCardRepository.findById(tx.getAccountId()).ifPresent(card -> {
                        BigDecimal newInvoice = card.getCurrentInvoice().subtract(tx.getAmount());
                        card.setCurrentInvoice(newInvoice.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : newInvoice);
                        card.setAvailableLimit(card.getAvailableLimit().add(tx.getAmount()));
                        creditCardRepository.save(card);
                    });
                } else {
                    bankAccountRepository.findById(tx.getAccountId()).ifPresent(acc -> {
                        if (tx.getType() == TransactionType.EXPENSE) {
                            acc.setBalance(acc.getBalance().add(tx.getAmount()));
                        } else {
                            acc.setBalance(acc.getBalance().subtract(tx.getAmount()));
                        }
                        bankAccountRepository.save(acc);
                    });
                }
            }
            transactionRepository.delete(tx);
        });
    }

    @Transactional
    public BankAccount addAccount(BankAccount acc) {
        if (acc.getAccountNumberMasked() == null || acc.getAccountNumberMasked().isBlank()) {
            acc.setAccountNumberMasked("Ag. 0001 · CC " + (10000 + new Random().nextInt(89999)) + "-0");
        }
        return bankAccountRepository.save(acc);
    }

    @Transactional
    public void deleteAccount(String id) {
        bankAccountRepository.deleteById(id);
    }

    @Transactional
    public CreditCard addCard(CreditCard card) {
        if (card.getAvailableLimit() == null || card.getAvailableLimit().compareTo(BigDecimal.ZERO) == 0) {
            BigDecimal invoice = card.getCurrentInvoice() != null ? card.getCurrentInvoice() : BigDecimal.ZERO;
            card.setAvailableLimit(card.getLimitAmount().subtract(invoice).max(BigDecimal.ZERO));
        }
        return creditCardRepository.save(card);
    }

    @Transactional
    public void deleteCard(String id) {
        creditCardRepository.deleteById(id);
    }

    @Transactional
    public BudgetGoal saveGoal(String id, TransactionCategory category, BigDecimal monthlyLimit, int alertThreshold) {
        BudgetGoal goal = null;
        if (id != null && !id.isBlank()) {
            goal = budgetGoalRepository.findById(id).orElse(null);
        }
        if (goal == null) {
            goal = budgetGoalRepository.findByCategory(category).orElse(new BudgetGoal());
            goal.setCategory(category);
        }
        goal.setMonthlyLimit(monthlyLimit);
        goal.setAlertThreshold(alertThreshold);
        return budgetGoalRepository.save(goal);
    }

    @Transactional
    public void deleteGoal(String id) {
        budgetGoalRepository.deleteById(id);
    }

    @Transactional
    public void syncAllInstitutions() {
        String timeStr = "Hoje às " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        List<BankAccount> accounts = bankAccountRepository.findAll();
        accounts.forEach(a -> a.setLastSyncTime(timeStr));
        bankAccountRepository.saveAll(accounts);

        List<CreditCard> cards = creditCardRepository.findAll();
        cards.forEach(c -> c.setLastSyncTime(timeStr));
        creditCardRepository.saveAll(cards);
    }

    @Transactional
    public void resetToZero() {
        transactionRepository.deleteAll();
        creditCardRepository.deleteAll();
        bankAccountRepository.deleteAll();
    }

    @Transactional
    public SecuritySettings togglePrivacy() {
        SecuritySettings settings = getSecuritySettings();
        settings.setPrivacyMode(!settings.isPrivacyMode());
        return securitySettingsRepository.save(settings);
    }

    @Transactional
    public SecuritySettings setLocked(boolean locked) {
        SecuritySettings settings = getSecuritySettings();
        settings.setLocked(locked);
        return securitySettingsRepository.save(settings);
    }

    @Transactional
    public SecuritySettings updateSecurity(boolean biometricEnabled, boolean autoSync) {
        SecuritySettings settings = getSecuritySettings();
        settings.setBiometricEnabled(biometricEnabled);
        settings.setAutoSync(autoSync);
        return securitySettingsRepository.save(settings);
    }

    public MonthlySummaryDto calculateMonthlySummary(int month, int year) {
        List<Transaction> list = getTransactionsByMonth(month, year);
        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expenses = BigDecimal.ZERO;
        BigDecimal cardTotal = BigDecimal.ZERO;

        for (Transaction tx : list) {
            if (tx.getType() == TransactionType.INCOME) {
                income = income.add(tx.getAmount());
            } else {
                expenses = expenses.add(tx.getAmount());
                if (tx.getPaymentMethod() == PaymentMethod.CREDIT_CARD) {
                    cardTotal = cardTotal.add(tx.getAmount());
                }
            }
        }

        BigDecimal netSavings = income.subtract(expenses);
        double savingsRate = 0.0;
        if (income.compareTo(BigDecimal.ZERO) > 0 && netSavings.compareTo(BigDecimal.ZERO) > 0) {
            savingsRate = netSavings.multiply(BigDecimal.valueOf(100))
                    .divide(income, 1, RoundingMode.HALF_UP)
                    .doubleValue();
        }

        return new MonthlySummaryDto(month, year, income, expenses, netSavings, savingsRate, cardTotal);
    }

    public List<CategoryExpenseDto> calculateCategoryBreakdown(int month, int year) {
        List<Transaction> expenses = getTransactionsByMonth(month, year).stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .toList();

        Map<TransactionCategory, BigDecimal> sums = new EnumMap<>(TransactionCategory.class);
        Map<TransactionCategory, Long> counts = new EnumMap<>(TransactionCategory.class);
        BigDecimal totalExpense = BigDecimal.ZERO;

        for (Transaction tx : expenses) {
            sums.merge(tx.getCategory(), tx.getAmount(), BigDecimal::add);
            counts.merge(tx.getCategory(), 1L, Long::sum);
            totalExpense = totalExpense.add(tx.getAmount());
        }

        Map<TransactionCategory, BigDecimal> goalLimits = new EnumMap<>(TransactionCategory.class);
        for (BudgetGoal goal : getAllGoals()) {
            goalLimits.put(goal.getCategory(), goal.getMonthlyLimit());
        }

        BigDecimal finalTotal = totalExpense;
        return sums.entrySet().stream()
                .map(entry -> {
                    TransactionCategory cat = entry.getKey();
                    BigDecimal val = entry.getValue();
                    double pct = finalTotal.compareTo(BigDecimal.ZERO) > 0
                            ? val.multiply(BigDecimal.valueOf(100)).divide(finalTotal, 1, RoundingMode.HALF_UP).doubleValue()
                            : 0.0;
                    return new CategoryExpenseDto(
                            cat,
                            cat.getLabel(),
                            val,
                            pct,
                            counts.getOrDefault(cat, 0L),
                            goalLimits.get(cat),
                            cat.getColor()
                    );
                })
                .sorted(Comparator.comparing(CategoryExpenseDto::total).reversed())
                .toList();
    }

    public List<BudgetStatusDto> calculateBudgetStatus(int month, int year) {
        List<Transaction> expenses = getTransactionsByMonth(month, year).stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .toList();

        Map<TransactionCategory, BigDecimal> spentMap = new EnumMap<>(TransactionCategory.class);
        for (Transaction tx : expenses) {
            spentMap.merge(tx.getCategory(), tx.getAmount(), BigDecimal::add);
        }

        return getAllGoals().stream()
                .map(goal -> {
                    BigDecimal spent = spentMap.getOrDefault(goal.getCategory(), BigDecimal.ZERO);
                    BigDecimal limit = goal.getMonthlyLimit();
                    double pct = limit.compareTo(BigDecimal.ZERO) > 0
                            ? spent.multiply(BigDecimal.valueOf(100)).divide(limit, 1, RoundingMode.HALF_UP).doubleValue()
                            : 0.0;
                    BigDecimal remaining = limit.subtract(spent);
                    String status = "safe";
                    if (pct >= 100.0) status = "danger";
                    else if (pct >= goal.getAlertThreshold()) status = "warning";
                    return new BudgetStatusDto(goal, spent, pct, remaining, status);
                })
                .sorted(Comparator.comparingDouble(BudgetStatusDto::percentage).reversed())
                .toList();
    }

    public List<BudgetAlertDto> generateBudgetAlerts(int month, int year) {
        List<BudgetStatusDto> statuses = calculateBudgetStatus(month, year);
        List<BudgetAlertDto> alerts = new ArrayList<>();
        for (BudgetStatusDto item : statuses) {
            if ("danger".equals(item.status())) {
                BigDecimal exceeded = item.spent().subtract(item.goal().getMonthlyLimit());
                alerts.add(new BudgetAlertDto(
                        "alert-" + item.goal().getId(),
                        item.goal().getId(),
                        item.goal().getCategory(),
                        item.goal().getCategory().getLabel(),
                        "danger",
                        "Limite ultrapassado em " + item.goal().getCategory().getLabel()
                                + "! Excedido em " + formatCurrency(exceeded, false) + ".",
                        item.spent(),
                        item.goal().getMonthlyLimit(),
                        item.percentage()
                ));
            } else if ("warning".equals(item.status())) {
                BigDecimal remaining = item.goal().getMonthlyLimit().subtract(item.spent());
                alerts.add(new BudgetAlertDto(
                        "alert-" + item.goal().getId(),
                        item.goal().getId(),
                        item.goal().getCategory(),
                        item.goal().getCategory().getLabel(),
                        "warning",
                        "Atenção: " + item.percentage() + "% da meta de "
                                + item.goal().getCategory().getLabel()
                                + " atingida. Restam " + formatCurrency(remaining, false) + ".",
                        item.spent(),
                        item.goal().getMonthlyLimit(),
                        item.percentage()
                ));
            }
        }
        return alerts;
    }

    public PeriodComparisonDto compareExpensesBetweenPeriods(int currMonth, int currYear, int prevMonth, int prevYear) {
        BigDecimal currentTotal = calculateMonthlySummary(currMonth, currYear).totalExpenses();
        BigDecimal prevTotal = calculateMonthlySummary(prevMonth, prevYear).totalExpenses();
        BigDecimal diff = currentTotal.subtract(prevTotal);
        double pctChange = 0.0;
        if (prevTotal.compareTo(BigDecimal.ZERO) > 0) {
            pctChange = diff.multiply(BigDecimal.valueOf(100))
                    .divide(prevTotal, 1, RoundingMode.HALF_UP)
                    .doubleValue();
        }
        return new PeriodComparisonDto(currentTotal, prevTotal, diff, pctChange, diff.compareTo(BigDecimal.ZERO) <= 0);
    }

    public List<Double> calculateDailyCumulativeExpense(int month, int year) {
        List<Transaction> expenses = getTransactionsByMonth(month, year).stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .toList();
        double[] daily = new double[31];
        for (Transaction tx : expenses) {
            int day = Math.min(31, Math.max(1, tx.getDate().getDayOfMonth()));
            daily[day - 1] += tx.getAmount().doubleValue();
        }
        List<Double> cumulative = new ArrayList<>(31);
        double running = 0.0;
        for (int i = 0; i < 31; i++) {
            running += daily[i];
            cumulative.add(Math.round(running * 100.0) / 100.0);
        }
        return cumulative;
    }
}

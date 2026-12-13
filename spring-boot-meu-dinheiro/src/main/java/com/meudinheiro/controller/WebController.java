package com.meudinheiro.controller;

import com.meudinheiro.model.*;
import com.meudinheiro.service.FinanceService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
public class WebController {

    private final FinanceService financeService;

    public WebController(FinanceService financeService) {
        this.financeService = financeService;
    }

    @GetMapping("/")
    public String home(
            @RequestParam(defaultValue = "dashboard") String tab,
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year,
            Model model
    ) {
        LocalDate now = LocalDate.now();
        int currentMonth = month != null ? month : now.getMonthValue();
        int currentYear = year != null ? year : now.getYear();

        int prevMonth = currentMonth == 1 ? 12 : currentMonth - 1;
        int prevYear = currentMonth == 1 ? currentYear - 1 : currentYear;

        List<Transaction> allTransactions = financeService.getAllTransactions();
        List<Transaction> monthlyIncomes = financeService.getTransactionsByMonth(currentMonth, currentYear)
                .stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .toList();

        model.addAttribute("activeTab", tab);
        model.addAttribute("currentMonth", currentMonth);
        model.addAttribute("currentYear", currentYear);
        model.addAttribute("prevMonth", prevMonth);
        model.addAttribute("prevYear", prevYear);
        model.addAttribute("totalBankBalance", financeService.getTotalBankBalance());
        model.addAttribute("summary", financeService.calculateMonthlySummary(currentMonth, currentYear));
        model.addAttribute("comparison", financeService.compareExpensesBetweenPeriods(currentMonth, currentYear, prevMonth, prevYear));
        model.addAttribute("categories", financeService.calculateCategoryBreakdown(currentMonth, currentYear));
        model.addAttribute("budgetStatuses", financeService.calculateBudgetStatus(currentMonth, currentYear));
        model.addAttribute("alerts", financeService.generateBudgetAlerts(currentMonth, currentYear));
        model.addAttribute("dailyCurrent", financeService.calculateDailyCumulativeExpense(currentMonth, currentYear));
        model.addAttribute("dailyPrev", financeService.calculateDailyCumulativeExpense(prevMonth, prevYear));
        model.addAttribute("transactions", allTransactions);
        model.addAttribute("monthlyIncomes", monthlyIncomes);
        model.addAttribute("accounts", financeService.getAllAccounts());
        model.addAttribute("cards", financeService.getAllCards());
        model.addAttribute("goals", financeService.getAllGoals());
        model.addAttribute("security", financeService.getSecuritySettings());
        model.addAttribute("allCategories", TransactionCategory.values());
        model.addAttribute("financeService", financeService);

        return "index";
    }

    @PostMapping("/transactions/add")
    public String addTransaction(
            @RequestParam TransactionType type,
            @RequestParam String description,
            @RequestParam String amount,
            @RequestParam TransactionCategory category,
            @RequestParam(defaultValue = "carteira-padrao") String accountId,
            @RequestParam(defaultValue = "PIX") PaymentMethod paymentMethod,
            @RequestParam(required = false) String date,
            @RequestParam(required = false) String notes,
            RedirectAttributes redirectAttributes
    ) {
        BigDecimal parsedAmount = parseBrazilianAmount(amount);
        if (parsedAmount != null && parsedAmount.compareTo(BigDecimal.ZERO) > 0 && !description.isBlank()) {
            Transaction tx = new Transaction();
            tx.setType(type);
            tx.setDescription(description.trim());
            tx.setAmount(parsedAmount);
            tx.setCategory(category);
            tx.setAccountId(accountId);
            tx.setPaymentMethod(paymentMethod);
            tx.setDate(date != null && !date.isBlank() ? LocalDate.parse(date) : LocalDate.now());
            tx.setNotes(notes != null && !notes.isBlank() ? notes.trim() : null);
            financeService.addTransaction(tx);
            redirectAttributes.addFlashAttribute("toast", "Lançamento adicionado e recalculado em tempo real!");
        }
        return "redirect:/";
    }

    @PostMapping("/transactions/delete/{id}")
    public String deleteTransaction(@PathVariable String id, RedirectAttributes redirectAttributes) {
        financeService.deleteTransaction(id);
        redirectAttributes.addFlashAttribute("toast", "Lançamento excluído com sucesso.");
        return "redirect:/";
    }

    @PostMapping("/accounts/add")
    public String addAccount(
            @RequestParam String institution,
            @RequestParam String name,
            @RequestParam(defaultValue = "checking") String type,
            @RequestParam(defaultValue = "0") String balance,
            @RequestParam(defaultValue = "#10B981") String color,
            RedirectAttributes redirectAttributes
    ) {
        BankAccount acc = new BankAccount();
        acc.setInstitution(institution);
        acc.setName(name.isBlank() ? "Conta " + institution : name);
        acc.setType(type);
        BigDecimal parsed = parseBrazilianAmount(balance);
        acc.setBalance(parsed != null ? parsed : BigDecimal.ZERO);
        acc.setColor(color);
        financeService.addAccount(acc);
        redirectAttributes.addFlashAttribute("toast", "Conta " + acc.getName() + " sincronizada via Open Finance!");
        return "redirect:/?tab=banks";
    }

    @PostMapping("/accounts/delete/{id}")
    public String deleteAccount(@PathVariable String id, RedirectAttributes redirectAttributes) {
        financeService.deleteAccount(id);
        redirectAttributes.addFlashAttribute("toast", "Conta bancária removida.");
        return "redirect:/?tab=banks";
    }

    @PostMapping("/cards/add")
    public String addCard(
            @RequestParam String institution,
            @RequestParam String name,
            @RequestParam(defaultValue = "Mastercard") String brand,
            @RequestParam String limitAmount,
            @RequestParam(defaultValue = "0") String currentInvoice,
            @RequestParam(defaultValue = "5") int closingDay,
            @RequestParam(defaultValue = "12") int dueDay,
            @RequestParam(defaultValue = "8492") String lastFourDigits,
            @RequestParam(defaultValue = "#8B5CF6") String color,
            RedirectAttributes redirectAttributes
    ) {
        BigDecimal limit = parseBrazilianAmount(limitAmount);
        BigDecimal invoice = parseBrazilianAmount(currentInvoice);
        if (limit != null && limit.compareTo(BigDecimal.ZERO) > 0) {
            CreditCard card = new CreditCard();
            card.setInstitution(institution);
            card.setName(name.isBlank() ? institution + " Card" : name);
            card.setBrand(brand);
            card.setLimitAmount(limit);
            card.setCurrentInvoice(invoice != null ? invoice : BigDecimal.ZERO);
            card.setAvailableLimit(limit.subtract(card.getCurrentInvoice()).max(BigDecimal.ZERO));
            card.setClosingDay(closingDay);
            card.setDueDay(dueDay);
            card.setLastFourDigits(lastFourDigits);
            card.setColor(color);
            financeService.addCard(card);
            redirectAttributes.addFlashAttribute("toast", "Cartão " + card.getName() + " adicionado ao painel!");
        }
        return "redirect:/?tab=banks";
    }

    @PostMapping("/cards/delete/{id}")
    public String deleteCard(@PathVariable String id, RedirectAttributes redirectAttributes) {
        financeService.deleteCard(id);
        redirectAttributes.addFlashAttribute("toast", "Cartão excluído com sucesso.");
        return "redirect:/?tab=banks";
    }

    @PostMapping("/goals/save")
    public String saveGoal(
            @RequestParam(required = false) String id,
            @RequestParam TransactionCategory category,
            @RequestParam String monthlyLimit,
            @RequestParam(defaultValue = "80") int alertThreshold,
            RedirectAttributes redirectAttributes
    ) {
        BigDecimal limit = parseBrazilianAmount(monthlyLimit);
        if (limit != null && limit.compareTo(BigDecimal.ZERO) > 0) {
            financeService.saveGoal(id, category, limit, alertThreshold);
            redirectAttributes.addFlashAttribute("toast", "Meta de orçamento atualizada para " + category.getLabel() + "!");
        }
        return "redirect:/?tab=budgets";
    }

    @PostMapping("/goals/delete/{id}")
    public String deleteGoal(@PathVariable String id, RedirectAttributes redirectAttributes) {
        financeService.deleteGoal(id);
        redirectAttributes.addFlashAttribute("toast", "Meta de orçamento removida.");
        return "redirect:/?tab=budgets";
    }

    @PostMapping("/sync")
    public String syncAll(@RequestParam(defaultValue = "dashboard") String tab, RedirectAttributes redirectAttributes) {
        financeService.syncAllInstitutions();
        redirectAttributes.addFlashAttribute("toast", "Todas as contas e cartões foram sincronizados com sucesso!");
        return "redirect:/?tab=" + tab;
    }

    @PostMapping("/security/privacy")
    public String togglePrivacy(@RequestParam(defaultValue = "dashboard") String tab) {
        financeService.togglePrivacy();
        return "redirect:/?tab=" + tab;
    }

    @PostMapping("/security/lock")
    public String setLock(@RequestParam boolean locked) {
        financeService.setLocked(locked);
        return "redirect:/";
    }

    @PostMapping("/security/update")
    public String updateSecurity(
            @RequestParam(defaultValue = "false") boolean biometricEnabled,
            @RequestParam(defaultValue = "false") boolean autoSync,
            RedirectAttributes redirectAttributes
    ) {
        financeService.updateSecurity(biometricEnabled, autoSync);
        redirectAttributes.addFlashAttribute("toast", "Configurações de segurança atualizadas!");
        return "redirect:/";
    }

    @PostMapping("/reset")
    public String resetToZero(RedirectAttributes redirectAttributes) {
        financeService.resetToZero();
        redirectAttributes.addFlashAttribute("toast", "Aplicativo zerado com sucesso! Pronto para usar do zero.");
        return "redirect:/";
    }

    private BigDecimal parseBrazilianAmount(String raw) {
        if (raw == null || raw.isBlank()) return null;
        try {
            String normalized = raw.trim().replace("R$", "").trim();
            if (normalized.contains(",")) {
                normalized = normalized.replace(".", "").replace(",", ".");
            }
            return new BigDecimal(normalized);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

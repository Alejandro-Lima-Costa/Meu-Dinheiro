package com.meudinheiro.controller;

import com.meudinheiro.dto.MonthlySummaryDto;
import com.meudinheiro.model.*;
import com.meudinheiro.service.FinanceService;
import com.meudinheiro.service.PdfReportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final FinanceService financeService;
    private final PdfReportService pdfReportService;

    public ApiController(FinanceService financeService, PdfReportService pdfReportService) {
        this.financeService = financeService;
        this.pdfReportService = pdfReportService;
    }

    @GetMapping("/summary")
    public Map<String, Object> getSummary(
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year
    ) {
        LocalDate now = LocalDate.now();
        int m = month != null ? month : now.getMonthValue();
        int y = year != null ? year : now.getYear();
        MonthlySummaryDto summary = financeService.calculateMonthlySummary(m, y);

        return Map.of(
                "summary", summary,
                "categories", financeService.calculateCategoryBreakdown(m, y),
                "budgets", financeService.calculateBudgetStatus(m, y),
                "alerts", financeService.generateBudgetAlerts(m, y)
        );
    }

    @GetMapping("/transactions")
    public List<Transaction> listTransactions() {
        return financeService.getAllTransactions();
    }

    @PostMapping("/transactions")
    public Transaction createTransaction(@RequestBody Transaction tx) {
        return financeService.addTransaction(tx);
    }

    @DeleteMapping("/transactions/{id}")
    public ResponseEntity<Void> deleteTransaction(@PathVariable String id) {
        financeService.deleteTransaction(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/accounts")
    public List<BankAccount> listAccounts() {
        return financeService.getAllAccounts();
    }

    @GetMapping("/cards")
    public List<CreditCard> listCards() {
        return financeService.getAllCards();
    }

    @DeleteMapping("/cards/{id}")
    public ResponseEntity<Void> deleteCard(@PathVariable String id) {
        financeService.deleteCard(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/reports/pdf")
    public ResponseEntity<byte[]> downloadPdf(
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year
    ) {
        LocalDate now = LocalDate.now();
        int m = month != null ? month : now.getMonthValue();
        int y = year != null ? year : now.getYear();

        byte[] pdfBytes = pdfReportService.generateMonthlyReportPdf(m, y);
        String filename = String.format("relatorio-meu-dinheiro-%02d-%d.pdf", m, y);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
}

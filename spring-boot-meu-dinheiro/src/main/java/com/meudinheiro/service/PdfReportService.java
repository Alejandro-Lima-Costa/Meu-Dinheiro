package com.meudinheiro.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.meudinheiro.dto.BudgetStatusDto;
import com.meudinheiro.dto.CategoryExpenseDto;
import com.meudinheiro.dto.MonthlySummaryDto;
import com.meudinheiro.model.CreditCard;
import com.meudinheiro.model.Transaction;
import com.meudinheiro.model.TransactionType;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class PdfReportService {

    private final FinanceService financeService;

    private static final String[] MONTH_NAMES = {
        "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
        "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"
    };

    public PdfReportService(FinanceService financeService) {
        this.financeService = financeService;
    }

    public byte[] generateMonthlyReportPdf(int month, int year) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 36, 36, 36, 36);

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            String monthName = MONTH_NAMES[Math.max(0, Math.min(11, month - 1))];
            MonthlySummaryDto summary = financeService.calculateMonthlySummary(month, year);
            List<CategoryExpenseDto> categories = financeService.calculateCategoryBreakdown(month, year);
            List<BudgetStatusDto> budgetStatuses = financeService.calculateBudgetStatus(month, year);
            List<CreditCard> cards = financeService.getAllCards();
            List<Transaction> transactions = financeService.getTransactionsByMonth(month, year);

            Font titleFont = new Font(Font.HELVETICA, 18, Font.BOLD, Color.WHITE);
            Font subtitleFont = new Font(Font.HELVETICA, 9, Font.NORMAL, new Color(203, 213, 225));
            Font sectionFont = new Font(Font.HELVETICA, 12, Font.BOLD, new Color(15, 23, 42));
            Font tableHeaderFont = new Font(Font.HELVETICA, 9, Font.BOLD, Color.WHITE);
            Font cellFont = new Font(Font.HELVETICA, 8.5f, Font.NORMAL, new Color(30, 41, 59));

            // Header Banner
            PdfPTable header = new PdfPTable(2);
            header.setWidthPercentage(100);
            header.setSpacingAfter(16f);

            PdfPCell leftHeader = new PdfPCell();
            leftHeader.setBackgroundColor(new Color(15, 23, 42));
            leftHeader.setPadding(14f);
            leftHeader.setBorder(Rectangle.NO_BORDER);
            leftHeader.addElement(new Paragraph("MEU DINHEIRO", titleFont));
            leftHeader.addElement(new Paragraph("RELATÓRIO FINANCEIRO MENSAL CONSOLIDADO", subtitleFont));

            PdfPCell rightHeader = new PdfPCell();
            rightHeader.setBackgroundColor(new Color(15, 23, 42));
            rightHeader.setPadding(14f);
            rightHeader.setBorder(Rectangle.NO_BORDER);
            rightHeader.setHorizontalAlignment(Element.ALIGN_RIGHT);
            Paragraph periodPara = new Paragraph(monthName.toUpperCase() + " / " + year,
                    new Font(Font.HELVETICA, 13, Font.BOLD, new Color(52, 211, 153)));
            periodPara.setAlignment(Element.ALIGN_RIGHT);
            rightHeader.addElement(periodPara);

            header.addCell(leftHeader);
            header.addCell(rightHeader);
            document.add(header);

            // 1. Summary Table
            document.add(new Paragraph("1. Resumo Executivo", sectionFont));
            PdfPTable summaryTable = new PdfPTable(4);
            summaryTable.setWidthPercentage(100);
            summaryTable.setSpacingBefore(6f);
            summaryTable.setSpacingAfter(14f);

            addHeaderCell(summaryTable, "Receitas", tableHeaderFont, new Color(16, 185, 129));
            addHeaderCell(summaryTable, "Despesas", tableHeaderFont, new Color(244, 63, 94));
            addHeaderCell(summaryTable, "Saldo Líquido", tableHeaderFont, new Color(15, 23, 42));
            addHeaderCell(summaryTable, "Faturas Cartão", tableHeaderFont, new Color(99, 102, 241));

            addBodyCell(summaryTable, financeService.formatCurrency(summary.totalIncome(), false), cellFont);
            addBodyCell(summaryTable, financeService.formatCurrency(summary.totalExpenses(), false), cellFont);
            addBodyCell(summaryTable, financeService.formatCurrency(summary.netSavings(), false)
                    + " (" + summary.savingsRate() + "%)", cellFont);
            addBodyCell(summaryTable, financeService.formatCurrency(summary.creditCardTotal(), false), cellFont);
            document.add(summaryTable);

            // 2. Category & Goals
            document.add(new Paragraph("2. Distribuição por Categoria e Metas", sectionFont));
            PdfPTable catTable = new PdfPTable(4);
            catTable.setWidthPercentage(100);
            catTable.setSpacingBefore(6f);
            catTable.setSpacingAfter(14f);

            addHeaderCell(catTable, "Categoria", tableHeaderFont, new Color(15, 23, 42));
            addHeaderCell(catTable, "Gasto", tableHeaderFont, new Color(15, 23, 42));
            addHeaderCell(catTable, "Participação", tableHeaderFont, new Color(15, 23, 42));
            addHeaderCell(catTable, "Meta / Status", tableHeaderFont, new Color(15, 23, 42));

            if (categories.isEmpty()) {
                PdfPCell empty = new PdfPCell(new Phrase("Nenhuma despesa registrada no período.", cellFont));
                empty.setColspan(4);
                empty.setPadding(8f);
                catTable.addCell(empty);
            } else {
                for (CategoryExpenseDto cat : categories) {
                    BudgetStatusDto budget = budgetStatuses.stream()
                            .filter(b -> b.goal().getCategory() == cat.category())
                            .findFirst().orElse(null);
                    String statusLabel = budget == null ? "Sem teto"
                            : financeService.formatCurrency(budget.goal().getMonthlyLimit(), false)
                            + " (" + budget.percentage() + "%)";
                    addBodyCell(catTable, cat.label(), cellFont);
                    addBodyCell(catTable, financeService.formatCurrency(cat.total(), false), cellFont);
                    addBodyCell(catTable, cat.percentage() + "%", cellFont);
                    addBodyCell(catTable, statusLabel, cellFont);
                }
            }
            document.add(catTable);

            // 3. Cards
            if (!cards.isEmpty()) {
                document.add(new Paragraph("3. Cartões de Crédito", sectionFont));
                PdfPTable cardTable = new PdfPTable(4);
                cardTable.setWidthPercentage(100);
                cardTable.setSpacingBefore(6f);
                cardTable.setSpacingAfter(14f);

                addHeaderCell(cardTable, "Cartão", tableHeaderFont, new Color(99, 102, 241));
                addHeaderCell(cardTable, "Bandeira", tableHeaderFont, new Color(99, 102, 241));
                addHeaderCell(cardTable, "Fatura Atual", tableHeaderFont, new Color(99, 102, 241));
                addHeaderCell(cardTable, "Limite Disponível", tableHeaderFont, new Color(99, 102, 241));

                for (CreditCard card : cards) {
                    addBodyCell(cardTable, card.getName() + " (*" + card.getLastFourDigits() + ")", cellFont);
                    addBodyCell(cardTable, card.getBrand(), cellFont);
                    addBodyCell(cardTable, financeService.formatCurrency(card.getCurrentInvoice(), false), cellFont);
                    addBodyCell(cardTable, financeService.formatCurrency(card.getAvailableLimit(), false), cellFont);
                }
                document.add(cardTable);
            }

            // 4. Transactions
            document.add(new Paragraph("4. Extrato Analítico de Lançamentos", sectionFont));
            PdfPTable txTable = new PdfPTable(4);
            txTable.setWidthPercentage(100);
            txTable.setSpacingBefore(6f);

            addHeaderCell(txTable, "Data", tableHeaderFont, new Color(15, 23, 42));
            addHeaderCell(txTable, "Descrição", tableHeaderFont, new Color(15, 23, 42));
            addHeaderCell(txTable, "Categoria", tableHeaderFont, new Color(15, 23, 42));
            addHeaderCell(txTable, "Valor", tableHeaderFont, new Color(15, 23, 42));

            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            if (transactions.isEmpty()) {
                PdfPCell empty = new PdfPCell(new Phrase("Nenhum lançamento encontrado neste mês.", cellFont));
                empty.setColspan(4);
                empty.setPadding(8f);
                txTable.addCell(empty);
            } else {
                for (Transaction tx : transactions) {
                    addBodyCell(txTable, tx.getDate().format(fmt), cellFont);
                    addBodyCell(txTable, tx.getDescription(), cellFont);
                    addBodyCell(txTable, tx.getCategory().getLabel(), cellFont);
                    String sign = tx.getType() == TransactionType.INCOME ? "+ " : "- ";
                    addBodyCell(txTable, sign + financeService.formatCurrency(tx.getAmount(), false), cellFont);
                }
            }
            document.add(txTable);

            Paragraph footer = new Paragraph(
                    "Meu Dinheiro Mobile · Documento emitido em Spring Boot / Java com conformidade Open Finance.",
                    new Font(Font.HELVETICA, 8, Font.ITALIC, new Color(100, 116, 139))
            );
            footer.setSpacingBefore(18f);
            document.add(footer);

            document.close();
        } catch (Exception e) {
            throw new RuntimeException("Erro ao gerar relatório PDF", e);
        }

        return out.toByteArray();
    }

    private void addHeaderCell(PdfPTable table, String text, Font font, Color bg) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(bg);
        cell.setPadding(7f);
        cell.setBorderColor(new Color(226, 232, 240));
        table.addCell(cell);
    }

    private void addBodyCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(6f);
        cell.setBorderColor(new Color(226, 232, 240));
        table.addCell(cell);
    }
}

package com.smartspend.services;

import com.smartspend.SmartSpendApp;
import com.smartspend.models.Budget;
import com.smartspend.models.Category;
import com.smartspend.models.Expense;
import com.smartspend.models.Income;
import com.smartspend.models.Transaction;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Generates a comprehensive financial summary report.
 */
public class ReportGenerator {

    private final FileManager fileManager;

    public ReportGenerator(FileManager fileManager) {
        this.fileManager = fileManager;
    }

    /**
     * Generates a text-based financial summary for the current month.
     * @return The formatted report string.
     * @throws IOException If file loading fails.
     */
    public String generateSummaryReport() throws IOException {
        LocalDate today = LocalDate.now();
        int currentMonth = today.getMonthValue();

        List<Transaction> allTransactions = fileManager.loadAllTransactions(SmartSpendApp.TRANSACTIONS_FILE);
        Map<Category, Budget> allBudgets = fileManager.loadAllBudgets(SmartSpendApp.BUDGETS_FILE);

        // Filter transactions for the current month
        List<Transaction> monthlyTransactions = allTransactions.stream()
                .filter(t -> t.getDate().getMonthValue() == currentMonth)
                .collect(Collectors.toList());

        // Calculate Totals
        double totalIncome = monthlyTransactions.stream()
                .filter(t -> t instanceof Income)
                .mapToDouble(Transaction::getAmount)
                .sum();

        double totalExpense = monthlyTransactions.stream()
                .filter(t -> t instanceof Expense)
                .mapToDouble(Transaction::getAmount)
                .sum();

        double netSavings = totalIncome - totalExpense;

        // Group expenses by category
        Map<Category, Double> expensesByCategory = monthlyTransactions.stream()
                .filter(t -> t instanceof Expense)
                .collect(Collectors.groupingBy(
                        Transaction::getCategory,
                        Collectors.summingDouble(Transaction::getAmount)
                ));

        // Build the Report String
        StringBuilder report = new StringBuilder();
        DateTimeFormatter monthYearFormat = DateTimeFormatter.ofPattern("MMMM yyyy");

        report.append("==================================================\n");
        report.append("         SMARTSPEND FINANCIAL SUMMARY\n");
        report.append("         Period: ").append(today.format(monthYearFormat)).append("\n");
        report.append("==================================================\n\n");

        // 1. Overall Summary
        report.append("--- OVERALL SUMMARY ---\n");
        report.append(String.format("Total Income:       $%.2f\n", totalIncome));
        report.append(String.format("Total Expenses:     $%.2f\n", totalExpense));
        report.append("------------------------------\n");
        report.append(String.format("Net Savings:        $%.2f\n", netSavings));
        report.append("==================================================\n\n");

        // 2. Budget vs. Actual
        report.append("--- BUDGET VS. ACTUAL (EXPENSE CATEGORIES) ---\n");
        for (Category cat : Category.values()) {
            if (cat.ordinal() < Category.SALARY.ordinal()) { // Only expense categories
                Budget budget = allBudgets.getOrDefault(cat, new Budget(cat, 0.0));
                double actualExpense = expensesByCategory.getOrDefault(cat, 0.0);
                double budgetLimit = budget.getAmount();

                String status = "";
                if (budgetLimit > 0) {
                    if (actualExpense > budgetLimit) {
                        status = String.format("!!! OVER BUDGET by $%.2f", actualExpense - budgetLimit);
                    } else if (actualExpense > budgetLimit * 0.8) {
                        status = "WARNING: Near Budget Limit";
                    } else {
                        status = "OK";
                    }
                }

                report.append(String.format("%-15s | Budget: $%-8.2f | Actual: $%-8.2f | %s\n",
                        cat.name(), budgetLimit, actualExpense, status));
            }
        }
        report.append("==================================================\n");

        return report.toString();
    }
}

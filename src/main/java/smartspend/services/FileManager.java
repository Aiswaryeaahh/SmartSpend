package com.smartspend.services;

import com.smartspend.models.*;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Handles reading from and writing to local CSV files for persistence.
 */
public class FileManager {

    // --- Transaction Methods ---

    /**
     * Loads all transactions from the specified CSV file.
     * @param filepath The path to the transactions CSV file.
     * @return A list of all Transaction objects.
     * @throws IOException If the file cannot be read.
     */
    public List<Transaction> loadAllTransactions(String filepath) throws IOException {
        File file = new File(filepath);
        List<Transaction> transactions = new ArrayList<>();

        if (!file.exists()) {
            return transactions; // Return empty list if file doesn't exist yet
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                try {
                    Transaction t = parseTransactionCsv(line);
                    if (t != null) {
                        transactions.add(t);
                    }
                } catch (IllegalArgumentException e) {
                    System.err.println("Skipping malformed transaction line: " + line + ". Error: " + e.getMessage());
                }
            }
        }
        return transactions;
    }

    /**
     * Saves a single transaction to the specified CSV file, appending it.
     * @param transaction The transaction to save.
     * @param filepath The path to the transactions CSV file.
     * @throws IOException If the file cannot be written.
     */
    public void saveTransaction(Transaction transaction, String filepath) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filepath, true))) {
            pw.println(transaction.toCsv());
        }
    }

    /**
     * Parses a single CSV line into a Transaction object.
     * CSV Format: TYPE,Date,Amount,Category,Description
     */
    private Transaction parseTransactionCsv(String csvLine) {
        // Use a simple split but handle descriptions carefully (they might contain commas or quotes)
        String[] parts = csvLine.split(",", 5);
        if (parts.length < 5) {
            throw new IllegalArgumentException("Not enough fields in CSV line.");
        }

        String type = parts[0];
        LocalDate date = LocalDate.parse(parts[1]);
        double amount = Double.parseDouble(parts[2]);
        Category category = Category.valueOf(parts[3]);
        String description = parts[4].replaceAll("^\"|\"$", "").replace("\"\"", "\""); // Remove surrounding quotes and unescape

        if (type.equalsIgnoreCase("EXPENSE")) {
            return new Expense(date, amount, category, description);
        } else if (type.equalsIgnoreCase("INCOME")) {
            return new Income(date, amount, category, description);
        } else {
            throw new IllegalArgumentException("Unknown transaction type: " + type);
        }
    }

    // --- Budget Methods ---

    /**
     * Loads all budgets from the specified CSV file. Budgets are stored as a map
     * where the key is the Category (or null for ALL) and the value is the Budget object.
     * @param filepath The path to the budgets CSV file.
     * @return A map of Category to Budget.
     * @throws IOException If the file cannot be read.
     */
    public Map<Category, Budget> loadAllBudgets(String filepath) throws IOException {
        File file = new File(filepath);
        Map<Category, Budget> budgets = new HashMap<>();

        if (!file.exists()) {
            return budgets;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                try {
                    Budget budget = Budget.fromCsv(line);
                    budgets.put(budget.getCategory(), budget);
                } catch (IllegalArgumentException e) {
                    System.err.println("Skipping malformed budget line: " + line + ". Error: " + e.getMessage());
                }
            }
        }
        return budgets;
    }

    /**
     * Saves a new budget or updates an existing one. It rewrites the entire budget file.
     * @param category The category for the budget (null for overall budget).
     * @param amount The budget amount.
     * @param filepath The path to the budgets CSV file.
     * @throws IOException If the file cannot be written.
     */
    public void saveBudget(Category category, double amount, String filepath) throws IOException {
        Map<Category, Budget> existingBudgets = loadAllBudgets(filepath);

        // Update the map with the new/updated budget
        Budget newBudget = new Budget(category, amount);
        existingBudgets.put(category, newBudget);

        // Rewrite all budgets to the file
        try (PrintWriter pw = new PrintWriter(new FileWriter(filepath, false))) { // false = overwrite
            for (Budget budget : existingBudgets.values()) {
                pw.println(budget.toCsv());
            }
        }
    }
}

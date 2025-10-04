package com.smartspend.models;

import java.time.LocalDate;

/**
 * Represents an expense transaction.
 */
public class Expense extends Transaction {

    public Expense(LocalDate date, double amount, Category category, String description) {
        super(date, amount, category, description);
    }

    /**
     * Type is "EXPENSE"
     * CSV Format: EXPENSE,Date,Amount,Category,Description
     */
    @Override
    public String toCsv() {
        return String.format("EXPENSE,%s,%.2f,%s,\"%s\"",
                date, amount, category.name(), description.replace("\"", "\"\""));
    }
}

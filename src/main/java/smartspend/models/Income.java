package com.smartspend.models;

import java.time.LocalDate;

/**
 * Represents an income transaction.
 */
public class Income extends Transaction {

    public Income(LocalDate date, double amount, Category category, String description) {
        super(date, amount, category, description);
    }

    /**
     * Type is "INCOME"
     * CSV Format: INCOME,Date,Amount,Category,Description
     */
    @Override
    public String toCsv() {
        return String.format("INCOME,%s,%.2f,%s,\"%s\"",
                date, amount, category.name(), description.replace("\"", "\"\""));
    }
}
package com.smartspend.models;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Abstract base class for all financial transactions (Income and Expense).
 */
public abstract class Transaction implements Serializable {
    protected final LocalDate date;
    protected final double amount;
    protected final Category category;
    protected final String description;

    // CSV format: Date,Amount,Category,Description
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_DATE;

    public Transaction(LocalDate date, double amount, Category category, String description) {
        this.date = date;
        this.amount = Math.abs(amount); // Always store as positive, type indicates direction
        this.category = category;
        this.description = description;
    }

    public LocalDate getDate() {
        return date;
    }

    public double getAmount() {
        return amount;
    }

    public Category getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Converts the transaction data into a CSV format string.
     * Subclasses must implement to include their type.
     * @return CSV line
     */
    public abstract String toCsv();

    /**
     * Returns a string representation for display.
     */
    @Override
    public String toString() {
        return String.format("%s | %.2f | %s | %s",
                date.format(DATE_FORMATTER), amount, category, description);
    }
}

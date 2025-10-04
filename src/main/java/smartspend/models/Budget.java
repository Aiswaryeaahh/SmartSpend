package com.smartspend.models;

import java.io.Serializable;

/**
 * Represents a monthly budget set for a specific category.
 */
public class Budget implements Serializable {
    // Null category means "All Categories" or Total Budget
    private final Category category;
    private final double amount;

    public Budget(Category category, double amount) {
        this.category = category;
        this.amount = amount;
    }

    public Category getCategory() {
        return category;
    }

    public double getAmount() {
        return amount;
    }

    /**
     * CSV Format: CategoryName,Amount
     */
    public String toCsv() {
        String catName = (category != null) ? category.name() : "ALL";
        return String.format("%s,%.2f", catName, amount);
    }

    /**
     * Parses a CSV line back into a Budget object.
     */
    public static Budget fromCsv(String csvLine) {
        String[] parts = csvLine.split(",", 2);
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid Budget CSV format.");
        }
        String catName = parts[0];
        double amount = Double.parseDouble(parts[1]);

        Category category = null;
        if (!catName.equals("ALL")) {
            category = Category.valueOf(catName);
        }

        return new Budget(category, amount);
    }
}

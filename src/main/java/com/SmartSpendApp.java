package com.smartspend;

import com.smartspend.gui.MainFrame;
import javax.swing.SwingUtilities;

/**
 * Main entry point for the SmartSpend Expense Tracker application.
 * Initializes the GUI.
 */
public class SmartSpendApp {

    // Global constant for data file paths
    public static final String TRANSACTIONS_FILE = "smartspend_transactions.csv";
    public static final String BUDGETS_FILE = "smartspend_budgets.csv";

    public static void main(String[] args) {
        // Use SwingUtilities.invokeLater to ensure thread safety when starting the GUI
        SwingUtilities.invokeLater(() -> {
            new MainFrame("SmartSpend: Student Expense Tracker").setVisible(true);
        });
        System.out.println("SmartSpend application started.");
    }
}
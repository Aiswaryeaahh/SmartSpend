package com.smartspend.gui;

import com.smartspend.SmartSpendApp;
import com.smartspend.models.Category;
import com.smartspend.models.Expense;
import com.smartspend.models.Income;
import com.smartspend.models.Transaction;
import com.smartspend.services.EmailSender;
import com.smartspend.services.FileManager;
import com.smartspend.services.ReportGenerator;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 * The main application window containing the tabs for functionality.
 */
public class MainFrame extends JFrame {

    private final FileManager fileManager = new FileManager();
    private final ReportGenerator reportGenerator = new ReportGenerator(fileManager);

    private JPanel transactionPanel;
    private JPanel budgetPanel;
    private JTextArea reportArea;
    private JTextField budgetAmountField;
    private JComboBox<String> budgetCategoryChooser;
    private JLabel budgetStatusLabel;

    // --- Constructor ---
    public MainFrame(String title) {
        super(title);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        initComponents();
        loadInitialData();
    }

    private void loadInitialData() {
        // Initial data loading can be placed here if needed, but the panels handle their own loading.
    }

    private void initComponents() {
        JTabbedPane tabbedPane = new JTabbedPane();

        // 1. Transaction Tab
        transactionPanel = createTransactionPanel();
        tabbedPane.addTab("Record Transaction", transactionPanel);

        // 2. Budget Tab
        budgetPanel = createBudgetPanel();
        tabbedPane.addTab("Set Monthly Budget", budgetPanel);

        // 3. Report Tab
        JPanel reportPanel = createReportPanel();
        tabbedPane.addTab("View & Send Report", reportPanel);

        add(tabbedPane);
    }

    // --- Panel Creation Methods ---

    private JPanel createTransactionPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Form fields
        JTextField amountField = new JTextField(15);
        JComboBox<Category> categoryChooser = new JComboBox<>(Category.values());
        JTextArea descriptionArea = new JTextArea(3, 15);
        JComboBox<String> typeChooser = new JComboBox<>(new String[]{"Expense", "Income"});

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.add(new JLabel("Type:"));
        formPanel.add(typeChooser);
        formPanel.add(new JLabel("Amount ($):"));
        formPanel.add(amountField);
        formPanel.add(new JLabel("Category:"));
        formPanel.add(categoryChooser);
        formPanel.add(new JLabel("Description:"));
        formPanel.add(new JScrollPane(descriptionArea));

        JButton recordButton = new JButton("Record Transaction");
        recordButton.addActionListener(e -> {
            try {
                double amount = Double.parseDouble(amountField.getText());
                Category category = (Category) categoryChooser.getSelectedItem();
                String type = (String) typeChooser.getSelectedItem();
                String description = descriptionArea.getText().trim();
                LocalDate date = LocalDate.now();

                Transaction transaction;
                if (type.equals("Expense")) {
                    transaction = new Expense(date, amount, category, description);
                } else {
                    transaction = new Income(date, amount, category, description);
                }

                fileManager.saveTransaction(transaction, SmartSpendApp.TRANSACTIONS_FILE);
                JOptionPane.showMessageDialog(this, "Transaction recorded successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);

                // Clear fields
                amountField.setText("");
                descriptionArea.setText("");

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid amount entered.", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Failed to save transaction: " + ex.getMessage(), "File Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(recordButton, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createBudgetPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 1. Budget Setting Form
        budgetAmountField = new JTextField(15);
        budgetCategoryChooser = new JComboBox<>(new String[]{"All Categories"});
        for (Category cat : Category.values()) {
            budgetCategoryChooser.addItem(cat.toString());
        }

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.add(new JLabel("Category:"));
        formPanel.add(budgetCategoryChooser);
        formPanel.add(new JLabel("Monthly Budget Amount ($):"));
        formPanel.add(budgetAmountField);

        JButton setBudgetButton = new JButton("Set/Update Budget");
        setBudgetButton.addActionListener(e -> setBudget());

        budgetStatusLabel = new JLabel("Current Budget Status: Loading...");
        budgetStatusLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.add(formPanel, BorderLayout.NORTH);
        northPanel.add(setBudgetButton, BorderLayout.CENTER);
        northPanel.add(budgetStatusLabel, BorderLayout.SOUTH);

        panel.add(northPanel, BorderLayout.NORTH);

        updateBudgetStatusLabel();

        return panel;
    }

    private void updateBudgetStatusLabel() {
        try {
            double totalBudget = fileManager.loadAllBudgets(SmartSpendApp.BUDGETS_FILE).values().stream().mapToDouble(b -> b.getAmount()).sum();
            List<Transaction> transactions = fileManager.loadAllTransactions(SmartSpendApp.TRANSACTIONS_FILE);
            double totalExpense = transactions.stream()
                    .filter(t -> t instanceof Expense)
                    .mapToDouble(Transaction::getAmount)
                    .sum();

            String status = String.format("<html>Total Monthly Budget: $%.2f<br>Total Expenses This Month: $%.2f</html>", totalBudget, totalExpense);
            budgetStatusLabel.setText(status);

        } catch (IOException e) {
            budgetStatusLabel.setText("Current Budget Status: Error loading file.");
        }
    }

    private void setBudget() {
        try {
            double amount = Double.parseDouble(budgetAmountField.getText());
            String categoryName = (String) budgetCategoryChooser.getSelectedItem();

            Category category = null;
            if (!categoryName.equals("All Categories")) {
                category = Category.valueOf(categoryName);
            }

            fileManager.saveBudget(category, amount, SmartSpendApp.BUDGETS_FILE);
            JOptionPane.showMessageDialog(this, "Budget set successfully for " + categoryName + ".", "Success", JOptionPane.INFORMATION_MESSAGE);
            budgetAmountField.setText("");
            updateBudgetStatusLabel();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid amount entered.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to save budget: " + ex.getMessage(), "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createReportPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        reportArea = new JTextArea();
        reportArea.setEditable(false);
        panel.add(new JScrollPane(reportArea), BorderLayout.CENTER);

        JButton generateButton = new JButton("Generate Financial Summary");
        generateButton.addActionListener(e -> generateReport());

        JTextField emailField = new JTextField("student@example.com");
        emailField.setToolTipText("Enter recipient email address");
        JButton sendButton = new JButton("Send Report via Email");
        sendButton.addActionListener(e -> sendReport(emailField.getText()));

        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        buttonPanel.add(generateButton);
        buttonPanel.add(emailField);
        buttonPanel.add(sendButton);

        panel.add(buttonPanel, BorderLayout.NORTH);

        return panel;
    }

    private void generateReport() {
        try {
            String report = reportGenerator.generateSummaryReport();
            reportArea.setText(report);
            JOptionPane.showMessageDialog(this, "Report generated successfully.", "Report", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            reportArea.setText("Error generating report: Could not load data files.");
            JOptionPane.showMessageDialog(this, "Failed to load data for report.", "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void sendReport(String recipientEmail) {
        if (reportArea.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please generate a report first.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (recipientEmail == null || recipientEmail.trim().isEmpty() || !recipientEmail.contains("@")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            String subject = "SmartSpend Financial Summary - " + LocalDate.now();
            EmailSender.sendEmail(recipientEmail, subject, reportArea.getText());
            JOptionPane.showMessageDialog(this, "Email initiated! Check the console for JavaMail configuration instructions.", "Email Status", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Email sending failed. See console for details.", "Email Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}


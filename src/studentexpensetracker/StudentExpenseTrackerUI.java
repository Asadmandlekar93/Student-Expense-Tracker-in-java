package studentexpensetracker;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.IOException;
import java.text.NumberFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class StudentExpenseTrackerUI extends JFrame {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final String[] CATEGORIES = {"Food", "Travel", "Books", "Subscriptions", "Entertainment", "Other"};
    private static final Color BACKGROUND = new Color(245, 247, 250);
    private static final Color SURFACE = Color.WHITE;
    private static final Color PRIMARY = new Color(34, 102, 102);
    private static final Color PRIMARY_LIGHT = new Color(223, 238, 236);
    private static final Color BORDER = new Color(219, 226, 234);
    private static final Color TEXT_MUTED = new Color(103, 116, 135);
    private static final Color SUCCESS = new Color(35, 134, 89);
    private static final Color WARNING = new Color(196, 120, 36);
    private static final Color DANGER = new Color(176, 63, 63);

    private final ExpenseService expenseService;
    private final JSpinner dateSpinner = new JSpinner(new SpinnerDateModel());
    private final JComboBox<String> categoryBox = new JComboBox<>(CATEGORIES);
    private final JTextField amountField = new JTextField(12);
    private final JTextField descriptionField = new JTextField(18);
    private final JTextField budgetField = new JTextField(10);
    private final JComboBox<YearMonth> monthBox = new JComboBox<>();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Date", "Category", "Amount", "Description"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable expenseTable = new JTable(tableModel);
    private final DefaultTableModel categorySummaryModel = new DefaultTableModel(
            new Object[]{"Category", "Amount", "Share"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable categorySummaryTable = new JTable(categorySummaryModel);
    private final JLabel monthTitleLabel = new JLabel("Monthly Overview");
    private final JLabel totalValueLabel = new JLabel("INR 0.00");
    private final JLabel expenseCountValueLabel = new JLabel("0");
    private final JLabel topCategoryValueLabel = new JLabel("-");
    private final JLabel budgetStatusLabel = new JLabel("No budget set");
    private final JLabel remainingBudgetLabel = new JLabel("Remaining: INR 0.00");
    private final JProgressBar budgetProgressBar = new JProgressBar();
    private final JTextArea summaryNotesArea = new JTextArea(6, 24);

    public StudentExpenseTrackerUI(ExpenseService expenseService) {
        this.expenseService = expenseService;
        initializeFrame();
        initializeLayout();
        refreshData();
    }

    private void initializeFrame() {
        setTitle("Student Expense Tracker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1180, 720));
        setSize(1240, 760);
        setLocationRelativeTo(null);
    }

    private void initializeLayout() {
        JPanel content = new JPanel(new BorderLayout(16, 16));
        content.setBackground(BACKGROUND);
        content.setBorder(new EmptyBorder(18, 18, 18, 18));

        content.add(buildHeaderPanel(), BorderLayout.NORTH);
        content.add(buildBodyPanel(), BorderLayout.CENTER);

        setContentPane(content);
    }

    private JPanel buildHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(SURFACE);
        header.setBorder(createCardBorder());

        JLabel title = new JLabel("Student Expense Tracker");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));

        JLabel subtitle = new JLabel("Track spending, watch your budget, and review monthly patterns.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(TEXT_MUTED);

        JPanel textPanel = new JPanel();
        textPanel.setBackground(SURFACE);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.add(title);
        textPanel.add(Box.createVerticalStrut(4));
        textPanel.add(subtitle);

        header.add(textPanel, BorderLayout.WEST);
        header.add(buildQuickStatsPanel(), BorderLayout.EAST);
        return header;
    }

    private JPanel buildQuickStatsPanel() {
        JPanel stats = new JPanel(new GridLayout(1, 3, 12, 0));
        stats.setBackground(SURFACE);
        stats.add(createMetricCard("This Month", totalValueLabel));
        stats.add(createMetricCard("Entries", expenseCountValueLabel));
        stats.add(createMetricCard("Top Category", topCategoryValueLabel));
        return stats;
    }

    private JPanel createMetricCard(String title, JLabel valueLabel) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(PRIMARY_LIGHT);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 223, 220)),
                new EmptyBorder(12, 14, 12, 14)
        ));
        card.setPreferredSize(new Dimension(180, 78));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        titleLabel.setForeground(TEXT_MUTED);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        valueLabel.setForeground(PRIMARY);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(valueLabel);
        return card;
    }

    private JSplitPane buildBodyPanel() {
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildCenterPanel(), buildSummaryPanel());
        splitPane.setResizeWeight(0.66);
        splitPane.setBorder(null);
        splitPane.setDividerSize(10);
        return splitPane;
    }

    private JPanel buildCenterPanel() {
        JPanel centerPanel = new JPanel(new BorderLayout(16, 16));
        centerPanel.setBackground(BACKGROUND);
        centerPanel.add(buildFormPanel(), BorderLayout.NORTH);
        centerPanel.add(buildTablePanel(), BorderLayout.CENTER);
        return centerPanel;
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(SURFACE);
        panel.setBorder(createCardBorder());

        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "dd-MM-yyyy");
        dateSpinner.setEditor(dateEditor);
        dateSpinner.setValue(new Date());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        addLabeledField(panel, gbc, 0, 0, "Expense Date", dateSpinner);
        addLabeledField(panel, gbc, 1, 0, "Category", categoryBox);
        addLabeledField(panel, gbc, 2, 0, "Amount (INR)", amountField);
        addLabeledField(panel, gbc, 3, 0, "Description", descriptionField);
        addLabeledField(panel, gbc, 0, 2, "Monthly Budget", budgetField);

        JButton saveButton = new JButton("Add Expense");
        stylePrimaryButton(saveButton);
        saveButton.addActionListener(event -> saveExpense());

        JButton todayButton = new JButton("Today");
        styleSecondaryButton(todayButton);
        todayButton.addActionListener(event -> dateSpinner.setValue(new Date()));

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actionPanel.setBackground(SURFACE);
        actionPanel.add(saveButton);
        actionPanel.add(todayButton);

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.gridwidth = 3;
        panel.add(actionPanel, gbc);
        return panel;
    }

    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(SURFACE);
        panel.setBorder(createCardBorder());

        JLabel title = new JLabel("Recorded Expenses");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));

        JLabel hint = new JLabel("Latest entries appear first.");
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        hint.setForeground(TEXT_MUTED);

        JPanel top = new JPanel();
        top.setBackground(SURFACE);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(title);
        top.add(Box.createVerticalStrut(2));
        top.add(hint);

        styleDataTable(expenseTable);
        JScrollPane scrollPane = new JScrollPane(expenseTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER));

        panel.add(top, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildSummaryPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(SURFACE);
        panel.setBorder(createCardBorder());
        panel.setPreferredSize(new Dimension(360, 0));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(SURFACE);
        monthTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JPanel monthControl = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        monthControl.setBackground(SURFACE);
        monthBox.addActionListener(event -> refreshSummary());
        JButton refreshButton = new JButton("Refresh");
        styleSecondaryButton(refreshButton);
        refreshButton.addActionListener(event -> refreshSummary());
        monthControl.add(new JLabel("Month"));
        monthControl.add(monthBox);
        monthControl.add(refreshButton);

        header.add(monthTitleLabel, BorderLayout.NORTH);
        header.add(monthControl, BorderLayout.SOUTH);

        JPanel body = new JPanel();
        body.setBackground(SURFACE);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.add(buildBudgetPanel());
        body.add(Box.createVerticalStrut(12));
        body.add(buildCategorySummaryPanel());
        body.add(Box.createVerticalStrut(12));
        body.add(buildNotesPanel());

        panel.add(header, BorderLayout.NORTH);
        panel.add(body, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildBudgetPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(PRIMARY_LIGHT);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 223, 220)),
                new EmptyBorder(14, 14, 14, 14)
        ));

        JLabel title = new JLabel("Budget Snapshot");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(PRIMARY);

        budgetStatusLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        remainingBudgetLabel.setForeground(TEXT_MUTED);

        budgetProgressBar.setStringPainted(true);
        budgetProgressBar.setForeground(SUCCESS);
        budgetProgressBar.setBackground(Color.WHITE);

        JPanel textPanel = new JPanel();
        textPanel.setBackground(PRIMARY_LIGHT);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.add(title);
        textPanel.add(Box.createVerticalStrut(8));
        textPanel.add(budgetStatusLabel);
        textPanel.add(Box.createVerticalStrut(4));
        textPanel.add(remainingBudgetLabel);

        panel.add(textPanel, BorderLayout.NORTH);
        panel.add(budgetProgressBar, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildCategorySummaryPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(SURFACE);

        JLabel title = new JLabel("Category Breakdown");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));

        styleDataTable(categorySummaryTable);
        JScrollPane scrollPane = new JScrollPane(categorySummaryTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER));
        scrollPane.setPreferredSize(new Dimension(320, 210));

        panel.add(title, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildNotesPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(SURFACE);

        JLabel title = new JLabel("Monthly Insight");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));

        summaryNotesArea.setEditable(false);
        summaryNotesArea.setLineWrap(true);
        summaryNotesArea.setWrapStyleWord(true);
        summaryNotesArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        summaryNotesArea.setBackground(new Color(250, 251, 252));
        summaryNotesArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(10, 10, 10, 10)
        ));

        panel.add(title, BorderLayout.NORTH);
        panel.add(summaryNotesArea, BorderLayout.CENTER);
        return panel;
    }

    private void addLabeledField(JPanel panel, GridBagConstraints gbc, int column, int row, String labelText, JComponent field) {
        gbc.gridx = column;
        gbc.gridy = row;
        gbc.weightx = 0;

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(label, gbc);

        gbc.gridy = row + 1;
        gbc.weightx = 1;
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(field, gbc);
    }

    private void styleDataTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.setFillsViewportHeight(true);
        table.setGridColor(BORDER);
        table.setShowVerticalLines(false);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(238, 242, 247));
        table.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer amountRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(column == 1 ? SwingConstants.LEFT : SwingConstants.RIGHT);
                return component;
            }
        };

        if (table.getColumnCount() > 2) {
            table.getColumnModel().getColumn(2).setCellRenderer(amountRenderer);
        }
    }

    private void stylePrimaryButton(JButton button) {
        button.setBackground(PRIMARY);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
    }

    private void styleSecondaryButton(JButton button) {
        button.setBackground(new Color(240, 244, 248));
        button.setForeground(PRIMARY);
        button.setFocusPainted(false);
    }

    private javax.swing.border.Border createCardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(16, 16, 16, 16)
        );
    }

    private void saveExpense() {
        try {
            LocalDate date = Instant.ofEpochMilli(((Date) dateSpinner.getValue()).getTime())
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();
            String category = String.valueOf(categoryBox.getSelectedItem());
            double amount = Double.parseDouble(amountField.getText().trim());
            String description = descriptionField.getText().trim();

            if (amount <= 0) {
                throw new IllegalArgumentException("Amount must be greater than 0.");
            }
            if (description.isBlank()) {
                throw new IllegalArgumentException("Description is required.");
            }

            expenseService.saveExpense(new Expense(date, category, amount, description));
            amountField.setText("");
            descriptionField.setText("");
            dateSpinner.setValue(new Date());
            refreshData();
            JOptionPane.showMessageDialog(this, "Expense saved successfully.");
        } catch (NumberFormatException ex) {
            showError("Enter a valid numeric amount.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        } catch (IOException ex) {
            showError("Unable to save expense: " + ex.getMessage());
        }
    }

    private void refreshData() {
        try {
            List<Expense> expenses = expenseService.getAllExpenses();
            reloadTable(expenses);
            reloadMonths(expenses);
            refreshSummary();
        } catch (IOException ex) {
            showError("Unable to load expenses: " + ex.getMessage());
        }
    }

    private void reloadTable(List<Expense> expenses) {
        tableModel.setRowCount(0);
        for (Expense expense : expenses) {
            tableModel.addRow(new Object[]{
                    expense.getDate().format(DATE_FORMAT),
                    expense.getCategory(),
                    formatCurrency(expense.getAmount()),
                    expense.getDescription()
            });
        }
    }

    private void reloadMonths(List<Expense> expenses) {
        DefaultComboBoxModel<YearMonth> model = new DefaultComboBoxModel<>();
        YearMonth currentMonth = YearMonth.now();
        model.addElement(currentMonth);

        for (Expense expense : expenses) {
            YearMonth month = YearMonth.from(expense.getDate());
            if (!containsMonth(model, month)) {
                model.addElement(month);
            }
        }

        monthBox.setModel(model);
        monthBox.setRenderer(new MonthCellRenderer());
        monthBox.setSelectedItem(currentMonth);
    }

    private boolean containsMonth(DefaultComboBoxModel<YearMonth> model, YearMonth target) {
        for (int index = 0; index < model.getSize(); index++) {
            if (target.equals(model.getElementAt(index))) {
                return true;
            }
        }
        return false;
    }

    private void refreshSummary() {
        YearMonth selectedMonth = (YearMonth) monthBox.getSelectedItem();
        if (selectedMonth == null) {
            return;
        }

        try {
            List<Expense> monthlyExpenses = expenseService.getExpensesForMonth(selectedMonth);
            Map<String, Double> totals = expenseService.getMonthlyCategoryTotals(selectedMonth);
            double overallTotal = expenseService.getMonthlyTotal(selectedMonth);

            updateHeaderMetrics(selectedMonth, monthlyExpenses, totals, overallTotal);
            updateCategorySummary(totals, overallTotal);
            updateBudgetSummary(overallTotal);
            updateInsightNotes(selectedMonth, monthlyExpenses, totals, overallTotal);
        } catch (NumberFormatException ex) {
            budgetStatusLabel.setText("Invalid budget input");
            budgetStatusLabel.setForeground(DANGER);
            remainingBudgetLabel.setText("Enter numbers only in Monthly Budget.");
            budgetProgressBar.setValue(0);
            budgetProgressBar.setString("Budget unavailable");
        } catch (IOException ex) {
            showError("Unable to build summary: " + ex.getMessage());
        }
    }

    private void updateHeaderMetrics(YearMonth selectedMonth, List<Expense> monthlyExpenses,
                                     Map<String, Double> totals, double overallTotal) {
        monthTitleLabel.setText("%s %d Overview".formatted(
                selectedMonth.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH),
                selectedMonth.getYear()
        ));
        totalValueLabel.setText(formatCurrency(overallTotal));
        expenseCountValueLabel.setText(String.valueOf(monthlyExpenses.size()));
        topCategoryValueLabel.setText(totals.isEmpty() ? "-" : totals.entrySet().iterator().next().getKey());
    }

    private void updateCategorySummary(Map<String, Double> totals, double overallTotal) {
        categorySummaryModel.setRowCount(0);
        if (totals.isEmpty()) {
            categorySummaryModel.addRow(new Object[]{"No expenses", "-", "-"});
            return;
        }

        for (Map.Entry<String, Double> entry : totals.entrySet()) {
            double share = overallTotal == 0 ? 0 : (entry.getValue() / overallTotal) * 100;
            categorySummaryModel.addRow(new Object[]{
                    entry.getKey(),
                    formatCurrency(entry.getValue()),
                    String.format("%.1f%%", share)
            });
        }
    }

    private void updateBudgetSummary(double overallTotal) {
        String budgetText = budgetField.getText().trim();
        if (budgetText.isBlank()) {
            budgetStatusLabel.setText("No budget set");
            budgetStatusLabel.setForeground(TEXT_MUTED);
            remainingBudgetLabel.setText("Add a monthly budget to track spending pace.");
            budgetProgressBar.setMaximum(100);
            budgetProgressBar.setValue(0);
            budgetProgressBar.setForeground(SUCCESS);
            budgetProgressBar.setString("Budget not set");
            return;
        }

        double budget = Double.parseDouble(budgetText);
        if (budget <= 0) {
            throw new NumberFormatException("Budget must be positive.");
        }

        double remaining = budget - overallTotal;
        int progress = (int) Math.min(100, Math.round((overallTotal / budget) * 100));
        budgetProgressBar.setMaximum(100);
        budgetProgressBar.setValue(progress);
        budgetProgressBar.setString(progress + "% used");

        if (remaining >= 0) {
            budgetStatusLabel.setText("On track");
            budgetStatusLabel.setForeground(SUCCESS);
            remainingBudgetLabel.setText("Remaining: " + formatCurrency(remaining) + " of " + formatCurrency(budget));
            budgetProgressBar.setForeground(progress >= 85 ? WARNING : SUCCESS);
        } else {
            budgetStatusLabel.setText("Budget exceeded");
            budgetStatusLabel.setForeground(DANGER);
            remainingBudgetLabel.setText("Over by " + formatCurrency(Math.abs(remaining)) + " from " + formatCurrency(budget));
            budgetProgressBar.setForeground(DANGER);
            budgetProgressBar.setValue(100);
            budgetProgressBar.setString("Limit crossed");
        }
    }

    private void updateInsightNotes(YearMonth selectedMonth, List<Expense> monthlyExpenses,
                                    Map<String, Double> totals, double overallTotal) {
        if (monthlyExpenses.isEmpty()) {
            summaryNotesArea.setText("No expenses have been recorded for %s yet. Add an entry to start seeing patterns."
                    .formatted(selectedMonth.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH)));
            return;
        }

        String topCategory = totals.isEmpty() ? "-" : totals.entrySet().iterator().next().getKey();
        double topAmount = totals.isEmpty() ? 0 : totals.entrySet().iterator().next().getValue();
        double averageSpend = overallTotal / monthlyExpenses.size();

        String note = """
                You logged %d expense entries this month for a total of %s.

                Highest spending is in %s at %s. Your average entry size is %s.

                Use the category breakdown to spot where small repeated purchases are building up.
                """.formatted(
                monthlyExpenses.size(),
                formatCurrency(overallTotal),
                topCategory,
                formatCurrency(topAmount),
                formatCurrency(averageSpend)
        );
        summaryNotesArea.setText(note);
    }

    private String formatCurrency(double amount) {
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.of("en", "IN"));
        return format.format(amount).replace("\u20B9", "INR ");
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Default look and feel is acceptable if the system one is unavailable.
            }

            ExpenseRepository repository = new ExpenseRepository(java.nio.file.Path.of("data", "expenses.csv"));
            ExpenseService service = new ExpenseService(repository);
            new StudentExpenseTrackerUI(service).setVisible(true);
        });
    }

    private static class MonthCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof YearMonth month) {
                label.setText("%s %d".formatted(
                        month.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH),
                        month.getYear()
                ));
            }
            return label;
        }
    }
}

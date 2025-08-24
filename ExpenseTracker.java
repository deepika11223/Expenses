import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.LocalDate;

public class ExpenseTracker extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    private JTextField amountField;
    private JComboBox<String> categoryBox;
    private JTextField noteField;
    private JLabel totalLabel;

    public ExpenseTracker() {
        setTitle("Expense Tracker");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Table model
        model = new DefaultTableModel(new String[]{"Date", "Category", "Amount", "Note"}, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Input panel
        JPanel inputPanel = new JPanel(new GridLayout(2, 4, 10, 10));
        amountField = new JTextField();
        categoryBox = new JComboBox<>(new String[]{"Food", "Travel", "Shopping", "Bills", "Other"});
        noteField = new JTextField();

        inputPanel.add(new JLabel("Amount:"));
        inputPanel.add(amountField);
        inputPanel.add(new JLabel("Category:"));
        inputPanel.add(categoryBox);
        inputPanel.add(new JLabel("Note:"));
        inputPanel.add(noteField);

        JButton addBtn = new JButton("Add Expense");
        JButton exportBtn = new JButton("Export CSV");
        JButton reportBtn = new JButton("Monthly Report");

        inputPanel.add(addBtn);
        inputPanel.add(exportBtn);

        add(inputPanel, BorderLayout.NORTH);
        add(reportBtn, BorderLayout.SOUTH);

        // Total label
        totalLabel = new JLabel("Total: ₹0.00", SwingConstants.CENTER);
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        add(totalLabel, BorderLayout.WEST);

        // Action Listeners
        addBtn.addActionListener(e -> addExpense());
        exportBtn.addActionListener(e -> exportCSV());
        reportBtn.addActionListener(e -> showReport());

        setVisible(true);
    }

    private void addExpense() {
        try {
            double amount = Double.parseDouble(amountField.getText());
            String category = (String) categoryBox.getSelectedItem();
            String note = noteField.getText();
            String date = LocalDate.now().toString();

            model.addRow(new Object[]{date, category, amount, note});
            updateTotal();

            amountField.setText("");
            noteField.setText("");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid amount!");
        }
    }

    private void updateTotal() {
        double total = 0;
        for (int i = 0; i < model.getRowCount(); i++) {
            total += Double.parseDouble(model.getValueAt(i, 2).toString());
        }
        totalLabel.setText("Total: ₹" + total);
    }

    private void exportCSV() {
        try {
            FileWriter fw = new FileWriter("expenses.csv");
            for (int i = 0; i < model.getRowCount(); i++) {
                for (int j = 0; j < model.getColumnCount(); j++) {
                    fw.write(model.getValueAt(i, j).toString() + ",");
                }
                fw.write("\n");
            }
            fw.close();
            JOptionPane.showMessageDialog(this, "Data exported to expenses.csv");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error exporting file!");
        }
    }

    private void showReport() {
        double food = 0, travel = 0, shopping = 0, bills = 0, other = 0;

        for (int i = 0; i < model.getRowCount(); i++) {
            String category = model.getValueAt(i, 1).toString();
            double amount = Double.parseDouble(model.getValueAt(i, 2).toString());

            switch (category) {
                case "Food": food += amount; break;
                case "Travel": travel += amount; break;
                case "Shopping": shopping += amount; break;
                case "Bills": bills += amount; break;
                default: other += amount; break;
            }
        }

        String report = "📊 Monthly Expense Report\n\n" +
                "Food: ₹" + food + "\n" +
                "Travel: ₹" + travel + "\n" +
                "Shopping: ₹" + shopping + "\n" +
                "Bills: ₹" + bills + "\n" +
                "Other: ₹" + other + "\n";

        JOptionPane.showMessageDialog(this, report);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ExpenseTracker::new);
    }
}

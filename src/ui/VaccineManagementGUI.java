package ui;

import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.BoosterVaccine;
import model.RoutineVaccine;
import model.VaccineRecord;
import service.VaccineService;

public class VaccineManagementGUI extends JFrame {
    private JTextField txtChildId;
    private JTextField txtChildName;
    private JTextField txtVaccineName;
    private JTextField txtBirthDate;
    private JTextField txtOffset;
    private JTextField txtStatus;

    private JButton btnGenerate;
    private JButton btnAdd;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnSearch;
    private JButton btnReminder;
    private JButton btnSave;
    private JButton btnClear;

    private JTable vaccineTable;
    private DefaultTableModel tableModel;
    private VaccineService vaccineService;

    public VaccineManagementGUI() {
        vaccineService = new VaccineService();

        setTitle("Child Vaccine Schedule & Reminder System");
        setSize(1340, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));

        JLabel heading = new JLabel(
            "CHILD VACCINE SCHEDULE & REMINDER SYSTEM",
            SwingConstants.CENTER
        );
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        mainPanel.add(heading, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 12));
        formPanel.setBorder(BorderFactory.createTitledBorder("Child & Vaccine Information"));

        formPanel.add(new JLabel("Child ID:"));
        txtChildId = new JTextField();
        formPanel.add(txtChildId);

        formPanel.add(new JLabel("Child Name:"));
        txtChildName = new JTextField();
        formPanel.add(txtChildName);

        formPanel.add(new JLabel("Vaccine Name:"));
        txtVaccineName = new JTextField();
        formPanel.add(txtVaccineName);

        formPanel.add(new JLabel("Birth Date (YYYY-MM-DD):"));
        txtBirthDate = new JTextField("2025-12-13");
        formPanel.add(txtBirthDate);

        formPanel.add(new JLabel("Age Offset (Days / Months):"));
        txtOffset = new JTextField("42");
        formPanel.add(txtOffset);

        formPanel.add(new JLabel("Status (Pending / Completed):"));
        txtStatus = new JTextField("Pending");
        formPanel.add(txtStatus);

        String[] columns = {
            "Child ID",
            "Child Name",
            "Vaccine",
            "Category",
            "Due Date",
            "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        vaccineTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(vaccineTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Vaccine Schedule Records"));

        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 15, 15));
        centerPanel.add(formPanel);
        centerPanel.add(scrollPane);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 8, 8, 10));
        btnGenerate = new JButton("Generate EPI");
        btnAdd = new JButton("Add Vaccine");
        btnUpdate = new JButton("Update");
        btnDelete = new JButton("Delete");
        btnSearch = new JButton("Search");
        btnReminder = new JButton("Reminder");
        btnSave = new JButton("Save CSV");
        btnClear = new JButton("Clear");

        buttonPanel.add(btnGenerate);
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnSearch);
        buttonPanel.add(btnReminder);
        buttonPanel.add(btnSave);
        buttonPanel.add(btnClear);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        btnGenerate.addActionListener(e -> generateSchedule());
        btnAdd.addActionListener(e -> addVaccine());
        btnUpdate.addActionListener(e -> updateVaccine());
        btnDelete.addActionListener(e -> deleteVaccine());
        btnSearch.addActionListener(e -> searchByChildId());
        btnReminder.addActionListener(e -> showReminders());
        btnSave.addActionListener(e -> saveCsvManually());
        btnClear.addActionListener(e -> clearFields());

        vaccineTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedRow();
            }
        });

        refreshTable();
        setVisible(true);
    }

    private void saveCsvManually() {
        vaccineService.saveToFile();
        JOptionPane.showMessageDialog(
            this,
            "All records saved to vaccines.csv successfully!"
        );
    }

    private void searchByChildId() {
        String childId = txtChildId.getText().trim();
        if (childId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Child ID to search.");
            return;
        }

        tableModel.setRowCount(0);
        int matchCount = 0;

        for (VaccineRecord r : vaccineService.getAllRecords()) {
            if (r.getChildId().equalsIgnoreCase(childId)) {
                Object[] row = {
                    r.getChildId(),
                    r.getChildName(),
                    r.getVaccineName(),
                    r.getVaccineCategory(),
                    r.calculateDueDate().toString(),
                    r.getStatus()
                };
                tableModel.addRow(row);
                matchCount++;
            }
        }

        if (matchCount > 0) {
            JOptionPane.showMessageDialog(
                this,
                "Found " + matchCount + " vaccine record(s) for Child ID: " + childId
            );
        } else {
            refreshTable();
            JOptionPane.showMessageDialog(this, "No vaccine records found for Child ID: " + childId);
        }
    }

    private void showReminders() {
        String childId = txtChildId.getText().trim();
        LocalDate today = LocalDate.now();
        StringBuilder alerts = new StringBuilder();
        int alertCount = 0;

        for (VaccineRecord r : vaccineService.getAllRecords()) {
            boolean matchesChild = childId.isEmpty() || r.getChildId().equalsIgnoreCase(childId);
            if (!matchesChild || "Completed".equalsIgnoreCase(r.getStatus())) {
                continue;
            }

            LocalDate dueDate = r.calculateDueDate();
            long daysLeft = ChronoUnit.DAYS.between(today, dueDate);

            if (daysLeft < 0) {
                alerts.append("- [OVERDUE by ").append(Math.abs(daysLeft)).append(" day(s)] ")
                      .append(r.getChildName()).append(" (").append(r.getChildId()).append("): ")
                      .append(r.getVaccineName()).append(" (Due: ").append(dueDate).append(")\n");
                alertCount++;
            } else if (daysLeft <= 14) {
                alerts.append("- [DUE IN ").append(daysLeft).append(" day(s)] ")
                      .append(r.getChildName()).append(" (").append(r.getChildId()).append("): ")
                      .append(r.getVaccineName()).append(" (Due: ").append(dueDate).append(")\n");
                alertCount++;
            }
        }

        if (alertCount == 0) {
            JOptionPane.showMessageDialog(
                this,
                "No overdue or upcoming (within 14 days) pending vaccines found.",
                "Vaccine Reminder",
                JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            JOptionPane.showMessageDialog(
                this,
                alerts.toString(),
                "Vaccine Reminders (" + alertCount + ")",
                JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void generateSchedule() {
        String childId = txtChildId.getText().trim();
        String childName = txtChildName.getText().trim();
        String dobText = txtBirthDate.getText().trim();

        if (childId.isEmpty() || childName.isEmpty() || dobText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Child ID, Child Name, and Birth Date.");
            return;
        }

        try {
            LocalDate dob = LocalDate.parse(dobText);
            int added = vaccineService.generateEpiSchedule(childId, childName, dob);
            refreshTable();
            JOptionPane.showMessageDialog(this, added + " EPI schedule rows generated and saved to CSV!");
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Birth Date must be in YYYY-MM-DD format.");
        }
    }

    private void addVaccine() {
        if (!validateFields()) {
            return;
        }

        String childId = txtChildId.getText().trim();
        String childName = txtChildName.getText().trim();
        String vaccineName = txtVaccineName.getText().trim();
        LocalDate dob = LocalDate.parse(txtBirthDate.getText().trim());
        int offset = Integer.parseInt(txtOffset.getText().trim());
        String status = txtStatus.getText().trim();

        VaccineRecord record = (offset >= 270)
            ? new BoosterVaccine(childId, childName, vaccineName, dob, offset / 30, status)
            : new RoutineVaccine(childId, childName, vaccineName, dob, offset, status);

        if (vaccineService.addRecord(record)) {
            refreshTable();
            JOptionPane.showMessageDialog(this, "Vaccine record added and saved!");
            clearFields();
        } else {
            JOptionPane.showMessageDialog(this, "This vaccine is already listed for this Child ID!");
        }
    }

    private void updateVaccine() {
        String childId = txtChildId.getText().trim();
        String childName = txtChildName.getText().trim();
        String vaccineName = txtVaccineName.getText().trim();
        String status = txtStatus.getText().trim();

        if (childId.isEmpty() || childName.isEmpty() || vaccineName.isEmpty() || status.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill Child ID, Name, Vaccine Name, and Status.");
            return;
        }

        try {
            LocalDate dob = LocalDate.parse(txtBirthDate.getText().trim());
            if (vaccineService.updateRecord(childId, childName, vaccineName, dob, status)) {
                refreshTable();
                JOptionPane.showMessageDialog(this, "Record updated and saved!");
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Vaccine record not found!");
            }
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid Birth Date (YYYY-MM-DD).");
        }
    }

    private void deleteVaccine() {
        String childId = txtChildId.getText().trim();
        String vaccineName = txtVaccineName.getText().trim();

        if (childId.isEmpty() || vaccineName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter or select a Child ID and Vaccine Name.");
            return;
        }

        if (vaccineService.searchRecord(childId, vaccineName) == null) {
            JOptionPane.showMessageDialog(this, "Vaccine record not found!");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this vaccine record?",
            "Delete Confirmation",
            JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            vaccineService.deleteRecord(childId, vaccineName);
            refreshTable();
            JOptionPane.showMessageDialog(this, "Record deleted and CSV updated!");
            clearFields();
        }
    }

    private boolean validateFields() {
        if (txtChildId.getText().trim().isEmpty()
                || txtChildName.getText().trim().isEmpty()
                || txtVaccineName.getText().trim().isEmpty()
                || txtBirthDate.getText().trim().isEmpty()
                || txtOffset.getText().trim().isEmpty()
                || txtStatus.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return false;
        }

        try {
            LocalDate.parse(txtBirthDate.getText().trim());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Birth Date must be YYYY-MM-DD.");
            return false;
        }

        try {
            int offset = Integer.parseInt(txtOffset.getText().trim());
            if (offset < 0) {
                JOptionPane.showMessageDialog(this, "Age offset cannot be negative.");
                return false;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Age offset must be a whole number.");
            return false;
        }

        return true;
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (VaccineRecord r : vaccineService.getAllRecords()) {
            Object[] row = {
                r.getChildId(),
                r.getChildName(),
                r.getVaccineName(),
                r.getVaccineCategory(),
                r.calculateDueDate().toString(),
                r.getStatus()
            };
            tableModel.addRow(row);
        }
    }

    private void loadSelectedRow() {
        int selectedRow = vaccineTable.getSelectedRow();
        if (selectedRow >= 0) {
            txtChildId.setText(tableModel.getValueAt(selectedRow, 0).toString());
            txtChildName.setText(tableModel.getValueAt(selectedRow, 1).toString());
            txtVaccineName.setText(tableModel.getValueAt(selectedRow, 2).toString());
            txtStatus.setText(tableModel.getValueAt(selectedRow, 5).toString());

            VaccineRecord record = vaccineService.searchRecord(
                txtChildId.getText().trim(),
                txtVaccineName.getText().trim()
            );
            if (record != null) {
                txtBirthDate.setText(record.getBirthDate().toString());
            }
        }
    }

    private void clearFields() {
        txtChildId.setText("");
        txtChildName.setText("");
        txtVaccineName.setText("");
        txtBirthDate.setText("2025-12-13");
        txtOffset.setText("42");
        txtStatus.setText("Pending");
        vaccineTable.clearSelection();
        refreshTable();
    }
}

package client;

import shared.Patient;
import shared.PatientService;
import shared.User;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import java.awt.*;

public class AdminPatientTableFrame extends JFrame {

    // Modern Color Palette
    private static final Color PRIMARY_COLOR = new Color(42, 98, 154);
    private static final Color DANGER_COLOR = new Color(220, 53, 69);
    private static final Color BACKGROUND_COLOR = new Color(245, 247, 250);
    private static final Color CARD_BACKGROUND = Color.WHITE;
    private static final Color TEXT_COLOR = new Color(33, 37, 41);
    private static final Color BORDER_COLOR = new Color(220, 224, 230);
    private static final Color HOVER_ROW_COLOR = new Color(237, 242, 247);
    private static final Color HEADER_BG = new Color(235, 240, 245);

    private PatientService service;
    private User adminUser;

    private JTable table;
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> rowSorter;
    private JTextField searchField;

    public AdminPatientTableFrame(PatientService service, User adminUser) {
        this.service = service;
        this.adminUser = adminUser;

        // ADMIN CHECK
        if (adminUser == null ||
                adminUser.getRole() == null ||
                !adminUser.getRole().equalsIgnoreCase("Admin")) {

            JOptionPane.showMessageDialog(
                    null,
                    "Only Admin can access this page.",
                    "Access Denied",
                    JOptionPane.ERROR_MESSAGE
            );

            dispose();
            return;
        }

        // WINDOW
        setTitle("All Patient Records - Admin");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBackground(BACKGROUND_COLOR);

        createUI();
        loadPatients();
        setVisible(true);
    }

    // =====================================================
    // CREATE UI
    // =====================================================

    private void createUI() {

        JPanel mainPanel = new JPanel(new BorderLayout(0, 15));
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        // ==========================================
        // TOP HEADER BAR (Title + Top-Right Search Bar)
        // ==========================================

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(new CompoundBorder(
                new LineBorder(PRIMARY_COLOR.darker(), 1, true),
                new EmptyBorder(12, 16, 12, 16)
        ));

        // Title Section
        JLabel title = new JLabel("All Patient Records");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(Color.WHITE);

        // Search Section Container
        JPanel searchContainer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        searchContainer.setOpaque(false);

        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(240, 34));
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(4, 10, 4, 10)
        ));

        // Placeholder Text effect for Search Field
        searchField.setLayout(new BorderLayout());
        JLabel searchPlaceholder = new JLabel(" 🔍 Search patients...");
        searchPlaceholder.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        searchPlaceholder.setForeground(new Color(160, 160, 160));
        searchField.add(searchPlaceholder, BorderLayout.WEST);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            private void updateSearch() {
                String text = searchField.getText();
                searchPlaceholder.setVisible(text.isEmpty());

                if (rowSorter != null) {
                    if (text.trim().length() == 0) {
                        rowSorter.setRowFilter(null);
                    } else {
                        // Case-insensitive regex filter across all columns
                        rowSorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
                    }
                }
            }

            @Override
            public void insertUpdate(DocumentEvent e) { updateSearch(); }
            @Override
            public void removeUpdate(DocumentEvent e) { updateSearch(); }
            @Override
            public void changedUpdate(DocumentEvent e) { updateSearch(); }
        });

        searchContainer.add(searchField);

        headerPanel.add(title, BorderLayout.WEST);
        headerPanel.add(searchContainer, BorderLayout.EAST);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // ==========================================
        // TABLE
        // ==========================================

        // Patient ID column removed
        String[] columns = {
                "Patient Number",
                "First Name",
                "Last Name",
                "Email",
                "Phone",
                "Address",
                "Blood Group"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(32);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setSelectionBackground(HOVER_ROW_COLOR);
        table.setSelectionForeground(TEXT_COLOR);
        table.setGridColor(BORDER_COLOR);
        table.setShowVerticalLines(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Table Sorter for live searching & column sorting
        rowSorter = new TableRowSorter<>(model);
        table.setRowSorter(rowSorter);

        // Modern Header Styling
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(HEADER_BG);
        header.setForeground(TEXT_COLOR);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 36));
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(JLabel.LEFT);

        // ScrollPane Styling
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(CARD_BACKGROUND);
        scrollPane.setBorder(new LineBorder(BORDER_COLOR, 1, true));

        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // ==========================================
        // BUTTONS
        // ==========================================

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(BACKGROUND_COLOR);

        JButton detailButton = createStyledButton("View Patient Detail", PRIMARY_COLOR, TEXT_COLOR);
        JButton historyButton = createStyledButton("View Patient History", PRIMARY_COLOR, TEXT_COLOR);
        JButton deleteButton = createStyledButton("Delete Patient", DANGER_COLOR, TEXT_COLOR);
        JButton refreshButton = createStyledButton("Refresh", CARD_BACKGROUND, TEXT_COLOR);

        // Add action listeners
        detailButton.addActionListener(e -> viewPatientDetail());
        historyButton.addActionListener(e -> viewPatientHistory());
        deleteButton.addActionListener(e -> deletePatient());
        refreshButton.addActionListener(e -> loadPatients());

        buttonPanel.add(detailButton);
        buttonPanel.add(historyButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    // Helper method for styling modern UI buttons (Unified Border Style)
    private JButton createStyledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(fg);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Unified border using subtle BORDER_COLOR for consistency with Refresh button
        btn.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(8, 16, 8, 16)
        ));
        return btn;
    }

    // =====================================================
    // LOAD ALL PATIENTS
    // =====================================================

    private void loadPatients() {

        try {

            model.setRowCount(0);

            java.util.List<Patient> patients = service.getAllPatients();

            if (patients == null) {
                return;
            }

            for (Patient p : patients) {

                model.addRow(
                        new Object[]{
                                safe(p.getPatientNumber()),
                                safe(p.getFirstName()),
                                safe(p.getLastName()),
                                safe(p.getEmail()),
                                safe(p.getPhone()),
                                safe(p.getAddress()),
                                safe(p.getBloodGroup())
                        }
                );
            }

        } catch (Exception e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load patients:\n" + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =====================================================
    // VIEW PATIENT DETAIL
    // =====================================================

    private void viewPatientDetail() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a patient first.");
            return;
        }

        try {

            int modelRow = table.convertRowIndexToModel(row);
            String patientNumber = model.getValueAt(modelRow, 0).toString(); // Column 0 is now Patient Number

            Patient patient = service.getPatientByNumber(patientNumber);

            if (patient == null) {
                JOptionPane.showMessageDialog(this, "Patient not found.");
                return;
            }

            new PatientDetailFrame(
                    service,
                    patient,
                    adminUser
            );

        } catch (Exception e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to open patient detail:\n" + e.getMessage()
            );
        }
    }

    // =====================================================
    // VIEW PATIENT HISTORY
    // =====================================================

    private void viewPatientHistory() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a patient first.");
            return;
        }

        try {
            int modelRow = table.convertRowIndexToModel(row);
            String patientNumber = model.getValueAt(modelRow, 0).toString(); // Column 0 is now Patient Number
            Patient patient = service.getPatientByNumber(patientNumber);

            if (patient == null) {
                JOptionPane.showMessageDialog(this, "Patient not found.");
                return;
            }

            new PatientHistoryFrame(service, patient, adminUser);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Unable to open patient history:\n" + e.getMessage());
        }
    }

    // =====================================================
    // DELETE PATIENT
    // =====================================================

    private void deletePatient() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Select a patient to delete.",
                    "No Patient Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            int modelRow = table.convertRowIndexToModel(row);

            // Extract Patient Number (Column 0), First Name (Column 1), and Last Name (Column 2)
            String patientNumber = model.getValueAt(modelRow, 0).toString();
            String firstName = model.getValueAt(modelRow, 1).toString();
            String lastName = model.getValueAt(modelRow, 2).toString();

            // Fetch patient from backend service to retrieve patient ID
            Patient patient = service.getPatientByNumber(patientNumber);
            if (patient == null) {
                JOptionPane.showMessageDialog(this, "Patient record not found.");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to delete patient:\n" +
                            firstName + " " + lastName + " (" + patientNumber + ")?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (confirm == JOptionPane.YES_OPTION) {

                // Calls PatientDAO / Service delete function using the retrieved Patient ID
                boolean success = service.deletePatient(patient.getPatientId());

                if (success) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Patient deleted successfully.",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    loadPatients(); // Refresh table view
                } else {
                    JOptionPane.showMessageDialog(
                            this,
                            "Failed to delete patient.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to delete patient:\n" + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // SAFE STRING
    private String safe(String value) {
        return value == null ? "" : value;
    }
}
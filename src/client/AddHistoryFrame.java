package client;

import shared.Patient;
import shared.PatientHistory;
import shared.PatientService;
import shared.User;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class AddHistoryFrame extends JFrame {

    private final PatientService service;
    private final Patient patient;
    private final User doctor;

    // Form Components
    private JSpinner dateSpinner;
    private JTextField bpField;
    private JTextField hrField;
    private JTextField spo2Field;
    private JTextField weightField;
    private JTextArea chiefComplaintArea;
    private JTextField diagnosisField;
    private JTextArea treatmentPlanArea;
    private DefaultTableModel rxTableModel;

    // Color Palette
    private static final Color COLOR_BG = new Color(245, 247, 250);
    private static final Color COLOR_CARD_BG = Color.WHITE;
    private static final Color COLOR_PRIMARY = new Color(37, 99, 235);
    private static final Color COLOR_PRIMARY_HOVER = new Color(29, 78, 216);
    private static final Color COLOR_SECONDARY = new Color(241, 245, 249);
    private static final Color COLOR_SECONDARY_HOVER = new Color(226, 232, 240);
    private static final Color COLOR_TEXT_PRIMARY = new Color(15, 23, 42);
    private static final Color COLOR_TEXT_MUTED = new Color(100, 116, 139);
    private static final Color COLOR_BORDER = new Color(226, 232, 240);

    // Fonts
    private static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 20);
    private static final Font FONT_SUBHEADER = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 11);
    private static final Font FONT_INPUT = new Font("Segoe UI", Font.PLAIN, 12);

    public AddHistoryFrame(PatientService service, Patient patient, User doctor) {
        this.service = service;
        this.patient = patient;
        this.doctor = doctor;

        if (!validateInputs()) {
            return;
        }

        setTitle("Add Patient Medical Record");
        setSize(800, 780);
        setMinimumSize(new Dimension(650, 650));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        createUI();
        setVisible(true);
    }

    private boolean validateInputs() {
        if (service == null) {
            showErrorMessage("Service is not available.", "Error");
            dispose();
            return false;
        }
        if (patient == null) {
            showErrorMessage("Patient information is missing.", "Error");
            dispose();
            return false;
        }
        if (doctor == null) {
            showErrorMessage("Doctor information is missing.", "Access Denied");
            dispose();
            return false;
        }
        if (doctor.getRole() == null || !doctor.getRole().equalsIgnoreCase("Doctor")) {
            JOptionPane.showMessageDialog(null, "Only doctors can add patient history.", 
                    "Access Denied", JOptionPane.WARNING_MESSAGE);
            dispose();
            return false;
        }
        return true;
    }

    private void createUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(0, 12));
        mainPanel.setBackground(COLOR_BG);
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // 1. TOP HEADER & PATIENT BANNER
        JPanel topContainer = new JPanel(new BorderLayout(0, 12));
        topContainer.setOpaque(false);
        topContainer.add(createHeaderPanel(), BorderLayout.NORTH);
        topContainer.add(createPatientBanner(), BorderLayout.SOUTH);

        mainPanel.add(topContainer, BorderLayout.NORTH);

        // 2. FORM BODY (SCROLLABLE)
        JPanel formBody = new JPanel();
        formBody.setLayout(new BoxLayout(formBody, BoxLayout.Y_AXIS));
        formBody.setOpaque(false);

        formBody.add(createVisitDetailsSection());
        formBody.add(Box.createRigidArea(new Dimension(0, 10)));
        formBody.add(createVitalsSection());
        formBody.add(Box.createRigidArea(new Dimension(0, 10)));
        formBody.add(createClinicalNotesSection());
        formBody.add(Box.createRigidArea(new Dimension(0, 10)));
        formBody.add(createPrescriptionSection());

        JScrollPane scrollPane = new JScrollPane(formBody);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(COLOR_BG);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // 3. ACTION FOOTER
        mainPanel.add(createFooterPanel(), BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 2));
        panel.setOpaque(false);

        JLabel titleLabel = new JLabel("Add Clinical Record");
        titleLabel.setFont(FONT_HEADER);
        titleLabel.setForeground(COLOR_TEXT_PRIMARY);

        JLabel subtitleLabel = new JLabel("Create a new diagnostic log and treatment entry");
        subtitleLabel.setFont(FONT_SUBHEADER);
        subtitleLabel.setForeground(COLOR_TEXT_MUTED);

        panel.add(titleLabel);
        panel.add(subtitleLabel);
        return panel;
    }

    private JPanel createPatientBanner() {
        JPanel banner = new JPanel(new GridLayout(2, 3, 12, 6));
        banner.setBackground(COLOR_CARD_BG);
        banner.setBorder(new CompoundBorder(
                new LineBorder(COLOR_BORDER, 1, true),
                new EmptyBorder(12, 14, 12, 14)
        ));

        banner.add(createBannerItem("Patient Name", safe(patient.getFirstName()) + " " + safe(patient.getLastName())));
        banner.add(createBannerItem("Patient ID / No.", patient.getPatientId() + " (" + safe(patient.getPatientNumber()) + ")"));
        banner.add(createBannerItem("Department", safe(doctor.getDepartment())));
        banner.add(createBannerItem("Attending Doctor", safe(doctor.getFullName())));
        banner.add(createBannerItem("Gender", safe(patient.getGender())));
        banner.add(createBannerItem("Phone", safe(patient.getPhone())));

        return banner;
    }

    private JPanel createBannerItem(String label, String value) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        p.setOpaque(false);

        JLabel l = new JLabel(label + ":");
        l.setFont(FONT_LABEL);
        l.setForeground(COLOR_TEXT_MUTED);

        JLabel v = new JLabel(value);
        v.setFont(FONT_INPUT);
        v.setForeground(COLOR_TEXT_PRIMARY);

        p.add(l);
        p.add(v);
        return p;
    }

    private JPanel createVisitDetailsSection() {
        JPanel card = createCardPanel("1. Visit Information");
        JPanel grid = new JPanel(new GridLayout(1, 2, 12, 0));
        grid.setOpaque(false);

        SpinnerDateModel dateModel = new SpinnerDateModel(new Date(), null, new Date(), Calendar.DAY_OF_MONTH);
        dateSpinner = new JSpinner(dateModel);
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd"));
        styleComponent(dateSpinner);

        grid.add(createFieldGroup("History Date", dateSpinner));
        card.add(grid, BorderLayout.CENTER);
        return card;
    }

    private JPanel createVitalsSection() {
        JPanel card = createCardPanel("2. Patient Vitals");
        JPanel grid = new JPanel(new GridLayout(1, 4, 10, 0));
        grid.setOpaque(false);

        bpField = createStyledTextField();
        hrField = createStyledTextField();
        spo2Field = createStyledTextField();
        weightField = createStyledTextField();

        grid.add(createFieldGroup("BP (mmHg)", bpField));
        grid.add(createFieldGroup("Heart Rate (bpm)", hrField));
        grid.add(createFieldGroup("SpO2 (%)", spo2Field));
        grid.add(createFieldGroup("Weight (kg)", weightField));

        card.add(grid, BorderLayout.CENTER);
        return card;
    }

    private JPanel createClinicalNotesSection() {
        JPanel card = createCardPanel("3. Clinical Assessment & Diagnosis");
        JPanel container = new JPanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setOpaque(false);

        chiefComplaintArea = createStyledTextArea(2);
        diagnosisField = createStyledTextField();
        treatmentPlanArea = createStyledTextArea(3);

        container.add(createFieldGroup("Chief Complaint / Symptoms", createScrollPane(chiefComplaintArea)));
        container.add(Box.createRigidArea(new Dimension(0, 8)));
        container.add(createFieldGroup("Diagnosis *", diagnosisField));
        container.add(Box.createRigidArea(new Dimension(0, 8)));
        container.add(createFieldGroup("Treatment & Management Plan", createScrollPane(treatmentPlanArea)));

        card.add(container, BorderLayout.CENTER);
        return card;
    }

    private JPanel createPrescriptionSection() {
        JPanel card = createCardPanel("4. Prescriptions (Medication)");

        String[] columns = {"Medication Name", "Dosage", "Route", "Frequency", "Duration", "Instructions"};
        rxTableModel = new DefaultTableModel(columns, 0);

        JTable table = new JTable(rxTableModel);
        table.setFont(FONT_INPUT);
        table.setRowHeight(24);
        table.getTableHeader().setFont(FONT_LABEL);

        // Pre-fill sample row
        rxTableModel.addRow(new Object[]{"", "", "Oral", "Once daily", "", ""});

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setPreferredSize(new Dimension(0, 110));
        tableScroll.setBorder(new LineBorder(COLOR_BORDER, 1, true));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        btnPanel.setOpaque(false);

        JButton btnAddRow = new JButton("+ Add Medication");
        JButton btnRemoveRow = new JButton("- Remove Row");

        btnAddRow.addActionListener(e -> rxTableModel.addRow(new Object[]{"", "", "Oral", "Once daily", "", ""}));
        btnRemoveRow.addActionListener(e -> {
            int sel = table.getSelectedRow();
            if (sel != -1) rxTableModel.removeRow(sel);
        });

        btnPanel.add(btnAddRow);
        btnPanel.add(btnRemoveRow);

        JPanel container = new JPanel(new BorderLayout(0, 4));
        container.setOpaque(false);
        container.add(tableScroll, BorderLayout.CENTER);
        container.add(btnPanel, BorderLayout.SOUTH);

        card.add(container, BorderLayout.CENTER);
        return card;
    }

    private JPanel createFooterPanel() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(12, 0, 0, 0));

        JButton cancelButton = createButton("Cancel", COLOR_SECONDARY, COLOR_TEXT_PRIMARY, COLOR_SECONDARY_HOVER);
        cancelButton.addActionListener(e -> dispose());

        JButton saveButton = createButton("Save Record", COLOR_PRIMARY, Color.WHITE, COLOR_PRIMARY_HOVER);
        saveButton.addActionListener(e -> saveHistory());

        footer.add(cancelButton);
        footer.add(saveButton);
        return footer;
    }

    private void saveHistory() {
        String diagnosis = diagnosisField.getText().trim();
        if (diagnosis.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a diagnosis.", "Required Field", JOptionPane.WARNING_MESSAGE);
            diagnosisField.requestFocus();
            return;
        }

        try {
            Date selectedDate = (Date) dateSpinner.getValue();
            String historyDate = new SimpleDateFormat("yyyy-MM-dd").format(selectedDate);

            // 1. Serialize Vitals & Treatment into standard string block
            StringBuilder treatmentBuilder = new StringBuilder();
            treatmentBuilder.append("[VITALS] ");
            treatmentBuilder.append("BP: ").append(safeField(bpField)).append(" | ");
            treatmentBuilder.append("HR: ").append(safeField(hrField)).append(" | ");
            treatmentBuilder.append("SpO2: ").append(safeField(spo2Field)).append(" | ");
            treatmentBuilder.append("Weight: ").append(safeField(weightField)).append("\n\n");

            if (!chiefComplaintArea.getText().trim().isEmpty()) {
                treatmentBuilder.append("[CHIEF COMPLAINT]\n").append(chiefComplaintArea.getText().trim()).append("\n\n");
            }
            if (!treatmentPlanArea.getText().trim().isEmpty()) {
                treatmentBuilder.append("[TREATMENT PLAN]\n").append(treatmentPlanArea.getText().trim());
            }

            // 2. Serialize Prescription Table into standard string block
            StringBuilder rxBuilder = new StringBuilder();
            for (int r = 0; r < rxTableModel.getRowCount(); r++) {
                String med = getVal(r, 0);
                String dose = getVal(r, 1);
                String route = getVal(r, 2);
                String freq = getVal(r, 3);
                String dur = getVal(r, 4);
                String inst = getVal(r, 5);

                if (!med.isEmpty()) {
                    rxBuilder.append("- ").append(med);
                    if (!dose.isEmpty()) rxBuilder.append(" ").append(dose);
                    if (!route.isEmpty()) rxBuilder.append(" (").append(route).append(")");
                    if (!freq.isEmpty()) rxBuilder.append(" - ").append(freq);
                    if (!dur.isEmpty()) rxBuilder.append(" for ").append(dur);
                    if (!inst.isEmpty()) rxBuilder.append(" [Note: ").append(inst).append("]");
                    rxBuilder.append("\n");
                }
            }

            // 3. Populate existing PatientHistory POJO
            PatientHistory history = new PatientHistory();
            history.setPatientId(patient.getPatientId());
            history.setDoctorName(doctor.getFullName());
            history.setDiagnosis(diagnosis);
            history.setTreatment(treatmentBuilder.toString().trim());
            history.setPrescription(rxBuilder.toString().trim());
            history.setHistoryDate(historyDate);

            boolean saved = service.addPatientHistory(history);
            if (!saved) {
                showErrorMessage("Unable to save patient history.", "Error");
                return;
            }

            boolean cleared = service.clearPatientDoctor(patient.getPatientNumber());

            if (cleared) {
                JOptionPane.showMessageDialog(this,
                        "Patient history saved successfully.\nDoctor assignment has been cleared.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "History was saved successfully,\nbut doctor assignment could not be cleared.",
                        "Warning", JOptionPane.WARNING_MESSAGE);
            }

            dispose();

        } catch (Exception e) {
            e.printStackTrace();
            showErrorMessage("Error while saving history:\n\n" + e.getMessage(), "Error");
        }
    }

    // --- Helper Utilities ---

    private JPanel createCardPanel(String title) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(COLOR_CARD_BG);
        card.setBorder(new CompoundBorder(
                new LineBorder(COLOR_BORDER, 1, true),
                new EmptyBorder(10, 12, 10, 12)
        ));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(FONT_SECTION);
        titleLbl.setForeground(COLOR_PRIMARY);

        card.add(titleLbl, BorderLayout.NORTH);
        return card;
    }

    private JPanel createFieldGroup(String labelText, JComponent inputComp) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);

        JLabel lbl = new JLabel(labelText);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(COLOR_TEXT_PRIMARY);

        p.add(lbl, BorderLayout.NORTH);
        p.add(inputComp, BorderLayout.CENTER);
        return p;
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        styleComponent(field);
        return field;
    }

    private JTextArea createStyledTextArea(int rows) {
        JTextArea area = new JTextArea(rows, 20);
        area.setFont(FONT_INPUT);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(4, 6, 4, 6));
        return area;
    }

    private JScrollPane createScrollPane(JTextArea textArea) {
        JScrollPane scroll = new JScrollPane(textArea);
        scroll.setBorder(new LineBorder(COLOR_BORDER, 1, true));
        scroll.getVerticalScrollBar().setUnitIncrement(10);
        return scroll;
    }

    private void styleComponent(JComponent comp) {
        comp.setFont(FONT_INPUT);
        comp.setBackground(Color.WHITE);
        comp.setBorder(new CompoundBorder(
                new LineBorder(COLOR_BORDER, 1, true),
                new EmptyBorder(6, 8, 6, 8)
        ));
    }

    private JButton createButton(String text, Color bg, Color fg, Color hoverBg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_LABEL);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { btn.setBackground(hoverBg); }
            @Override
            public void mouseExited(MouseEvent e) { btn.setBackground(bg); }
        });

        return btn;
    }

    private String getVal(int row, int col) {
        Object val = rxTableModel.getValueAt(row, col);
        return val == null ? "" : val.toString().trim();
    }

    private String safeField(JTextField tf) {
        String t = tf.getText().trim();
        return t.isEmpty() ? "N/A" : t;
    }

    private void showErrorMessage(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
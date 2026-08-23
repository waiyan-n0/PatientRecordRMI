package client;

import shared.Patient;
import shared.PatientHistory;
import shared.PatientService;
import shared.User;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Row;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.FileOutputStream;
import java.util.List;

public class PatientHistoryFrame extends JFrame {

    private PatientService service;
    private Patient patient;
    private User user;

    private JTable table;
    private DefaultTableModel model;

    // Design System Colors
    private final Color PRIMARY_ACCENT = new Color(37, 99, 235);
    private final Color BG_LIGHT_CARD   = new Color(248, 250, 252);
    private final Color TEXT_MAIN      = new Color(30, 41, 59);
    private final Color TEXT_MUTED     = new Color(100, 116, 139);
    private final Color BORDER_COLOR   = new Color(226, 232, 240);

    public PatientHistoryFrame(PatientService service, Patient patient, User user) {
        this.service = service;
        this.patient = patient;
        this.user = user;

        if (user == null) {
            JOptionPane.showMessageDialog(null, "User information is missing.", "Access Denied", JOptionPane.ERROR_MESSAGE);
            dispose();
            return;
        }

        if (!canViewHistory()) {
            JOptionPane.showMessageDialog(null, "Only Admin and Doctor can view patient history.", "Access Denied", JOptionPane.WARNING_MESSAGE);
            dispose();
            return;
        }

        if (patient == null) {
            JOptionPane.showMessageDialog(null, "Patient information is missing.", "Error", JOptionPane.ERROR_MESSAGE);
            dispose();
            return;
        }

        setTitle("Patient History - " + safe(patient.getPatientNumber()));
        setSize(1050, 680);
        setMinimumSize(new Dimension(850, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        createUI();
        loadHistory();

        setVisible(true);
    }

    private boolean canViewHistory() {
        if (user == null || user.getRole() == null) return false;
        String role = user.getRole().trim();
        return role.equalsIgnoreCase("Admin") || role.equalsIgnoreCase("Doctor");
    }

    private boolean canAddHistory() {
        if (user == null || user.getRole() == null) return false;
        return user.getRole().trim().equalsIgnoreCase("Doctor");
    }

    private void createUI() {
        JPanel main = new JPanel(new BorderLayout(0, 16));
        main.setBackground(Color.WHITE);
        main.setBorder(new EmptyBorder(20, 24, 20, 24));

        // NORTH PANEL
        JPanel northPanel = new JPanel();
        northPanel.setLayout(new BoxLayout(northPanel, BoxLayout.Y_AXIS));
        northPanel.setOpaque(false);

        JLabel title = new JLabel("Patient History");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(TEXT_MAIN);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        northPanel.add(title);
        northPanel.add(Box.createRigidArea(new Dimension(0, 12)));

        JPanel patientInfo = new JPanel(new GridLayout(2, 2, 12, 8));
        patientInfo.setBackground(BG_LIGHT_CARD);
        patientInfo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(12, 16, 12, 16)
        ));
        patientInfo.setAlignmentX(Component.LEFT_ALIGNMENT);

        String fullName = safe(patient.getFirstName()) + " " + safe(patient.getLastName());
        patientInfo.add(createCardLabel("Patient Number:", safe(patient.getPatientNumber())));
        patientInfo.add(createCardLabel("Patient Name:", fullName));
        patientInfo.add(createCardLabel("Email:", safe(patient.getEmail())));
        patientInfo.add(createCardLabel("Blood Group:", safe(patient.getBloodGroup())));

        northPanel.add(patientInfo);
        main.add(northPanel, BorderLayout.NORTH);

        // TABLE WITH MULTI-LINE TEXT WRAPPING
        model = new DefaultTableModel(
                new Object[]{"Date", "Doctor", "Diagnosis", "Treatment", "Prescription"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setForeground(TEXT_MAIN);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowVerticalLines(true);
        table.setGridColor(new Color(241, 245, 249));
        table.setAutoCreateRowSorter(true);

        // Custom Multi-Line Word Wrap Cell Renderer
        MultiLineCellRenderer wordWrapRenderer = new MultiLineCellRenderer();

        table.getColumnModel().getColumn(0).setPreferredWidth(90);
        table.getColumnModel().getColumn(1).setPreferredWidth(120);
        table.getColumnModel().getColumn(2).setPreferredWidth(180);
        table.getColumnModel().getColumn(3).setPreferredWidth(260);
        table.getColumnModel().getColumn(4).setPreferredWidth(260);

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(wordWrapRenderer);
        }

        // Header Design
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(241, 245, 249));
        table.getTableHeader().setForeground(TEXT_MAIN);
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        table.getTableHeader().setReorderingAllowed(false);

        // Double Click to View Record Details Modal
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() != -1) {
                    showRecordDetailsDialog();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        scrollPane.getViewport().setBackground(Color.WHITE);
        main.add(scrollPane, BorderLayout.CENTER);

        // BUTTONS
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);

        JButton viewDetailBtn = createStyledButton("View Record Details", new Color(241, 245, 249), TEXT_MAIN);
        viewDetailBtn.addActionListener(e -> showRecordDetailsDialog());
        buttons.add(viewDetailBtn);

        if (canAddHistory()) {
            JButton addHistory = createStyledButton("Add History", PRIMARY_ACCENT, TEXT_MAIN);
            addHistory.addActionListener(e -> openAddHistory());
            buttons.add(addHistory);
        }

        if (canViewHistory()) {
            JButton exportButton = createStyledButton("Export Excel", new Color(241, 245, 249), TEXT_MAIN);
            exportButton.addActionListener(e -> exportHistoryToExcel());
            buttons.add(exportButton);
        }

        JButton close = createStyledButton("Close", new Color(241, 245, 249), TEXT_MUTED);
        close.addActionListener(e -> dispose());
        buttons.add(close);

        main.add(buttons, BorderLayout.SOUTH);
        add(main);
    }

    // MULTI-LINE TEXT WRAP RENDERER FOR TABLE
    private class MultiLineCellRenderer extends JTextArea implements TableCellRenderer {
        public MultiLineCellRenderer() {
            setLineWrap(true);
            setWrapStyleWord(true);
            setOpaque(true);
            setFont(new Font("Segoe UI", Font.PLAIN, 12));
            setBorder(new EmptyBorder(6, 8, 6, 8));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            setText(value != null ? value.toString() : "");

            if (isSelected) {
                setBackground(table.getSelectionBackground());
                setForeground(table.getSelectionForeground());
            } else {
                setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                setForeground(TEXT_MAIN);
            }

            // Dynamically adjust row height based on content width
            int columnWidth = table.getColumnModel().getColumn(column).getWidth();
            setSize(columnWidth, getPreferredSize().height);
            int prefHeight = getPreferredSize().height + 12;
            if (table.getRowHeight(row) != prefHeight && prefHeight > 36) {
                table.setRowHeight(row, prefHeight);
            }

            return this;
        }
    }

    // MODAL DIALOG TO READ FULL DETAILS CLEARLY
    private void showRecordDetailsDialog() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a history record to view.", "Select Record", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int modelRow = table.convertRowIndexToModel(row);
        String date = safe((String) model.getValueAt(modelRow, 0));
        String doctor = safe((String) model.getValueAt(modelRow, 1));
        String diagnosis = safe((String) model.getValueAt(modelRow, 2));
        String treatment = safe((String) model.getValueAt(modelRow, 3));
        String prescription = safe((String) model.getValueAt(modelRow, 4));

        JDialog dlg = new JDialog(this, "Medical Record Detail - " + date, true);
        dlg.setSize(650, 580);
        dlg.setLocationRelativeTo(this);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBackground(Color.WHITE);
        content.setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel header = new JPanel(new GridLayout(1, 2, 10, 0));
        header.setOpaque(false);
        header.add(createCardLabel("Visit Date:", date));
        header.add(createCardLabel("Attending Doctor:", doctor));
        content.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);

        body.add(createDetailCard("Diagnosis", diagnosis));
        body.add(Box.createRigidArea(new Dimension(0, 10)));
        body.add(createDetailCard("Treatment & Vitals", treatment));
        body.add(Box.createRigidArea(new Dimension(0, 10)));
        body.add(createDetailCard("Prescription", prescription));

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        content.add(scroll, BorderLayout.CENTER);

        JButton closeBtn = createStyledButton("Close", PRIMARY_ACCENT, Color.BLACK);
        closeBtn.addActionListener(e -> dlg.dispose());

        JPanel bBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bBar.setOpaque(false);
        bBar.add(closeBtn);
        content.add(bBar, BorderLayout.SOUTH);

        dlg.add(content);
        dlg.setVisible(true);
    }

    private JPanel createDetailCard(String title, String contentText) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(BG_LIGHT_CARD);
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(10, 12, 10, 12)
        ));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        titleLbl.setForeground(PRIMARY_ACCENT);

        JTextArea area = new JTextArea(contentText);
        area.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        area.setForeground(TEXT_MAIN);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setOpaque(false);

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(area, BorderLayout.CENTER);
        return card;
    }

    private JLabel createCardLabel(String title, String value) {
        JLabel label = new JLabel("<html><font color='#64748B'>" + title + "</font> &nbsp;<b><font color='#1E293B'>" + value + "</font></b></html>");
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        return label;
    }

    private JButton createStyledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bg.equals(PRIMARY_ACCENT) ? PRIMARY_ACCENT : BORDER_COLOR, 1, true),
                new EmptyBorder(8, 16, 8, 16)
        ));
        return btn;
    }

    private void openAddHistory() {
        if (!canAddHistory()) {
            JOptionPane.showMessageDialog(this, "Only doctors can add patient history.", "Access Denied", JOptionPane.WARNING_MESSAGE);
            return;
        }
        new AddHistoryFrame(service, patient, user);
        dispose();
    }

    private void loadHistory() {
        try {
            List<PatientHistory> list = service.getPatientHistory(patient.getPatientId());
            model.setRowCount(0);

            if (list == null || list.isEmpty()) return;

            for (PatientHistory h : list) {
                model.addRow(new Object[]{
                        safe(h.getHistoryDate()),
                        safe(h.getDoctorName()),
                        safe(h.getDiagnosis()),
                        safe(h.getTreatment()),
                        safe(h.getPrescription())
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Unable to load patient history.\n\n" + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportHistoryToExcel() {
        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "There is no patient history to export.", "No History", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Patient History as Excel");
        String defaultFileName = "Patient_History_" + safe(patient.getPatientNumber()) + ".xlsx";
        fileChooser.setSelectedFile(new File(defaultFileName));

        if (fileChooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = fileChooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".xlsx")) {
            file = new File(file.getAbsolutePath() + ".xlsx");
        }

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Patient History");

            Row titleRow = sheet.createRow(0);
            titleRow.createCell(0).setCellValue("PATIENT HISTORY");

            Row patientNumberRow = sheet.createRow(2);
            patientNumberRow.createCell(0).setCellValue("Patient Number");
            patientNumberRow.createCell(1).setCellValue(safe(patient.getPatientNumber()));

            Row patientNameRow = sheet.createRow(3);
            patientNameRow.createCell(0).setCellValue("Patient Name");
            patientNameRow.createCell(1).setCellValue(safe(patient.getFirstName()) + " " + safe(patient.getLastName()));

            Row emailRow = sheet.createRow(4);
            emailRow.createCell(0).setCellValue("Email");
            emailRow.createCell(1).setCellValue(safe(patient.getEmail()));

            Row bloodGroupRow = sheet.createRow(5);
            bloodGroupRow.createCell(0).setCellValue("Blood Group");
            bloodGroupRow.createCell(1).setCellValue(safe(patient.getBloodGroup()));

            Row headerRow = sheet.createRow(7);
            headerRow.createCell(0).setCellValue("Date");
            headerRow.createCell(1).setCellValue("Doctor");
            headerRow.createCell(2).setCellValue("Diagnosis");
            headerRow.createCell(3).setCellValue("Treatment");
            headerRow.createCell(4).setCellValue("Prescription");

            int excelRow = 8;
            for (int i = 0; i < model.getRowCount(); i++) {
                Row row = sheet.createRow(excelRow++);
                row.createCell(0).setCellValue(safe(model.getValueAt(i, 0) != null ? model.getValueAt(i, 0).toString() : ""));
                row.createCell(1).setCellValue(safe(model.getValueAt(i, 1) != null ? model.getValueAt(i, 1).toString() : ""));
                row.createCell(2).setCellValue(safe(model.getValueAt(i, 2) != null ? model.getValueAt(i, 2).toString() : ""));
                row.createCell(3).setCellValue(safe(model.getValueAt(i, 3) != null ? model.getValueAt(i, 3).toString() : ""));
                row.createCell(4).setCellValue(safe(model.getValueAt(i, 4) != null ? model.getValueAt(i, 4).toString() : ""));
            }

            for (int i = 0; i < 5; i++) {
                sheet.autoSizeColumn(i);
            }

            sheet.createFreezePane(0, 8);

            try (FileOutputStream output = new FileOutputStream(file)) {
                workbook.write(output);
            }

            JOptionPane.showMessageDialog(this, "Patient history exported successfully!\n\nFile:\n" + file.getAbsolutePath(), "Export Successful", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Unable to export Excel file.\n\n" + e.getMessage(), "Export Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
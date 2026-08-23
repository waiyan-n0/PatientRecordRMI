package client;

import shared.Patient;
import shared.PatientService;
import shared.User;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

public class PatientDetailFrame extends JFrame {

    // Modern Color Palette
    private static final Color PRIMARY_COLOR = new Color(37, 99, 235);     // Royal Blue
    private static final Color BG_COLOR = new Color(248, 250, 252);        // Soft Light Gray
    private static final Color CARD_BG = Color.WHITE;
    private static final Color TEXT_PRIMARY = new Color(15, 23, 42);       // Dark Slate
    private static final Color TEXT_SECONDARY = new Color(100, 116, 139);  // Slate Gray
    private static final Color BORDER_COLOR = new Color(226, 232, 240);

    private PatientService service;
    private Patient patient;
    private User user;

    public PatientDetailFrame(PatientService service, Patient patient, User user) {
        this.service = service;
        this.patient = patient;
        this.user = user;

        setTitle("Patient Details");
        setSize(420, 680);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBackground(BG_COLOR);

        // Position window at the right side of the screen
        positionToRightSide();

        createUI();
        setVisible(true);
    }

    /*Dynamically positions this frame along the right edge of the screen.*/
    private void positionToRightSide() {
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        Rectangle screenBounds = ge.getMaximumWindowBounds();

        int x = screenBounds.x + screenBounds.width - getWidth() - 10;
        int y = screenBounds.y + (screenBounds.height - getHeight()) / 2;
        setLocation(x, y);
    }

    private void createUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(0, 15));
        mainPanel.setBackground(BG_COLOR);
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // HEADER BAR
        JPanel headerPanel = new JPanel(new BorderLayout(5, 5));
        headerPanel.setBackground(BG_COLOR);

        JLabel title = new JLabel("Patient Information");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Name: "+patient.getFirstName() + " " + patient.getLastName() + " (#" + safe(patient.getPatientNumber()) + ")");
        subtitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        subtitle.setForeground(TEXT_SECONDARY);

        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(subtitle, BorderLayout.SOUTH);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // DETAILS CARD PANEL (Compact Form Layout)
        JPanel detailsContainer = new JPanel();
        detailsContainer.setLayout(new BoxLayout(detailsContainer, BoxLayout.Y_AXIS));
        detailsContainer.setBackground(CARD_BG);
        detailsContainer.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(12, 15, 12, 15)
        ));

        // Adding Detail Rows
        addDetailRow(detailsContainer, "Patient Number", patient.getPatientNumber());
        addDetailRow(detailsContainer, "First Name", patient.getFirstName());
        addDetailRow(detailsContainer, "Last Name", patient.getLastName());
        addDetailRow(detailsContainer, "Gender", patient.getGender());
        addDetailRow(detailsContainer, "Age", patient.getAge() > 0 ? String.valueOf(patient.getAge()) : null);
        addDetailRow(detailsContainer, "Date of Birth", patient.getDateOfBirth());
        addDetailRow(detailsContainer, "Phone", patient.getPhone());
        addDetailRow(detailsContainer, "Email", patient.getEmail());
        addDetailRow(detailsContainer, "Address", patient.getAddress());
        addDetailRow(detailsContainer, "Blood Group", patient.getBloodGroup());
        addDetailRow(detailsContainer, "Assigned Doctor", patient.getDoctorName());

        JScrollPane scrollPane = new JScrollPane(detailsContainer);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(BG_COLOR);
        scrollPane.getVerticalScrollBar().setUnitIncrement(12);

        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        // BOTTOM BUTTON ACTION BAR
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonPanel.setBackground(BG_COLOR);

        /*ONLY DOCTOR AND ADMIN CAN SEE PATIENT HISTORY BUTTON*/
        if (user != null && user.getRole() != null &&
                (user.getRole().equalsIgnoreCase("Admin") || user.getRole().equalsIgnoreCase("Doctor"))) {

            JButton historyButton = createStyledButton("Patient History", PRIMARY_COLOR, Color.BLACK);
            historyButton.addActionListener(e -> openPatientHistory());
            buttonPanel.add(historyButton);
        }

        JButton cancelButton = createStyledButton("Close", CARD_BG, TEXT_PRIMARY);
        cancelButton.addActionListener(e -> dispose());
        buttonPanel.add(cancelButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    /*Renders a clean key-value detail row within the container card.*/
    private void addDetailRow(JPanel container, String labelText, String valueText) {
        JPanel rowPanel = new JPanel(new BorderLayout(10, 0));
        rowPanel.setBackground(CARD_BG);
        rowPanel.setBorder(new EmptyBorder(6, 0, 6, 0));

        JLabel lblLabel = new JLabel(labelText);
        lblLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblLabel.setForeground(TEXT_SECONDARY);
        lblLabel.setPreferredSize(new Dimension(110, 20));

        String displayVal = (valueText == null || valueText.trim().isEmpty()) ? "-" : valueText.trim();
        JLabel lblValue = new JLabel(displayVal);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblValue.setForeground(TEXT_PRIMARY);

        rowPanel.add(lblLabel, BorderLayout.WEST);
        rowPanel.add(lblValue, BorderLayout.CENTER);

        // Subtle divider line between items
        JSeparator line = new JSeparator();
        line.setForeground(new Color(241, 245, 249));

        container.add(rowPanel);
        container.add(line);
    }

    private JButton createStyledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(fg);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new CompoundBorder(new LineBorder(bg.equals(CARD_BG) ? BORDER_COLOR : bg, 1, true),new EmptyBorder(8, 14, 8, 14)));
        return btn;
    }

    private String safe(String val) {
        return val == null ? "" : val;
    }

    private void openPatientHistory() {
        if (user == null) {
            JOptionPane.showMessageDialog(this,"User information is missing.");
            return;
        }

        String role = user.getRole();

        // ADMIN
        if (role.equalsIgnoreCase("Admin")) {
            new PatientHistoryFrame(service, patient, user);
            return;
        }

        // DOCTOR
        if (role.equalsIgnoreCase("Doctor")) {
            new PatientHistoryFrame(service, patient, user);
            return;
        }

        // OTHER USERS
        JOptionPane.showMessageDialog(this,"You do not have permission to view patient history.");
    }
}
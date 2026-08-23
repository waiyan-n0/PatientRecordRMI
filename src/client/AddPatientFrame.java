package client;

import shared.Patient;
import shared.PatientService;
import shared.User;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class AddPatientFrame extends JFrame {

    // Color Palette
    private static final Color PRIMARY_COLOR    = new Color(37, 99, 235);    // Blue Accent
    private static final Color PRIMARY_HOVER    = new Color(29, 78, 216);
    private static final Color HEADER_BG        = new Color(30, 41, 59);     // Slate 800
    private static final Color BACKGROUND_COLOR = new Color(248, 250, 252);  // Slate 50
    private static final Color CARD_BACKGROUND = Color.WHITE;
    private static final Color TEXT_DARK        = new Color(15, 23, 42);     // Slate 900
    private static final Color TEXT_MUTED       = new Color(100, 116, 139); // Slate 500
    private static final Color BORDER_COLOR     = new Color(226, 232, 240); // Slate 200

    // Regular Expression Patterns
    private static final String PHONE_REGEX = "^(?:\\+959|09)\\d{9}$";
    private static final String EMAIL_REGEX = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$";

    private final PatientService service;
    private final User currentUser;

    private PlaceholderTextField searchPatientField;
    private PlaceholderTextField patientNumberField;
    private PlaceholderTextField firstNameField;
    private PlaceholderTextField lastNameField;
    private PlaceholderTextField ageField;
    private JSpinner dobSpinner;
    private PlaceholderTextField phoneField;
    private PlaceholderTextField emailField;
    private PlaceholderTextField addressField;
    private PlaceholderTextField bloodGroupField;

    private JComboBox<String> genderBox;
    private JComboBox<User> doctorBox;

    public AddPatientFrame(PatientService service, User currentUser) {
        this.service = service;
        this.currentUser = currentUser;

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        setTitle("Patient Registration & Management");
        setSize(580, 780);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        createUI();
        loadDoctors();
        setVisible(true);
    }

    private void createUI() {
        JPanel rootPanel = new JPanel(new BorderLayout());
        rootPanel.setBackground(BACKGROUND_COLOR);

        // --- Header Section ---
        JPanel headerPanel = new JPanel(new BorderLayout(15, 0));
        headerPanel.setBackground(HEADER_BG);
        headerPanel.setBorder(new EmptyBorder(16, 24, 16, 24));

        // Left Header Titles
        JPanel titleGroup = new JPanel();
        titleGroup.setLayout(new BoxLayout(titleGroup, BoxLayout.Y_AXIS));
        titleGroup.setOpaque(false);

        JLabel titleLabel = new JLabel("Register New Patient");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Enter details or search to auto-fill & update");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(148, 163, 184)); // Slate 400

        titleGroup.add(titleLabel);
        titleGroup.add(Box.createVerticalStrut(4));
        titleGroup.add(subtitleLabel);

        // Right Header Search Bar Panel
        JPanel searchBoxPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchBoxPanel.setOpaque(false);

        searchPatientField = new PlaceholderTextField("Update Patient #");
        searchPatientField.setPreferredSize(new Dimension(140, 34));
        styleComponent(searchPatientField);
        searchPatientField.addActionListener(e -> performPatientSearch());

        JButton searchBtn = new JButton("Search");
        searchBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        searchBtn.setForeground(Color.BLACK);
        searchBtn.setBackground(PRIMARY_COLOR);
        searchBtn.setFocusPainted(false);
        searchBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        searchBtn.setPreferredSize(new Dimension(75, 34));
        searchBtn.setBorder(new RoundedBorder(6, PRIMARY_COLOR, 1));
        searchBtn.addActionListener(e -> performPatientSearch());

        searchBoxPanel.add(searchPatientField);
        searchBoxPanel.add(searchBtn);

        headerPanel.add(titleGroup, BorderLayout.WEST);
        headerPanel.add(searchBoxPanel, BorderLayout.EAST);

        rootPanel.add(headerPanel, BorderLayout.NORTH);

        // --- Main Form Card Container ---
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(CARD_BACKGROUND);
        formPanel.setBorder(new EmptyBorder(20, 28, 20, 28));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 6, 8, 6);
        gbc.weightx = 1.0;

        int row = 0;

        // Form Fields with Placeholders
        patientNumberField = createStyledPlaceholderField("P-00001");
        addFormField(formPanel, gbc, row++, "Patient Number *", patientNumberField);

        firstNameField = createStyledPlaceholderField("e.g. John");
        addFormField(formPanel, gbc, row++, "First Name *", firstNameField);

        lastNameField = createStyledPlaceholderField("e.g. Doe");
        addFormField(formPanel, gbc, row++, "Last Name", lastNameField);

        genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        styleComponent(genderBox);
        addFormField(formPanel, gbc, row++, "Gender", genderBox);

        ageField = createStyledPlaceholderField("e.g. 25");
        addFormField(formPanel, gbc, row++, "Age *", ageField);

        // DOB Spinner — Cap date so DOB CANNOT BE TODAY OR FUTURE
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -1); // Set max & default to Yesterday
        Date yesterday = cal.getTime();

        SpinnerDateModel dateModel = new SpinnerDateModel(yesterday, null, yesterday, Calendar.DAY_OF_MONTH);
        dobSpinner = new JSpinner(dateModel);
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dobSpinner, "yyyy-MM-dd");
        dobSpinner.setEditor(dateEditor);
        styleComponent(dobSpinner);
        addFormField(formPanel, gbc, row++, "Date of Birth *", dobSpinner);

        phoneField = createStyledPlaceholderField("e.g. +959123456789 or 09123456789");
        addFormField(formPanel, gbc, row++, "Phone Number *", phoneField);

        emailField = createStyledPlaceholderField("e.g. john.doe@email.com");
        addFormField(formPanel, gbc, row++, "Email Address", emailField);

        addressField = createStyledPlaceholderField("e.g. 123 Main St");
        addFormField(formPanel, gbc, row++, "Address", addressField);

        bloodGroupField = createStyledPlaceholderField("e.g. O+");
        addFormField(formPanel, gbc, row++, "Blood Group", bloodGroupField);

        // Doctor Dropdown with Custom Renderer
        doctorBox = new JComboBox<>();
        styleComponent(doctorBox);
        doctorBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof User) {
                    User doc = (User) value;
                    setText(doc.getFullName() + (doc.getDepartment() != null ? " (" + doc.getDepartment() + ")" : ""));
                } else {
                    setText("-- Select Doctor (Optional) --");
                }
                return this;
            }
        });
        addFormField(formPanel, gbc, row++, "Assigned Doctor", doctorBox);

        // Wrap form in a clean ScrollPane
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(14);
        rootPanel.add(scrollPane, BorderLayout.CENTER);

        // --- Save / Clear Action Footer ---
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 16));
        footerPanel.setBackground(BACKGROUND_COLOR);

        JButton clearButton = new JButton("Clear Form");
        clearButton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        clearButton.setForeground(TEXT_DARK);
        clearButton.setBackground(Color.WHITE);
        clearButton.setFocusPainted(false);
        clearButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        clearButton.setPreferredSize(new Dimension(110, 36));
        clearButton.setBorder(new RoundedBorder(8, BORDER_COLOR, 1));
        clearButton.addActionListener(e -> resetForm());

        JButton saveButton = new JButton("Save Patient");
        saveButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        saveButton.setForeground(Color.BLACK);
        saveButton.setBackground(PRIMARY_COLOR);
        saveButton.setFocusPainted(false);
        saveButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        saveButton.setPreferredSize(new Dimension(130, 36));
        saveButton.setBorder(new RoundedBorder(8, PRIMARY_COLOR, 1));
        saveButton.addActionListener(e -> savePatient());

        footerPanel.add(clearButton);
        footerPanel.add(saveButton);
        rootPanel.add(footerPanel, BorderLayout.SOUTH);

        add(rootPanel);
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent component) {
        gbc.gridy = row;

        gbc.gridx = 0;
        gbc.weightx = 0.32;
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(TEXT_DARK);
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.68;
        panel.add(component, gbc);
    }

    private PlaceholderTextField createStyledPlaceholderField(String placeholder) {
        PlaceholderTextField field = new PlaceholderTextField(placeholder);
        styleComponent(field);
        return field;
    }

    private void styleComponent(JComponent comp) {
        comp.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        comp.setPreferredSize(new Dimension(comp.getPreferredSize().width, 34));
        comp.setBorder(new CompoundBorder(
                new RoundedBorder(8, BORDER_COLOR, 1),
                new EmptyBorder(4, 10, 4, 10)
        ));
    }

    /**
     * Header Search Action Logic to autofill patient details if found or alert if not found.
     */
    private void performPatientSearch() {
        String searchNo = searchPatientField.getText().trim();
        if (searchNo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Patient Number to search.", "Search Warning", JOptionPane.WARNING_MESSAGE);
            searchPatientField.requestFocus();
            return;
        }

        try {
            Patient p = service.getPatientByNumber(searchNo);
            if (p != null) {
                // Populate all fields
                patientNumberField.setText(safe(p.getPatientNumber()));
                firstNameField.setText(safe(p.getFirstName()));
                lastNameField.setText(safe(p.getLastName()));
                ageField.setText(String.valueOf(p.getAge()));
                phoneField.setText(safe(p.getPhone()));
                emailField.setText(safe(p.getEmail()));
                addressField.setText(safe(p.getAddress()));
                bloodGroupField.setText(safe(p.getBloodGroup()));

                // Gender Selection
                if (p.getGender() != null) {
                    genderBox.setSelectedItem(p.getGender());
                }

                // Date of birth parse
                if (p.getDateOfBirth() != null && !p.getDateOfBirth().isEmpty()) {
                    try {
                        Date dobDate = new SimpleDateFormat("yyyy-MM-dd").parse(p.getDateOfBirth());
                        dobSpinner.setValue(dobDate);
                    } catch (Exception ignored) {}
                }

                // Assigned Doctor Match
                if (p.getDoctorName() != null && !p.getDoctorName().isEmpty()) {
                    for (int i = 0; i < doctorBox.getItemCount(); i++) {
                        User doc = doctorBox.getItemAt(i);
                        if (doc != null && doc.getFullName() != null && doc.getFullName().equalsIgnoreCase(p.getDoctorName())) {
                            doctorBox.setSelectedIndex(i);
                            break;
                        }
                    }
                } else {
                    doctorBox.setSelectedIndex(0);
                }

                JOptionPane.showMessageDialog(this, "Patient record found and loaded for update!", "Record Loaded", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "No patient found with Patient Number: '" + searchNo + "'", "Patient Not Found", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error querying patient: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetForm() {
        searchPatientField.setText("");
        patientNumberField.setText("");
        firstNameField.setText("");
        lastNameField.setText("");
        ageField.setText("");
        phoneField.setText("");
        emailField.setText("");
        addressField.setText("");
        bloodGroupField.setText("");

        genderBox.setSelectedIndex(0);
        doctorBox.setSelectedIndex(0);

        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -1);
        dobSpinner.setValue(cal.getTime());
    }

    private void loadDoctors() {
        try {
            List<User> doctors = service.getDoctors();
            doctorBox.removeAllItems();

            doctorBox.addItem(null);
            if (doctors != null) {
                for (User doctor : doctors) {
                    doctorBox.addItem(doctor);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Unable to load doctors list.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void savePatient() {
        String patientNumber = patientNumberField.getText().trim();
        String firstName     = firstNameField.getText().trim();
        String lastName      = lastNameField.getText().trim();
        String ageText       = ageField.getText().trim();
        String phone         = phoneField.getText().trim();
        String email         = emailField.getText().trim();

        // --- FIELD VALIDATIONS ---

        if (patientNumber.isEmpty()) {
            showWarning("Patient Number is required.", patientNumberField);
            return;
        }

        if (firstName.isEmpty()) {
            showWarning("First Name cannot be empty.", firstNameField);
            return;
        }

        int age = 0;
        if (ageText.isEmpty()) {
            showWarning("Age is required.", ageField);
            return;
        }
        try {
            age = Integer.parseInt(ageText);
            if (age < 0 || age > 120) {
                showWarning("Please enter a valid age between 0 and 120.", ageField);
                return;
            }
        } catch (NumberFormatException e) {
            showWarning("Age must be a valid integer number.", ageField);
            return;
        }

        // Strictly check DOB: Cannot be today or in the future
        Date selectedDate = (Date) dobSpinner.getValue();
        Date today = truncateTime(new Date());
        Date chosenDate = truncateTime(selectedDate);

        if (selectedDate == null || chosenDate.compareTo(today) >= 0) {
            showWarning("Date of Birth cannot be today's date or a future date.", dobSpinner);
            return;
        }

        if (phone.isEmpty()) {
            showWarning("Phone number is required.", phoneField);
            return;
        } else if (!phone.matches(PHONE_REGEX)) {
            showWarning("Invalid phone number format.\nMust start with +959 or 09 followed by 9 digits.\nExample: +959123456789 or 09123456789", phoneField);
            return;
        }

        if (!email.isEmpty() && !email.matches(EMAIL_REGEX)) {
            showWarning("Please enter a valid email address (e.g. user@example.com).", emailField);
            return;
        }

        // --- PERSISTENCE LOGIC ---

        try {
            Patient existing = service.getPatientByNumber(patientNumber);

            if (existing != null) {
                User selectedDoctor = (User) doctorBox.getSelectedItem();

                // Update fields
                existing.setFirstName(firstName);
                existing.setLastName(lastName);
                existing.setGender(genderBox.getSelectedItem() != null ? genderBox.getSelectedItem().toString() : "Other");
                existing.setAge(age);
                existing.setDateOfBirth(new SimpleDateFormat("yyyy-MM-dd").format(selectedDate));
                existing.setPhone(phone);
                existing.setEmail(email);
                existing.setAddress(addressField.getText().trim());
                existing.setBloodGroup(bloodGroupField.getText().trim());
                existing.setDoctorName(selectedDoctor != null ? selectedDoctor.getFullName() : null);

                boolean updated = service.updatePatient(existing); // Assuming service handles insert or update cleanly

                if (updated) {
                    JOptionPane.showMessageDialog(this, "Existing patient details updated successfully!", "Update Success", JOptionPane.INFORMATION_MESSAGE);
                    resetForm();
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Unable to update existing patient record.", "Error", JOptionPane.ERROR_MESSAGE);
                }
                return;
            }

            // New Patient Construction
            Patient patient = new Patient();
            patient.setPatientNumber(patientNumber);
            patient.setFirstName(firstName);
            patient.setLastName(lastName);
            patient.setGender(genderBox.getSelectedItem() != null ? genderBox.getSelectedItem().toString() : "Other");
            patient.setAge(age);
            patient.setDateOfBirth(new SimpleDateFormat("yyyy-MM-dd").format(selectedDate));
            patient.setPhone(phone);
            patient.setEmail(email);
            patient.setAddress(addressField.getText().trim());
            patient.setBloodGroup(bloodGroupField.getText().trim());

            User selectedDoctor = (User) doctorBox.getSelectedItem();
            patient.setDoctorName(selectedDoctor != null ? selectedDoctor.getFullName() : null);

            boolean result = service.addPatient(patient);

            if (result) {
                StringBuilder message = new StringBuilder("Patient added successfully.");
                if (selectedDoctor != null) {
                    message.append("\n\nAssigned Doctor: ").append(selectedDoctor.getFullName())
                           .append("\nDepartment: ").append(selectedDoctor.getDepartment());
                }
                JOptionPane.showMessageDialog(this, message.toString(), "Success", JOptionPane.INFORMATION_MESSAGE);

                resetForm();
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add patient.", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "An error occurred:\n" + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Date truncateTime(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    private void showWarning(String message, JComponent targetComponent) {
        JOptionPane.showMessageDialog(this, message, "Validation Warning", JOptionPane.WARNING_MESSAGE);
        if (targetComponent != null) {
            targetComponent.requestFocus();
        }
    }

    private String safe(String str) {
        return str == null ? "" : str;
    }

    // Inner class for rendering text placeholders cleanly
    private static class PlaceholderTextField extends JTextField {
        private String placeholder;

        public PlaceholderTextField(String placeholder) {
            this.placeholder = placeholder;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            if (getText().isEmpty() && placeholder != null) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(160, 174, 192));
                g2.setFont(getFont().deriveFont(Font.ITALIC));

                Insets insets = getInsets();
                FontMetrics fm = g2.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();

                g2.drawString(placeholder, insets.left, y);
                g2.dispose();
            }
        }
    }

    // Helper Rounded Border Component
    private static class RoundedBorder extends AbstractBorder {
        private final int radius;
        private final Color color;
        private final int thickness;

        RoundedBorder(int radius, Color color, int thickness) {
            this.radius = radius;
            this.color = color;
            this.thickness = thickness;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(thickness));
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(thickness, thickness, thickness, thickness);
        }
    }
}
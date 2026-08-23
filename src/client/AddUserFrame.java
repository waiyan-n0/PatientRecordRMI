package client;

import shared.PatientService;
import shared.User;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.regex.Pattern;

public class AddUserFrame extends JFrame {

    private final PatientService service;
    private User editingUser;

    private JTextField fullNameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JComboBox<String> roleBox;
    private JComboBox<String> departmentBox;
    private ActionListener departmentListener;
    private JButton saveButton;

    private static final String ADD_NEW_DEPT_OPTION = "+ Add New Department...";

    // Standard Case-Insensitive Email Validation Pattern
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$",
            Pattern.CASE_INSENSITIVE
    );

    // Color Palette
    private static final Color SIDEBAR_BG     = new Color(30, 27, 75);
    private static final Color FORM_BG        = new Color(255, 255, 255);
    private static final Color ACCENT_PRIMARY = new Color(79, 70, 229);
    private static final Color ACCENT_HOVER   = new Color(67, 56, 202);
    private static final Color TEXT_PRIMARY   = new Color(15, 23, 42);
    private static final Color TEXT_MUTED     = new Color(100, 116, 139);
    private static final Color BORDER_DEFAULT = new Color(203, 213, 225);
    private static final Color BORDER_FOCUS   = new Color(79, 70, 229);
    private static final Color DISABLED_BG    = new Color(241, 245, 249);

    public AddUserFrame(PatientService service) {
        this(service, null);
    }

    public AddUserFrame(PatientService service, User targetUser) {
        this.service = service;
        this.editingUser = targetUser;

        setTitle(editingUser == null ? "Create Account" : "Edit Account");
        setSize(580, 440);
        setMinimumSize(new Dimension(540, 420));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        createUI();
        loadExistingDepartments();

        if (editingUser != null) {
            populateFields(editingUser);
        }

        setVisible(true);
    }

    private void createUI() {
        JPanel mainContainer = new JPanel(new BorderLayout());

        // 1. Sidebar Panel
        JPanel sidebar = new JPanel(new GridBagLayout());
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(180, 0));
        sidebar.setBorder(new EmptyBorder(24, 20, 24, 20));

        GridBagConstraints sgbc = new GridBagConstraints();
        sgbc.gridx = 0;
        sgbc.anchor = GridBagConstraints.NORTHWEST;
        sgbc.weightx = 1.0;

        JLabel titleLabel = new JLabel("User");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        sidebar.add(titleLabel, sgbc);

        JLabel subTitleLabel = new JLabel("Management");
        subTitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        subTitleLabel.setForeground(new Color(199, 210, 254));
        sidebar.add(subTitleLabel, sgbc);

        String descText = editingUser == null 
                ? "Register new hospital staff and assign roles." 
                : "Update existing staff account details.";
        JLabel descLabel = new JLabel("<html><body style='width: 120px;'>" + descText + "</body></html>");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        descLabel.setForeground(new Color(165, 180, 252));
        sgbc.weighty = 1.0;
        sgbc.insets = new Insets(20, 0, 0, 0);
        sidebar.add(descLabel, sgbc);

        // 2. Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(FORM_BG);
        formPanel.setBorder(new EmptyBorder(20, 24, 20, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;
        gbc.insets = new Insets(4, 0, 4, 0);

        fullNameField = createStyledTextField("Full Name");
        formPanel.add(createLabeledField("Full Name *", fullNameField), gbc);

        emailField = createStyledTextField("Email");
        formPanel.add(createLabeledField("Email", emailField), gbc);

        passwordField = new JPasswordField();
        styleInputField(passwordField);
        String passLabel = editingUser == null ? "Password *" : "Password (leave blank to keep unchanged)";
        formPanel.add(createLabeledField(passLabel, passwordField), gbc);

        roleBox = new JComboBox<>(new String[]{"Doctor", "Receptionist", "Admin"});
        styleInputField(roleBox);
        roleBox.setBackground(Color.WHITE);
        roleBox.addActionListener(e -> updateDepartmentState());
        formPanel.add(createLabeledField("System Role", roleBox), gbc);

        departmentBox = new JComboBox<>(new DefaultComboBoxModel<>());
        styleInputField(departmentBox);
        departmentBox.setBackground(Color.WHITE);

        departmentListener = e -> handleDepartmentSelection();
        departmentBox.addActionListener(departmentListener);

        formPanel.add(createLabeledField("Department", departmentBox), gbc);

        // Action Buttons
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionPanel.setOpaque(false);

        JButton cancelButton = new JButton("Cancel");
        styleSecondaryButton(cancelButton);
        cancelButton.addActionListener(e -> dispose());

        saveButton = new JButton(editingUser == null ? "Save" : "Update");
        stylePrimaryButton(saveButton);
        saveButton.addActionListener(e -> saveUser());

        actionPanel.add(cancelButton);
        actionPanel.add(saveButton);

        gbc.insets = new Insets(16, 0, 0, 0);
        formPanel.add(actionPanel, gbc);

        mainContainer.add(sidebar, BorderLayout.WEST);
        mainContainer.add(formPanel, BorderLayout.CENTER);

        add(mainContainer);

        getRootPane().setDefaultButton(saveButton);
        updateDepartmentState();
    }

    private void populateFields(User user) {
        if (user.getFullName() != null) {
            fullNameField.setText(user.getFullName());
        }
        if (user.getUsername() != null) {
            emailField.setText(user.getUsername());
        }
        if (user.getRole() != null) {
            roleBox.setSelectedItem(user.getRole());
        }

        updateDepartmentState();

        if ("Doctor".equalsIgnoreCase(user.getRole()) && user.getDepartment() != null) {
            departmentBox.setSelectedItem(user.getDepartment());
        }
    }

    private void loadExistingDepartments() {
        departmentBox.removeActionListener(departmentListener);

        DefaultComboBoxModel<String> model = (DefaultComboBoxModel<String>) departmentBox.getModel();
        model.removeAllElements();

        try {
            if (service != null) {
                List<String> departments = service.getDepartments();
                if (departments != null && !departments.isEmpty()) {
                    for (String dept : departments) {
                        model.addElement(dept);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Exception in loadExistingDepartments:");
            e.printStackTrace();
        }

        model.addElement(ADD_NEW_DEPT_OPTION);

        if (model.getSize() > 0) {
            departmentBox.setSelectedIndex(0);
        }

        departmentBox.addActionListener(departmentListener);
    }

    private JPanel createLabeledField(String labelText, JComponent input) {
        JPanel container = new JPanel(new BorderLayout(0, 3));
        container.setOpaque(false);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        label.setForeground(TEXT_MUTED);

        container.add(label, BorderLayout.NORTH);
        container.add(input, BorderLayout.CENTER);
        return container;
    }

    private JTextField createStyledTextField(String placeholder) {
        JTextField field = new JTextField();
        styleInputField(field);
        return field;
    }

    private void styleInputField(JComponent comp) {
        comp.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        comp.setPreferredSize(new Dimension(comp.getPreferredSize().width, 34));

        Border roundedBorder = BorderFactory.createLineBorder(BORDER_DEFAULT, 1, true);

        if (comp instanceof JTextField) {
            comp.setBorder(new CompoundBorder(roundedBorder, new EmptyBorder(0, 8, 0, 8)));

            comp.addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    comp.setBorder(new CompoundBorder(
                            BorderFactory.createLineBorder(BORDER_FOCUS, 1, true),
                            new EmptyBorder(0, 8, 0, 8)
                    ));
                }

                @Override
                public void focusLost(FocusEvent e) {
                    comp.setBorder(new CompoundBorder(roundedBorder, new EmptyBorder(0, 8, 0, 8)));
                }
            });
        } else if (comp instanceof JComboBox) {
            comp.setBorder(roundedBorder);
        }
    }

    private void stylePrimaryButton(JButton button) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(ACCENT_PRIMARY);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(100, 34));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button.isEnabled()) button.setBackground(ACCENT_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (button.isEnabled()) button.setBackground(ACCENT_PRIMARY);
            }
        });
    }

    private void styleSecondaryButton(JButton button) {
        button.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        button.setForeground(TEXT_PRIMARY);
        button.setBackground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(BORDER_DEFAULT, 1, true));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(80, 34));
    }

    private void updateDepartmentState() {
        String role = (String) roleBox.getSelectedItem();
        boolean isDoctor = "Doctor".equalsIgnoreCase(role);

        departmentBox.setEnabled(isDoctor);
        departmentBox.setBackground(isDoctor ? Color.WHITE : DISABLED_BG);
    }

    private void handleDepartmentSelection() {
        String selected = (String) departmentBox.getSelectedItem();

        if (selected == null || !ADD_NEW_DEPT_OPTION.equals(selected)) {
            return;
        }

        String newDept = JOptionPane.showInputDialog(
                this,
                "Enter new department name:",
                "Add Department",
                JOptionPane.PLAIN_MESSAGE
        );

        if (newDept != null && !newDept.trim().isEmpty()) {
            String formattedDept = newDept.trim();
            DefaultComboBoxModel<String> model = (DefaultComboBoxModel<String>) departmentBox.getModel();
            int existingIndex = model.getIndexOf(formattedDept);

            if (existingIndex != -1) {
                departmentBox.setSelectedIndex(existingIndex);
            } else {
                try {
                    boolean success = service.addDepartment(formattedDept);
                    if (success) {
                        int insertIndex = model.getSize() - 1;
                        model.insertElementAt(formattedDept, insertIndex);
                        departmentBox.setSelectedIndex(insertIndex);
                    } else {
                        JOptionPane.showMessageDialog(this, "Could not add department.", "Error", JOptionPane.ERROR_MESSAGE);
                        departmentBox.setSelectedIndex(0);
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Error connecting to server.", "Error", JOptionPane.ERROR_MESSAGE);
                    departmentBox.setSelectedIndex(0);
                }
            }
        } else {
            departmentBox.setSelectedIndex(0);
        }
    }

    private void saveUser() {
        try {
            String fullName = fullNameField.getText().trim();
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            String role = (String) roleBox.getSelectedItem();
            String department = (String) departmentBox.getSelectedItem();

            if (fullName.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all required fields.", "Validation Warning", JOptionPane.WARNING_MESSAGE);
                emailField.requestFocus();
                return;
            }

            // Email Format Check
            if (!EMAIL_PATTERN.matcher(email).matches()) {
                JOptionPane.showMessageDialog(this, 
                        "Please enter a valid email format.\nExample: user@example.com", 
                        "Invalid Email Format", 
                        JOptionPane.WARNING_MESSAGE);
                emailField.requestFocus();
                return;
            }

            // Password Check for new users
            if (editingUser == null && password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a password.", "Validation Warning", JOptionPane.WARNING_MESSAGE);
                passwordField.requestFocus();
                return;
            }

            if ("Doctor".equalsIgnoreCase(role) && (department == null || ADD_NEW_DEPT_OPTION.equals(department))) {
                JOptionPane.showMessageDialog(this, "Please select a valid department for Doctor accounts.", "Validation Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            boolean isEditMode = (editingUser != null);
            User user = isEditMode ? editingUser : new User();

            user.setFullName(fullName);
            user.setUsername(email);
            if (!password.isEmpty()) {
                user.setPassword(password);
            }
            user.setRole(role);
            user.setDepartment("Doctor".equalsIgnoreCase(role) ? department : null);

            boolean result = isEditMode ? service.updateUser(user) : service.addUser(user);

            if (result) {
                String successMsg = isEditMode ? "User updated successfully." : "User registered successfully.";
                JOptionPane.showMessageDialog(this, successMsg, "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                String errorMsg = isEditMode ? "Failed to update account." : "Failed to create account.";
                JOptionPane.showMessageDialog(this, errorMsg, "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "System Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
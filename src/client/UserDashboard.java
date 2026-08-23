package client;

import shared.Patient;
import shared.PatientService;
import shared.User;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class UserDashboard extends JFrame {

    private final PatientService service;
    private User user;
    private final boolean isReceptionist;
    private final boolean isDoctor;

    private JPanel rightContentPanel;
    private JLabel currentViewTitle;
    private JLabel roleBadge;

    // Email Regex Pattern
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    // --- Color Palette ---
    private final Color PRIMARY_COLOR = new Color(37, 99, 235);    // Blue Accent
    private final Color PRIMARY_HOVER = new Color(29, 78, 216);
    private final Color BG_COLOR      = new Color(248, 250, 252);  // Slate 50
    private final Color CARD_BG       = Color.WHITE;
    private final Color TEXT_DARK     = new Color(15, 23, 42);      // Slate 900
    private final Color TEXT_MUTED    = new Color(100, 116, 139);  // Slate 500
    private final Color BORDER_COLOR  = new Color(226, 232, 240);  // Slate 200
    private final Color DANGER_COLOR  = new Color(225, 29, 72);    // Rose Accent
    private final Color DANGER_HOVER  = new Color(190, 18, 60);
    private final Color ACCENT_GREEN  = new Color(16, 185, 129);   // Emerald
    private final Color ACCENT_PURPLE = new Color(139, 92, 246);   // Purple

    public UserDashboard(PatientService service, User user) {
        this.service = service;
        this.user = user;
        this.isReceptionist = user.getRole() != null && user.getRole().equalsIgnoreCase("Receptionist");
        this.isDoctor = user.getRole() != null && user.getRole().equalsIgnoreCase("Doctor");

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        setTitle(user.getRole() + " Dashboard - Patient Records Management System ");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(950, 600));

        createUI();
        
        showDashboardView();

        setVisible(true);
    }

    private void createUI() {
        JPanel rootPanel = new JPanel(new BorderLayout(16, 16));
        rootPanel.setBackground(BG_COLOR);
        rootPanel.setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel headerPanel = createHeaderPanel();

        JPanel bodyContainer = new JPanel(new BorderLayout(16, 0));
        bodyContainer.setOpaque(false);

        JPanel leftSidebar = createLeftSidebar();

        JPanel mainWorkspace = createRightWorkspace();

        bodyContainer.add(leftSidebar, BorderLayout.WEST);
        bodyContainer.add(mainWorkspace, BorderLayout.CENTER);

        rootPanel.add(headerPanel, BorderLayout.NORTH);
        rootPanel.add(bodyContainer, BorderLayout.CENTER);

        add(rootPanel);
    }

    private JPanel createLeftSidebar() {
        JPanel sidebar = new JPanel(new GridBagLayout());
        sidebar.setOpaque(false);
        sidebar.setPreferredSize(new Dimension(240, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        // Navigation Buttons
        CompactNavButton btnDashboard  = new CompactNavButton("Dashboard", PRIMARY_COLOR, PRIMARY_HOVER);
        CompactNavButton btnAddPatient = new CompactNavButton("Add / Register Patient", PRIMARY_COLOR, PRIMARY_HOVER);
        CompactNavButton btnLogout     = new CompactNavButton("Logout", DANGER_COLOR, DANGER_HOVER);

        int gridy = 0;
        gbc.gridy = gridy++; gbc.insets = new Insets(0, 0, 8, 0);
        sidebar.add(btnDashboard, gbc);

        // Include Search Patient button ONLY if NOT a Doctor and NOT a Receptionist
        if (!isDoctor && !isReceptionist) {
            CompactNavButton btnSearch = new CompactNavButton("Search Patient", PRIMARY_COLOR, PRIMARY_HOVER);
            gbc.gridy = gridy++; gbc.insets = new Insets(0, 0, 8, 0);
            sidebar.add(btnSearch, gbc);

            btnSearch.addActionListener(e -> {
                JFrame frame = new SearchPatientFrame(service, user);
                embedOrShowFrame(frame, "Search Patient Records");
            });
        }

        gbc.gridy = gridy++; gbc.insets = new Insets(0, 0, 0, 0);
        sidebar.add(btnAddPatient, gbc);

        if (!isReceptionist) {
            btnAddPatient.setEnabled(false);
            btnAddPatient.setToolTipText("Only Receptionist can add/register patients.");
        }

        // Vertical Spacer
        gbc.gridy = gridy++; gbc.weighty = 1.0;
        sidebar.add(Box.createGlue(), gbc);

        // Logout placement
        gbc.gridy = gridy; gbc.weighty = 0.0; gbc.insets = new Insets(0, 0, 0, 0);
        sidebar.add(btnLogout, gbc);

        // Action Listeners
        btnDashboard.addActionListener(e -> showDashboardView());

        btnAddPatient.addActionListener(e -> {
            if (isReceptionist) {
                JFrame frame = new AddPatientFrame(service, user);
                embedOrShowFrame(frame, "Add / Register Patient");
            }
        });

        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame(service);
        });

        return sidebar;
    }

    private JPanel createRightWorkspace() {
        JPanel container = new JPanel(new BorderLayout(0, 12));
        container.setOpaque(false);

        currentViewTitle = new JLabel("Workspace");
        currentViewTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        currentViewTitle.setForeground(TEXT_DARK);

        rightContentPanel = new JPanel(new BorderLayout());
        rightContentPanel.setBackground(CARD_BG);
        rightContentPanel.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(12, BORDER_COLOR, 1),
                new EmptyBorder(16, 16, 16, 16)
        ));

        container.add(currentViewTitle, BorderLayout.NORTH);
        container.add(rightContentPanel, BorderLayout.CENTER);

        return container;
    }

    private void showDashboardView() {
        currentViewTitle.setText("Dashboard Overview");
        rightContentPanel.removeAll();

        JPanel dashboardPanel = new JPanel(new BorderLayout(0, 16));
        dashboardPanel.setOpaque(false);

        // Fetch data
        List<Patient> allPatients = null;
        List<Patient> assignedPatients = new ArrayList<>();
        String doctorName = user.getFullName() != null ? user.getFullName().trim() : "";

        try {
            allPatients = service.getAllPatients();
            if (allPatients != null && !isReceptionist) {
                for (Patient p : allPatients) {
                    if (p.getDoctorName() != null && !p.getDoctorName().trim().isEmpty()) {
                        if (p.getDoctorName().trim().equalsIgnoreCase(doctorName)) {
                            assignedPatients.add(p);
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // --- 1. Top Metrics Section ---
        int gridCols = isReceptionist ? 1 : (isDoctor ? 3 : 2);
        JPanel statsPanel = new JPanel(new GridLayout(1, gridCols, 16, 0));
        statsPanel.setOpaque(false);

        if (!isReceptionist) {
            statsPanel.add(createMetricCard("Assigned Patients to You", String.valueOf(assignedPatients.size()), PRIMARY_COLOR));
        }

        if (isDoctor) {
            String deptName = (user.getDepartment() != null && !user.getDepartment().trim().isEmpty()) 
                              ? user.getDepartment() : "General";
            statsPanel.add(createMetricCard("Department", deptName, ACCENT_PURPLE));
        }

        statsPanel.add(createMetricCard("Total System Patients", String.valueOf(allPatients != null ? allPatients.size() : 0), ACCENT_GREEN));

        // --- 2. Patients Section Header ---
        JPanel sectionHeader = new JPanel(new BorderLayout(12, 0));
        sectionHeader.setOpaque(false);

        JLabel sectionTitle = new JLabel(isReceptionist ? "All Patients List" : "Assigned Patients List");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        sectionTitle.setForeground(TEXT_DARK);

        PlaceholderTextField searchField = new PlaceholderTextField("Search patients...");
        searchField.setPreferredSize(new Dimension(240, 34));
        styleField(searchField);

        sectionHeader.add(sectionTitle, BorderLayout.WEST);
        sectionHeader.add(searchField, BorderLayout.EAST);

        // --- 3. Table Setup ---
        List<Patient> displayedPatients = isReceptionist ? (allPatients != null ? allPatients : new ArrayList<>()) : assignedPatients;

        Object[] columnNames = isReceptionist ? 
                new Object[]{"Patient No", "Name", "Gender", "Age", "Phone", "Doctor", "Blood Group"} :
                new Object[]{"Patient No", "Name", "Gender", "Age", "Phone", "Blood Group"};

        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        for (Patient p : displayedPatients) {
            if (isReceptionist) {
                tableModel.addRow(new Object[]{
                        safe(p.getPatientNumber()),
                        safe(p.getFirstName()) + " " + safe(p.getLastName()),
                        safe(p.getGender()),
                        p.getAge(),
                        safe(p.getPhone()),
                        safe(p.getDoctorName()),
                        safe(p.getBloodGroup())
                });
            } else {
                tableModel.addRow(new Object[]{
                        safe(p.getPatientNumber()),
                        safe(p.getFirstName()) + " " + safe(p.getLastName()),
                        safe(p.getGender()),
                        p.getAge(),
                        safe(p.getPhone()),
                        safe(p.getBloodGroup())
                });
            }
        }

        JTable table = new JTable(tableModel);
        table.setRowHeight(34);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(241, 245, 249));

        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(241, 245, 249));
        table.getTableHeader().setForeground(TEXT_DARK);

        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { filter(); }

            @Override
            public void removeUpdate(DocumentEvent e) { filter(); }

            @Override
            public void changedUpdate(DocumentEvent e) { filter(); }

            private void filter() {
                String text = searchField.getText().trim();
                if (text.isEmpty()) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
                }
            }
        });

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() != -1) {
                    viewSelectedPatientDetails(table);
                }
            }
        });

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        tableScroll.getViewport().setBackground(Color.WHITE);

        // --- Action Footer ---
        JPanel actionFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        actionFooter.setOpaque(false);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        refreshBtn.setForeground(TEXT_DARK);
        refreshBtn.setBackground(CARD_BG);
        refreshBtn.setFocusPainted(false);
        refreshBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        refreshBtn.setPreferredSize(new Dimension(100, 36));
        refreshBtn.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(8, BORDER_COLOR, 1),
                new EmptyBorder(4, 12, 4, 12)
        ));
        refreshBtn.setToolTipText("Reload patient data from service");
        refreshBtn.addActionListener(e -> showDashboardView());

        JButton viewDetailsBtn = new JButton("View Patient");
        viewDetailsBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        viewDetailsBtn.setForeground(Color.BLACK);
        viewDetailsBtn.setBackground(PRIMARY_COLOR);
        viewDetailsBtn.setFocusPainted(false);
        viewDetailsBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        viewDetailsBtn.setPreferredSize(new Dimension(130, 36));
        viewDetailsBtn.setBorder(new RoundedBorder(8, PRIMARY_COLOR, 1));
        viewDetailsBtn.addActionListener(e -> viewSelectedPatientDetails(table));

        actionFooter.add(refreshBtn);
        actionFooter.add(viewDetailsBtn);

        JPanel contentBody = new JPanel(new BorderLayout(0, 8));
        contentBody.setOpaque(false);
        contentBody.add(sectionHeader, BorderLayout.NORTH);
        contentBody.add(tableScroll, BorderLayout.CENTER);
        contentBody.add(actionFooter, BorderLayout.SOUTH);

        dashboardPanel.add(statsPanel, BorderLayout.NORTH);
        dashboardPanel.add(contentBody, BorderLayout.CENTER);

        rightContentPanel.add(dashboardPanel, BorderLayout.CENTER);
        rightContentPanel.revalidate();
        rightContentPanel.repaint();
    }

    private void viewSelectedPatientDetails(JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a patient from the table first.",
                    "Selection Required",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);
        String patientNum = (String) table.getModel().getValueAt(modelRow, 0);

        try {
            Patient patient = service.getPatientByNumber(patientNum);
            if (patient != null) {
                new PatientDetailFrame(service, patient, user);
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Could not retrieve details for patient number: " + patientNum,
                        "Patient Not Found",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Error loading patient details: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private JPanel createMetricCard(String title, String value, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(8, 4)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(BORDER_COLOR);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);

                g2.setColor(accentColor);
                g2.fillRoundRect(0, 0, getWidth(), 5, 12, 12);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(14, 16, 14, 16));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        titleLbl.setForeground(TEXT_MUTED);

        JLabel valLbl = new JLabel(value);
        valLbl.setFont(new Font("Segoe UI", Font.BOLD, isDoctor && value.length() > 10 ? 18 : 24));
        valLbl.setForeground(TEXT_DARK);

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valLbl, BorderLayout.CENTER);

        return card;
    }

    private void embedOrShowFrame(JFrame targetFrame, String title) {
        currentViewTitle.setText(title);
        rightContentPanel.removeAll();

        Container content = targetFrame.getContentPane();
        targetFrame.dispose();

        rightContentPanel.add(content, BorderLayout.CENTER);
        rightContentPanel.revalidate();
        rightContentPanel.repaint();
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JPanel leftHeader = new JPanel();
        leftHeader.setLayout(new BoxLayout(leftHeader, BoxLayout.Y_AXIS));
        leftHeader.setOpaque(false);
        JLabel welcomeLabel = new JLabel();
        if(user.getRole().equalsIgnoreCase("doctor")) {
            welcomeLabel = new JLabel("Welcome - Dr." + user.getFullName());
        }else {
            welcomeLabel = new JLabel("Welcome - " + user.getFullName());
        }
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        welcomeLabel.setForeground(TEXT_DARK);

        roleBadge = new JLabel(getRoleBadgeText());
        roleBadge.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        roleBadge.setForeground(TEXT_MUTED);

        JButton btnEditProfile = new JButton("Edit (Email / Password)");
        btnEditProfile.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnEditProfile.setForeground(PRIMARY_COLOR);
        btnEditProfile.setBackground(CARD_BG);
        btnEditProfile.setFocusPainted(false);
        btnEditProfile.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnEditProfile.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(6, BORDER_COLOR, 1),
                new EmptyBorder(3, 8, 3, 8)
        ));
        btnEditProfile.addActionListener(e -> showEditProfileDialog());

        leftHeader.add(welcomeLabel);
        leftHeader.add(Box.createRigidArea(new Dimension(0, 2)));
        leftHeader.add(roleBadge);
        leftHeader.add(Box.createRigidArea(new Dimension(0, 6)));
        leftHeader.add(btnEditProfile);

        JLabel timeLabel = new JLabel();
        timeLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        timeLabel.setForeground(TEXT_MUTED);
        timeLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE, MMM dd yyyy  hh:mm:ss a");
        Timer timer = new Timer(1000, e -> timeLabel.setText(LocalDateTime.now().format(formatter)));
        timer.setInitialDelay(0);
        timer.start();

        headerPanel.add(leftHeader, BorderLayout.WEST);
        headerPanel.add(timeLabel, BorderLayout.EAST);

        return headerPanel;
    }

    private String getRoleBadgeText() {
        StringBuilder roleText = new StringBuilder("User: ").append(user.getFullName())
                .append("  |  Email: ").append(user.getUsername())
                .append("  |  Role: ").append(user.getRole());
        if (isDoctor && user.getDepartment() != null && !user.getDepartment().trim().isEmpty()) {
            roleText.append("  |  Dept: ").append(user.getDepartment());
        }
        return roleText.toString();
    }

    // =========================
    // EDIT PROFILE DIALOG
    // =========================
    private void showEditProfileDialog() {
        JDialog dialog = new JDialog(this, "Edit My Profile", true);
        dialog.setSize(400, 320);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(CARD_BG);
        content.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        int row = 0;

        // Title
        JLabel dialogTitle = new JLabel("Update Email & Password");
        dialogTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        dialogTitle.setForeground(TEXT_DARK);
        gbc.gridy = row++; gbc.gridwidth = 2;
        content.add(dialogTitle, gbc);

        gbc.gridwidth = 1;

        // Email (Username) Field
        JLabel emailLbl = new JLabel("Email :");
        emailLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        emailLbl.setForeground(TEXT_MUTED);

        JTextField emailTxt = new JTextField(user.getUsername());
        styleField(emailTxt);

        gbc.gridy = row; gbc.gridx = 0;
        content.add(emailLbl, gbc);
        gbc.gridx = 1;
        content.add(emailTxt, gbc);
        row++;

        // Password Field
        JLabel pwdLbl = new JLabel("New Password:");
        pwdLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        pwdLbl.setForeground(TEXT_MUTED);

        JPasswordField pwdTxt = new JPasswordField();
        styleField(pwdTxt);

        gbc.gridy = row; gbc.gridx = 0;
        content.add(pwdLbl, gbc);
        gbc.gridx = 1;
        content.add(pwdTxt, gbc);
        row++;

        // Confirm Password Field
        JLabel confirmPwdLbl = new JLabel("Confirm Password:");
        confirmPwdLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        confirmPwdLbl.setForeground(TEXT_MUTED);

        JPasswordField confirmPwdTxt = new JPasswordField();
        styleField(confirmPwdTxt);

        gbc.gridy = row; gbc.gridx = 0;
        content.add(confirmPwdLbl, gbc);
        gbc.gridx = 1;
        content.add(confirmPwdTxt, gbc);
        row++;

        // Action Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        cancelBtn.addActionListener(e -> dialog.dispose());

        JButton saveBtn = new JButton("Save Changes");
        saveBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        saveBtn.setForeground(Color.BLACK);
        saveBtn.setBackground(PRIMARY_COLOR);
        saveBtn.addActionListener(e -> {
            String newEmail = emailTxt.getText().trim();
            String newPwd = new String(pwdTxt.getPassword()).trim();
            String confirmPwd = new String(confirmPwdTxt.getPassword()).trim();

            if (newEmail.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Email cannot be empty.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Email format check using regex
            if (!EMAIL_PATTERN.matcher(newEmail).matches()) {
                JOptionPane.showMessageDialog(dialog, "Please enter a valid email address (e.g., user@example.com).", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!newPwd.isEmpty() && !newPwd.equals(confirmPwd)) {
                JOptionPane.showMessageDialog(dialog, "Passwords do not match.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Keep full name, role, and department intact while updating credentials
            User updatedUser = new User();
            updatedUser.setUserId(user.getUserId());
            updatedUser.setUsername(newEmail);
            updatedUser.setPassword(newPwd.isEmpty() ? user.getPassword() : newPwd);
            updatedUser.setFullName(user.getFullName());
            updatedUser.setRole(user.getRole());
            updatedUser.setDepartment(user.getDepartment());

            try {
                boolean success = service.updateUser(updatedUser);
                if (success) {
                    this.user = updatedUser;
                    roleBadge.setText(getRoleBadgeText());
                    JOptionPane.showMessageDialog(dialog, "Profile updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to update profile.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage(), "Server Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        buttonPanel.add(cancelBtn);
        buttonPanel.add(saveBtn);

        gbc.gridy = row; gbc.gridx = 0; gbc.gridwidth = 2;
        gbc.insets = new Insets(16, 0, 0, 0);
        content.add(buttonPanel, gbc);

        dialog.add(content);
        dialog.setVisible(true);
    }

    private void styleField(JComponent comp) {
        comp.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        comp.setBorder(new CompoundBorder(
                new RoundedBorder(8, BORDER_COLOR, 1),
                new EmptyBorder(4, 10, 4, 10)
        ));
    }

    private String safe(String str) {
        return str == null ? "" : str;
    }

    private class CompactNavButton extends JButton {
        private final Color baseColor;
        private final Color hoverColor;

        public CompactNavButton(String text, Color baseColor, Color hoverColor) {
            super(text);
            this.baseColor = baseColor;
            this.hoverColor = hoverColor;

            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setForeground(TEXT_DARK);
            setPreferredSize(new Dimension(230, 42));
            setHorizontalAlignment(SwingConstants.LEFT);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            setBorder(BorderFactory.createCompoundBorder(
                    new RoundedBorder(8, BORDER_COLOR, 1),
                    new EmptyBorder(10, 16, 10, 16)
            ));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (isEnabled()) {
                        setForeground(baseColor);
                        setBorder(BorderFactory.createCompoundBorder(
                                new RoundedBorder(8, baseColor, 2),
                                new EmptyBorder(9, 15, 9, 15)
                        ));
                        repaint();
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    if (isEnabled()) {
                        setForeground(TEXT_DARK);
                        setBorder(BorderFactory.createCompoundBorder(
                                new RoundedBorder(8, BORDER_COLOR, 1),
                                new EmptyBorder(10, 16, 10, 16)
                        ));
                        repaint();
                    }
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(isEnabled() ? CARD_BG : new Color(241, 245, 249));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);

            if (!isEnabled()) {
                setForeground(TEXT_MUTED);
            } else if (getModel().isRollover()) {
                g2.setColor(hoverColor);
                g2.fillRoundRect(0, 0, 4, getHeight(), 8, 8);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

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
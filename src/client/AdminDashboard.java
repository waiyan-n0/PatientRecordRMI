package client;

import shared.Patient;
import shared.PatientService;
import shared.User;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminDashboard extends JFrame {

    private final PatientService service;
    private final User user;

    private JPanel rightContentPanel;
    private JLabel currentViewTitle;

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
    private final Color ACCENT_PURPLE = new Color(139, 92, 246);   // Violet

    public AdminDashboard(PatientService service, User user) {
        this.service = service;
        this.user = user;

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        setTitle("Admin Dashboard - Patient Records Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Always launch maximized
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(1000, 650));

        createUI();
        
        // Load default Dashboard overview view
        showDashboardOverview();

        setVisible(true);
    }

    private void createUI() {
        JPanel rootPanel = new JPanel(new BorderLayout(16, 16));
        rootPanel.setBackground(BG_COLOR);
        rootPanel.setBorder(new EmptyBorder(16, 20, 16, 20));

        // --- Top Header ---
        JPanel headerPanel = createHeaderPanel();

        // --- Main Body Container ---
        JPanel bodyContainer = new JPanel(new BorderLayout(16, 0));
        bodyContainer.setOpaque(false);

        // Left Sidebar
        JPanel leftSidebar = createLeftSidebar();

        // Right Workspace Container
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

        // --- Action Buttons ---
        CompactNavButton btnDashboard    = new CompactNavButton("Dashboard", PRIMARY_COLOR, PRIMARY_HOVER);
        CompactNavButton btnAddPatient   = new CompactNavButton("Add Patient", PRIMARY_COLOR, PRIMARY_HOVER);
        CompactNavButton btnViewPatients = new CompactNavButton("View All Patients", PRIMARY_COLOR, PRIMARY_HOVER);
        CompactNavButton btnManageUsers  = new CompactNavButton("Manage Users", PRIMARY_COLOR, PRIMARY_HOVER);

        // --- Bottom Logout Button ---
        CompactNavButton btnLogout = new CompactNavButton("Logout", DANGER_COLOR, DANGER_HOVER);

        // Grid Assignments with deliberate vertical gaps
        gbc.gridy = 0; gbc.insets = new Insets(0, 0, 8, 0);
        sidebar.add(btnDashboard, gbc);

        gbc.gridy = 1; gbc.insets = new Insets(0, 0, 8, 0);
        sidebar.add(btnAddPatient, gbc);

        gbc.gridy = 2; gbc.insets = new Insets(0, 0, 8, 0);
        sidebar.add(btnViewPatients, gbc);

        gbc.gridy = 3; gbc.insets = new Insets(0, 0, 0, 0);
        sidebar.add(btnManageUsers, gbc);

        // Spacer to push Logout to the bottom
        gbc.gridy = 4; gbc.weighty = 1.0;
        sidebar.add(Box.createGlue(), gbc);

        // Logout placement
        gbc.gridy = 5; gbc.weighty = 0.0; gbc.insets = new Insets(0, 0, 0, 0);
        sidebar.add(btnLogout, gbc);

        // --- Event Listeners ---
        btnDashboard.addActionListener(e -> showDashboardOverview());

        btnAddPatient.addActionListener(e -> {
            JFrame frame = new AddPatientFrame(service, user);
            embedOrShowFrame(frame, "Add New Patient");
        });

        btnViewPatients.addActionListener(e -> {
            JFrame frame = new AdminPatientTableFrame(service, user);
            embedOrShowFrame(frame, "Patient Records Table");
        });

        btnManageUsers.addActionListener(e -> {
            JFrame frame = new ManageUsersFrame(service, user);
            embedOrShowFrame(frame, "Manage System Users");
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

        // Dynamic Header for Right Content Workspace
        currentViewTitle = new JLabel("System Overview");
        currentViewTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        currentViewTitle.setForeground(TEXT_DARK);

        // Workspace Inner Card Area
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

    // =========================================================
    // DASHBOARD ANALYTICS OVERVIEW (GRAPHS + STATS + RECENT WORKS)
    // =========================================================

    private void showDashboardOverview() {
        currentViewTitle.setText("Dashboard Analytics Overview");
        rightContentPanel.removeAll();

        JPanel overviewPanel = new JPanel(new BorderLayout(0, 16));
        overviewPanel.setOpaque(false);

        // Fetch Data safely from Service
        int totalPatients = 0;
        int totalDoctors  = 0;
        int totalUsers    = 0;
        List<Patient> patientList = null;
        List<User> userList = null;
        List<User> doctorList = null;

        try {
            patientList = service.getAllPatients();
            userList    = service.getAllUsers();
            doctorList  = service.getDoctors();

            totalPatients = (patientList != null) ? patientList.size() : 0;
            totalUsers    = (userList != null) ? userList.size() : 0;
            totalDoctors  = (doctorList != null) ? doctorList.size() : 0;
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 1. TOP STAT CARDS (Grid 1x3)
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 16, 0));
        statsPanel.setOpaque(false);

        statsPanel.add(createMetricCard("Total Doctors", String.valueOf(totalDoctors), ACCENT_PURPLE));
        statsPanel.add(createMetricCard("Total Patients", String.valueOf(totalPatients), PRIMARY_COLOR));
        statsPanel.add(createMetricCard("System Users", String.valueOf(totalUsers), ACCENT_GREEN));

        // 2. CENTER GRAPHS PANEL (Grid 1x3)
        JPanel graphsContainer = new JPanel(new GridLayout(1, 3, 16, 0));
        graphsContainer.setOpaque(false);
        graphsContainer.setPreferredSize(new Dimension(0, 220));

        // Calculate doctor department distribution
        Map<String, Integer> doctorDeptCountMap = new HashMap<>();
        Map<String, String> doctorDeptMap = new HashMap<>();

        if (doctorList != null) {
            for (User doc : doctorList) {
                String dept = (doc.getDepartment() != null && !doc.getDepartment().trim().isEmpty())
                        ? doc.getDepartment().trim() 
                        : "General";

                doctorDeptCountMap.put(dept, doctorDeptCountMap.getOrDefault(dept, 0) + 1);

                if (doc.getFullName() != null) {
                    doctorDeptMap.put(doc.getFullName().trim().toLowerCase(), dept);
                }
            }
        }

        // Calculate patient breakdown per department
        Map<String, Integer> deptPatientCount = new HashMap<>();
        if (patientList != null) {
            for (Patient p : patientList) {
                String docName = p.getDoctorName();
                String dept = "Unassigned";

                if (docName != null && !docName.trim().isEmpty()) {
                    String lookupDept = doctorDeptMap.get(docName.trim().toLowerCase());
                    if (lookupDept != null) {
                        dept = lookupDept;
                    }
                }
                deptPatientCount.put(dept, deptPatientCount.getOrDefault(dept, 0) + 1);
            }
        }

        // Calculate gender breakdown
        int maleCount = 0;
        int femaleCount = 0;
        int otherCount = 0;
        if (patientList != null) {
            for (Patient p : patientList) {
                if (p.getGender() != null) {
                    if (p.getGender().equalsIgnoreCase("Male")) maleCount++;
                    else if (p.getGender().equalsIgnoreCase("Female")) femaleCount++;
                    else otherCount++;
                }
            }
        }

        // Add 3 Chart components to the Dashboard
        graphsContainer.add(new DepartmentDoctorChart(doctorDeptCountMap, totalDoctors));
        graphsContainer.add(new DepartmentDistributionChart(deptPatientCount, totalPatients));
        graphsContainer.add(new PatientGenderChart(maleCount, femaleCount, otherCount));

        // 3. BOTTOM RECENT WORK TABLE
        JPanel recentWorkPanel = new JPanel(new BorderLayout(0, 8));
        recentWorkPanel.setOpaque(false);

        JLabel recentTitle = new JLabel("Recent Registered Patients (Latest Activity)");
        recentTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        recentTitle.setForeground(TEXT_DARK);

        // Removed "ID" column from the model
        DefaultTableModel recentModel = new DefaultTableModel(new Object[]{"Patient No", "Name", "Gender", "Assigned Doctor", "Contact"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable recentTable = new JTable(recentModel);
        recentTable.setRowHeight(32);
        recentTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        recentTable.setShowVerticalLines(false);
        recentTable.setGridColor(new Color(241, 245, 249));

        recentTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        recentTable.getTableHeader().setBackground(new Color(241, 245, 249));
        recentTable.getTableHeader().setForeground(TEXT_DARK);

        // Populate up to 6 recent records without ID column
        if (patientList != null && !patientList.isEmpty()) {
            int limit = Math.min(patientList.size(), 6);
            for (int i = 0; i < limit; i++) {
                Patient p = patientList.get(i);
                recentModel.addRow(new Object[]{
                        safe(p.getPatientNumber()),
                        safe(p.getFirstName()) + " " + safe(p.getLastName()),
                        safe(p.getGender()),
                        p.getDoctorName() == null || p.getDoctorName().isEmpty() ? "Unassigned" : p.getDoctorName(),
                        safe(p.getPhone())
                });
            }
        }

        JScrollPane tableScroll = new JScrollPane(recentTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        tableScroll.getViewport().setBackground(Color.WHITE);

        recentWorkPanel.add(recentTitle, BorderLayout.NORTH);
        recentWorkPanel.add(tableScroll, BorderLayout.CENTER);

        // Combine components into main workspace view
        JPanel topContainer = new JPanel(new BorderLayout(0, 16));
        topContainer.setOpaque(false);
        topContainer.add(statsPanel, BorderLayout.NORTH);
        topContainer.add(graphsContainer, BorderLayout.CENTER);

        overviewPanel.add(topContainer, BorderLayout.NORTH);
        overviewPanel.add(recentWorkPanel, BorderLayout.CENTER);

        rightContentPanel.add(overviewPanel, BorderLayout.CENTER);
        rightContentPanel.revalidate();
        rightContentPanel.repaint();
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
                
                // Top Color Accent Stripe
                g2.setColor(accentColor);
                g2.fillRoundRect(0, 0, getWidth(), 5, 12, 12);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        titleLbl.setForeground(TEXT_MUTED);

        JLabel valLbl = new JLabel(value);
        valLbl.setFont(new Font("Segoe UI", Font.BOLD, 28));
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

        // Left Header: User Welcome & Role
        JPanel leftHeader = new JPanel();
        leftHeader.setLayout(new BoxLayout(leftHeader, BoxLayout.Y_AXIS));
        leftHeader.setOpaque(false);

        JLabel welcomeLabel = new JLabel("Welcome, " + user.getFullName());
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        welcomeLabel.setForeground(TEXT_DARK);

        JLabel roleBadge = new JLabel("Role: System Administrator");
        roleBadge.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        roleBadge.setForeground(TEXT_MUTED);

        leftHeader.add(welcomeLabel);
        leftHeader.add(Box.createRigidArea(new Dimension(0, 2)));
        leftHeader.add(roleBadge);

        // Right Header: Live Clock
        JLabel timeLabel = new JLabel();
        timeLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        timeLabel.setForeground(TEXT_MUTED);
        timeLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("EEE, MMM dd yyyy  hh:mm:ss a");
        Timer timer = new Timer(1000, e -> timeLabel.setText(LocalDateTime.now().format(timeFormatter)));
        timer.setInitialDelay(0);
        timer.start();

        headerPanel.add(leftHeader, BorderLayout.WEST);
        headerPanel.add(timeLabel, BorderLayout.EAST);

        return headerPanel;
    }

    private String getDisplayName() {
        if (user != null && user.getUsername() != null && !user.getUsername().isEmpty()) {
            return user.getUsername();
        }
        return "Admin";
    }

    private String safe(String str) {
        return str == null ? "" : str;
    }

    /** Helper function generating visually distinct dynamic colors using HSB space **/
    private static List<Color> generateDistinctColors(int count) {
        List<Color> colors = new ArrayList<>();
        if (count <= 0) return colors;

        float hueStep = 1.0f / count;
        float currentHue = 0.0f;

        for (int i = 0; i < count; i++) {
            colors.add(Color.getHSBColor(currentHue, 0.75f, 0.85f));
            currentHue += hueStep;
        }
        return colors;
    }

    // =========================================================
    // CUSTOM DRAWING GRAPH COMPONENTS
    // =========================================================

    /** Custom component rendering a Circle/Donut Chart for Doctors Per Department **/
    private class DepartmentDoctorChart extends JPanel {
        private final Map<String, Integer> deptData;
        private final int totalDoctors;

        public DepartmentDoctorChart(Map<String, Integer> deptData, int totalDoctors) {
            this.deptData = deptData;
            this.totalDoctors = totalDoctors;
            setOpaque(false);
            setBorder(BorderFactory.createCompoundBorder(
                    new RoundedBorder(10, BORDER_COLOR, 1),
                    new EmptyBorder(12, 12, 12, 12)
            ));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(CARD_BG);
            g2.fillRect(0, 0, getWidth(), getHeight());

            g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
            g2.setColor(TEXT_DARK);
            g2.drawString("Doctors per Department", 10, 18);

            if (totalDoctors == 0 || deptData == null || deptData.isEmpty()) {
                g2.setColor(TEXT_MUTED);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                g2.drawString("No department data available", 10, getHeight() / 2);
                g2.dispose();
                return;
            }

            List<Color> dynamicPalette = generateDistinctColors(deptData.size());

            int diameter = 110;
            int x = 10;
            int y = 35;

            double currentAngle = 90;
            int colorIndex = 0;

            for (Map.Entry<String, Integer> entry : deptData.entrySet()) {
                double arcAngle = ((double) entry.getValue() / totalDoctors) * 360.0;
                g2.setColor(dynamicPalette.get(colorIndex));
                g2.fillArc(x, y, diameter, diameter, (int) Math.round(currentAngle), (int) Math.round(-arcAngle));

                currentAngle -= arcAngle;
                colorIndex++;
            }

            int cutout = 55;
            g2.setColor(CARD_BG);
            g2.fillOval(x + (diameter - cutout) / 2, y + (diameter - cutout) / 2, cutout, cutout);

            g2.setColor(TEXT_DARK);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
            FontMetrics fm = g2.getFontMetrics();
            String totalText = String.valueOf(totalDoctors);
            g2.drawString(totalText, x + (diameter - fm.stringWidth(totalText)) / 2, y + (diameter / 2) + 4);

            int legendX = x + diameter + 15;
            int legendY = y + 10;
            colorIndex = 0;

            for (Map.Entry<String, Integer> entry : deptData.entrySet()) {
                if (legendY > getHeight() - 15) break;

                Color col = dynamicPalette.get(colorIndex);
                g2.setColor(col);
                g2.fillRoundRect(legendX, legendY - 8, 8, 8, 2, 2);

                g2.setColor(TEXT_DARK);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                String labelStr = entry.getKey() + " (" + entry.getValue() + ")";
                g2.drawString(labelStr, legendX + 12, legendY);

                legendY += 18;
                colorIndex++;
            }

            g2.dispose();
        }
    }

    /** Custom component rendering a Circle/Donut Chart for Patients Per Department **/
    private class DepartmentDistributionChart extends JPanel {
        private final Map<String, Integer> deptData;
        private final int totalPatients;

        public DepartmentDistributionChart(Map<String, Integer> deptData, int totalPatients) {
            this.deptData = deptData;
            this.totalPatients = totalPatients;
            setOpaque(false);
            setBorder(BorderFactory.createCompoundBorder(
                    new RoundedBorder(10, BORDER_COLOR, 1),
                    new EmptyBorder(12, 12, 12, 12)
            ));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(CARD_BG);
            g2.fillRect(0, 0, getWidth(), getHeight());

            g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
            g2.setColor(TEXT_DARK);
            g2.drawString("Patients per Department", 10, 18);

            if (totalPatients == 0 || deptData == null || deptData.isEmpty()) {
                g2.setColor(TEXT_MUTED);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                g2.drawString("No patient records available", 10, getHeight() / 2);
                g2.dispose();
                return;
            }

            List<Color> dynamicPalette = generateDistinctColors(deptData.size());

            int diameter = 110;
            int x = 10;
            int y = 35;

            double currentAngle = 90;
            int colorIndex = 0;

            for (Map.Entry<String, Integer> entry : deptData.entrySet()) {
                double arcAngle = ((double) entry.getValue() / totalPatients) * 360.0;
                g2.setColor(dynamicPalette.get(colorIndex));
                g2.fillArc(x, y, diameter, diameter, (int) Math.round(currentAngle), (int) Math.round(-arcAngle));

                currentAngle -= arcAngle;
                colorIndex++;
            }

            int cutout = 55;
            g2.setColor(CARD_BG);
            g2.fillOval(x + (diameter - cutout) / 2, y + (diameter - cutout) / 2, cutout, cutout);

            g2.setColor(TEXT_DARK);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
            FontMetrics fm = g2.getFontMetrics();
            String totalText = String.valueOf(totalPatients);
            g2.drawString(totalText, x + (diameter - fm.stringWidth(totalText)) / 2, y + (diameter / 2) + 4);

            int legendX = x + diameter + 15;
            int legendY = y + 10;
            colorIndex = 0;

            for (Map.Entry<String, Integer> entry : deptData.entrySet()) {
                if (legendY > getHeight() - 15) break;

                Color col = dynamicPalette.get(colorIndex);
                g2.setColor(col);
                g2.fillRoundRect(legendX, legendY - 8, 8, 8, 2, 2);

                g2.setColor(TEXT_DARK);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                String labelStr = entry.getKey() + " (" + entry.getValue() + ")";
                g2.drawString(labelStr, legendX + 12, legendY);

                legendY += 18;
                colorIndex++;
            }

            g2.dispose();
        }
    }

    /** Custom component rendering Patient Gender Breakdown **/
    private class PatientGenderChart extends JPanel {
        private final int male, female, other;

        public PatientGenderChart(int male, int female, int other) {
            this.male = male;
            this.female = female;
            this.other = other;
            setOpaque(false);
            setBorder(BorderFactory.createCompoundBorder(
                    new RoundedBorder(10, BORDER_COLOR, 1),
                    new EmptyBorder(12, 12, 12, 12)
            ));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(CARD_BG);
            g2.fillRect(0, 0, getWidth(), getHeight());

            g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
            g2.setColor(TEXT_DARK);
            g2.drawString("Patient Demographics (Gender)", 10, 18);

            int total = male + female + other;
            int barY = 55;
            int barHeight = 26;
            int fullWidth = getWidth() - 30;

            if (total == 0) {
                g2.setColor(BORDER_COLOR);
                g2.fillRoundRect(15, barY, fullWidth, barHeight, 8, 8);
                g2.setColor(TEXT_MUTED);
                g2.drawString("No patient data recorded", 15, barY + 45);
            } else {
                int maleW = (int) (((double) male / total) * fullWidth);
                int femaleW = (int) (((double) female / total) * fullWidth);
                int otherW = fullWidth - maleW - femaleW;

                int currentX = 15;
                if (maleW > 0) {
                    g2.setColor(PRIMARY_COLOR);
                    g2.fillRoundRect(currentX, barY, maleW, barHeight, 6, 6);
                    currentX += maleW;
                }
                if (femaleW > 0) {
                    g2.setColor(new Color(236, 72, 153));
                    g2.fillRoundRect(currentX, barY, femaleW, barHeight, 6, 6);
                    currentX += femaleW;
                }
                if (otherW > 0) {
                    g2.setColor(ACCENT_GREEN);
                    g2.fillRoundRect(currentX, barY, otherW, barHeight, 6, 6);
                }

                int legendY = barY + 48;
                drawLegendItem(g2, 15, legendY, PRIMARY_COLOR, "Male: " + male);
                drawLegendItem(g2, 95, legendY, new Color(236, 72, 153), "Female: " + female);
                drawLegendItem(g2, 175, legendY, ACCENT_GREEN, "Other: " + other);
            }

            g2.dispose();
        }

        private void drawLegendItem(Graphics2D g2, int x, int y, Color col, String text) {
            g2.setColor(col);
            g2.fillRect(x, y - 8, 8, 8);
            g2.setColor(TEXT_DARK);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            g2.drawString(text, x + 12, y);
        }
    }

    // --- Compact Modern Side Navigation Button Component ---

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
                    setForeground(baseColor);
                    setBorder(BorderFactory.createCompoundBorder(
                            new RoundedBorder(8, baseColor, 2),
                            new EmptyBorder(9, 15, 9, 15)
                    ));
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    setForeground(TEXT_DARK);
                    setBorder(BorderFactory.createCompoundBorder(
                            new RoundedBorder(8, BORDER_COLOR, 1),
                            new EmptyBorder(10, 16, 10, 16)
                    ));
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(CARD_BG);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);

            if (getModel().isRollover()) {
                g2.setColor(hoverColor);
                g2.fillRoundRect(0, 0, 4, getHeight(), 8, 8);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    // --- Rounded Border Custom Class ---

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
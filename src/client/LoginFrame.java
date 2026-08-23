package client;

import shared.PatientService;
import shared.User;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class LoginFrame extends JFrame {

    private final PatientService service;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JLabel statusLabel;

    // ---  Color Palette ---
    private final Color PRIMARY_COLOR = new Color(37, 99, 235);     // Accent Blue
    private final Color HOVER_COLOR   = new Color(29, 78, 216);     // Darker Blue
    private final Color BG_COLOR      = new Color(248, 250, 252);   // Slate 50
    private final Color CARD_BG       = Color.WHITE;
    private final Color TEXT_DARK     = new Color(15, 23, 42);      // Slate 900
    private final Color TEXT_MUTED    = new Color(100, 116, 139);   // Slate 500
    private final Color BORDER_COLOR  = new Color(226, 232, 240);   // Slate 200
    private final Color ERROR_COLOR   = new Color(225, 29, 72);     // Rose 600

    public LoginFrame(PatientService service) {
        this.service = service;

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        setTitle("Patient Record System");
        setSize(380, 430);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        createUI();
        setVisible(true);
    }

    private void createUI() {
        // Root Panel
        JPanel rootPanel = new JPanel(new GridBagLayout());
        rootPanel.setBackground(BG_COLOR);

        // Card Container Panel
        JPanel cardPanel = new JPanel(new GridBagLayout());
        cardPanel.setBackground(CARD_BG);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(16, BORDER_COLOR, 1),
                new EmptyBorder(24, 28, 24, 28)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        // ---  Header Section ---
        JLabel titleLabel = new JLabel("Welcome Back", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(TEXT_DARK);

        JLabel subtitleLabel = new JLabel("Sign in to your account", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(TEXT_MUTED);

        gbc.gridy = 0; gbc.insets = new Insets(0, 0, 2, 0);
        cardPanel.add(titleLabel, gbc);

        gbc.gridy = 1; gbc.insets = new Insets(0, 0, 20, 0);
        cardPanel.add(subtitleLabel, gbc);

        // ---  Input Fields ---
        JLabel userLabel = createFieldLabel("Email");
        usernameField = createStyledTextField();

        JLabel passLabel = createFieldLabel("Password");
        passwordField = createStyledPasswordField();

        // Enter Key Listener
        KeyAdapter enterKeyAdapter = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER && loginButton.isEnabled()) {
                    login();
                }
            }
        };
        usernameField.addKeyListener(enterKeyAdapter);
        passwordField.addKeyListener(enterKeyAdapter);

        gbc.gridy = 2; gbc.insets = new Insets(0, 0, 4, 0);
        cardPanel.add(userLabel, gbc);

        gbc.gridy = 3; gbc.insets = new Insets(0, 0, 12, 0);
        cardPanel.add(usernameField, gbc);

        gbc.gridy = 4; gbc.insets = new Insets(0, 0, 4, 0);
        cardPanel.add(passLabel, gbc);

        gbc.gridy = 5; gbc.insets = new Insets(0, 0, 8, 0);
        cardPanel.add(passwordField, gbc);

        // --- Status Label ---
        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        statusLabel.setForeground(ERROR_COLOR);

        gbc.gridy = 6; gbc.insets = new Insets(0, 0, 12, 0);
        cardPanel.add(statusLabel, gbc);

        // --- Custom Login Button ---
        loginButton = new RoundedButton("Sign In", PRIMARY_COLOR, HOVER_COLOR);
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        loginButton.setForeground(Color.WHITE);
        loginButton.setPreferredSize(new Dimension(0, 36));
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.addActionListener(e -> login());

        gbc.gridy = 7; gbc.insets = new Insets(0, 0, 0, 0);
        cardPanel.add(loginButton, gbc);

        rootPanel.add(cardPanel);
        add(rootPanel);
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        label.setForeground(TEXT_MUTED);
        return label;
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        styleInputComponent(field);
        return field;
    }

    private JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField();
        styleInputComponent(field);
        return field;
    }

    private void styleInputComponent(JTextField comp) {
        comp.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        comp.setPreferredSize(new Dimension(250, 36));
        comp.setBackground(CARD_BG);
        comp.setForeground(TEXT_DARK);
        
        // Active border dynamic feedback
        comp.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(8, BORDER_COLOR, 1),
                new EmptyBorder(4, 10, 4, 10)
        ));

        comp.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                comp.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(8, PRIMARY_COLOR, 2),
                        new EmptyBorder(3, 9, 3, 9)
                ));
            }

            @Override
            public void focusLost(FocusEvent e) {
                comp.setBorder(BorderFactory.createCompoundBorder(
                        new RoundedBorder(8, BORDER_COLOR, 1),
                        new EmptyBorder(4, 10, 4, 10)
                ));
            }
        });
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please fill in both fields.");
            return;
        }

        loginButton.setEnabled(false);
        loginButton.setText("Authenticating...");
        statusLabel.setText(" ");

        SwingWorker<User, Void> worker = new SwingWorker<>() {
            @Override
            protected User doInBackground() throws Exception {
                return service.login(username, password);
            }

            @Override
            protected void done() {
                try {
                    User user = get();
                    if (user == null) {
                        statusLabel.setText("Invalid credentials.");
                        resetButton();
                        return;
                    }

                    dispose();
                    if ("Admin".equalsIgnoreCase(user.getRole())) {
                        new AdminDashboard(service, user);
                    } else {
                        new UserDashboard(service, user);
                    }
                } catch (Exception e) {
                    statusLabel.setText("Connection failed.");
                    resetButton();
                }
            }

            private void resetButton() {
                loginButton.setEnabled(true);
                loginButton.setText("Sign In");
            }
        };

        worker.execute();
    }

    // --- Custom UI Helpers ---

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

    private static class RoundedButton extends JButton {
        private final Color baseColor;
        private final Color hoverColor;

        public RoundedButton(String text, Color baseColor, Color hoverColor) {
            super(text);
            this.baseColor = baseColor;
            this.hoverColor = hoverColor;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (!isEnabled()) {
                g2.setColor(new Color(203, 213, 225)); // Disabled state
            } else if (getModel().isPressed()) {
                g2.setColor(hoverColor.darker());
            } else if (getModel().isRollover()) {
                g2.setColor(hoverColor);
            } else {
                g2.setColor(baseColor);
            }

            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.dispose();

            super.paintComponent(g);
        }
    }
}
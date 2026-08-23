package client;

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
import java.util.ArrayList;
import java.util.List;

public class ManageUsersFrame extends JFrame {

    // Modern Color Palette
    private static final Color PRIMARY_COLOR = new Color(42, 98, 154);
    private static final Color DANGER_COLOR = new Color(220, 53, 69);
    private static final Color SECONDARY_COLOR = new Color(108, 117, 125);
    private static final Color WARNING_COLOR = new Color(255, 193, 7); // For Edit action
    private static final Color BACKGROUND_COLOR = new Color(245, 247, 250);
    private static final Color CARD_BACKGROUND = Color.WHITE;
    private static final Color TEXT_COLOR = new Color(33, 37, 41);
    private static final Color BORDER_COLOR = new Color(220, 224, 230);
    private static final Color HOVER_ROW_COLOR = new Color(237, 242, 247);
    private static final Color HEADER_BG = new Color(235, 240, 245);

    private PatientService service;

    private JTable table;
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> rowSorter;
    private JTextField searchField;

    private JButton addButton;
    private JButton editButton;
    private JButton refreshButton;
    private JButton deleteButton;

    // Cache user list to look up IDs during operations
    private List<User> userList = new ArrayList<>();

    public ManageUsersFrame(PatientService service, User user) {

        this.service = service;

        setTitle("Manage Users");

        setSize(850, 500);

        setLocationRelativeTo(null);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setBackground(BACKGROUND_COLOR);

        createUI();

        loadUsers();

        setVisible(true);
    }

    private void createUI() {

        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(15, 20, 15, 20));

        // ==========================================
        // TOP HEADER BAR (Title + Top-Right Search)
        // ==========================================

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR); // Filled title section background color
        headerPanel.setBorder(new CompoundBorder(
                new LineBorder(PRIMARY_COLOR.darker(), 1, true),
                new EmptyBorder(12, 16, 12, 16)
        ));

        JLabel title = new JLabel("User Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(Color.WHITE); // High contrast text on primary background

        // Search Field setup
        JPanel searchContainer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        searchContainer.setOpaque(false);

        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(220, 34));
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(4, 10, 4, 10)
        ));

        // Placeholder effect
        searchField.setLayout(new BorderLayout());
        JLabel searchPlaceholder = new JLabel(" 🔍 Search users...");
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
                        // Case-insensitive filtering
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

        panel.add(headerPanel, BorderLayout.NORTH);

        // ==========================================
        // TABLE
        // ==========================================

        model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        model.addColumn("Email");
        model.addColumn("Full Name");
        model.addColumn("Role");
        model.addColumn("Department");

        table = new JTable(model);
        table.setRowHeight(32);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setSelectionBackground(HOVER_ROW_COLOR);
        table.setSelectionForeground(TEXT_COLOR);
        table.setGridColor(BORDER_COLOR);
        table.setShowVerticalLines(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Attach sorter for live search capability
        rowSorter = new TableRowSorter<>(model);
        table.setRowSorter(rowSorter);

        // Modern Table Header
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(HEADER_BG);
        header.setForeground(TEXT_COLOR);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 36));
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(JLabel.LEFT);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(CARD_BACKGROUND);
        scrollPane.setBorder(new LineBorder(BORDER_COLOR, 1, true));

        panel.add(scrollPane, BorderLayout.CENTER);

        // ==========================================
        // BUTTONS
        // ==========================================

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(BACKGROUND_COLOR);

        // Created buttons with BLACK text as requested
        addButton = createStyledButton("Add User", PRIMARY_COLOR, Color.BLACK);
        editButton = createStyledButton("Edit User", WARNING_COLOR, Color.BLACK);
        refreshButton = createStyledButton("Refresh", SECONDARY_COLOR, Color.BLACK);
        deleteButton = createStyledButton("Delete User", DANGER_COLOR, Color.BLACK);

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(deleteButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        // Button Actions
        addButton.addActionListener(e -> {
            new AddUserFrame(service);
        });

        editButton.addActionListener(e -> {
            editUser();
        });

        refreshButton.addActionListener(e -> {
            loadUsers();
        });

        deleteButton.addActionListener(e -> {
            deleteUser();
        });

        add(panel);
    }

    private JButton createStyledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(fg); // Set to Color.BLACK in callers
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new CompoundBorder(
                new LineBorder(bg.equals(CARD_BACKGROUND) ? BORDER_COLOR : bg, 1, true),
                new EmptyBorder(8, 16, 8, 16)
        ));
        return btn;
    }

    public void loadUsers() {

        try {

            model.setRowCount(0);

            userList = service.getAllUsers();

            if (userList != null) {
                for (User user : userList) {

                    model.addRow(
                            new Object[]{
                                    user.getUsername(), // Displayed under Email column header
                                    user.getFullName(),
                                    user.getRole(),
                                    safe(user.getDepartment())
                            }
                    );

                }
            }

        } catch (Exception e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Cannot load users",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );

        }

    }

    private void editUser() {
        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Select a user first to edit",
                    "Selection Required",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // Convert view row index to model row index to handle active search/sort properly
        int modelRow = table.convertRowIndexToModel(row);

        if (modelRow >= 0 && modelRow < userList.size()) {
            User targetUser = userList.get(modelRow);
            // Re-open/fill AddUserFrame passing the service and targetUser object
            new AddUserFrame(service, targetUser);
        }
    }

    private void deleteUser() {

        int row = table.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select a user first",
                    "Selection Required",
                    JOptionPane.WARNING_MESSAGE
            );

            return;

        }

        // Convert view row index to model row index to handle active search/sort properly
        int modelRow = table.convertRowIndexToModel(row);

        // Retrieve user ID safely from the cached user list using model row index
        if (modelRow >= 0 && modelRow < userList.size()) {
            User targetUser = userList.get(modelRow);
            int id = targetUser.getUserId();

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to delete user: " + targetUser.getFullName() + "?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            try {

                boolean result = service.deleteUser(id);

                if (result) {

                    JOptionPane.showMessageDialog(
                            this,
                            "User deleted"
                    );

                    loadUsers();

                } else {

                    JOptionPane.showMessageDialog(
                            this,
                            "Delete failed",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );

                }

            } catch (Exception e) {

                e.printStackTrace();

            }
        }

    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

}
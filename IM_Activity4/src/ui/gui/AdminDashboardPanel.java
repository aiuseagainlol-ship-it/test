package ui.gui;

import dao.*;
import models.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Admin Dashboard - full system overview with sidebar navigation
 */
public class AdminDashboardPanel extends JPanel {
    private MainFrame mainFrame;
    private User currentUser;
    private JPanel contentArea;
    private CardLayout contentLayout;
    private EquipmentDAO equipmentDAO;
    private BorrowRecordDAO borrowRecordDAO;
    private UserDAO userDAO;

    public AdminDashboardPanel(MainFrame mainFrame, User user) {
        this.mainFrame = mainFrame;
        this.currentUser = user;
        this.equipmentDAO = new EquipmentDAO();
        this.borrowRecordDAO = new BorrowRecordDAO();
        this.userDAO = new UserDAO();

        setLayout(new BorderLayout());
        setBackground(Theme.BG);

        // Sidebar
        SidebarPanel sidebar = new SidebarPanel(
                user.getFirstName() + " " + user.getLastName(),
                "Administrator"
        );
        sidebar.addMenuItem("📊", "Dashboard", () -> showPanel("DASHBOARD"));
        sidebar.addMenuItem("🔧", "Equipment Status", () -> showPanel("EQUIPMENT_STATUS"));
        sidebar.addMenuItem("📋", "Equipment List", () -> showPanel("EQUIPMENT_LIST"));
        sidebar.addMenuItem("📝", "All Borrow Records", () -> showPanel("ALL_RECORDS"));
        sidebar.addMenuItem("🔍", "Records by Status", () -> showPanel("RECORDS_BY_STATUS"));
        sidebar.addMenuItem("⚠", "Unreturned Items", () -> showPanel("UNRETURNED"));
        sidebar.addMenuItem("👤", "Custodians", () -> showPanel("CUSTODIANS"));
        sidebar.addMenuItem("👥", "Borrowers", () -> showPanel("BORROWERS"));
        sidebar.addMenuItem("🎓", "Faculty", () -> showPanel("FACULTY"));
        sidebar.setOnLogout(mainFrame::logout);
        add(sidebar, BorderLayout.WEST);

        // Content area
        contentLayout = new CardLayout();
        contentArea = new JPanel(contentLayout);
        contentArea.setBackground(Theme.BG);

        contentArea.add(createDashboardPage(), "DASHBOARD");
        contentArea.add(createEquipmentStatusPage(), "EQUIPMENT_STATUS");
        contentArea.add(createEquipmentListPage(), "EQUIPMENT_LIST");
        contentArea.add(createAllRecordsPage(), "ALL_RECORDS");
        contentArea.add(createRecordsByStatusPage(), "RECORDS_BY_STATUS");
        contentArea.add(createUnreturnedPage(), "UNRETURNED");
        contentArea.add(createUserListPage("CUSTODIANS", "Custodians", "CUSTODIAN"), "CUSTODIANS");
        contentArea.add(createUserListPage("BORROWERS", "Borrowers", "BORROWER"), "BORROWERS");
        contentArea.add(createUserListPage("FACULTY", "Faculty / Instructors", "FACULTY"), "FACULTY");

        add(contentArea, BorderLayout.CENTER);
    }

    private void showPanel(String name) {
        contentLayout.show(contentArea, name);
        // Refresh data on show
        for (Component c : contentArea.getComponents()) {
            if (c.isVisible()) {
                refreshVisiblePanel(c);
                break;
            }
        }
    }

    private void refreshVisiblePanel(Component panel) {
        // Trigger data reload for tables
        if (panel instanceof JScrollPane) {
            Component view = ((JScrollPane) panel).getViewport().getView();
            if (view instanceof Refreshable) {
                ((Refreshable) view).refresh();
            }
        }
    }

    // ========== Dashboard Page ==========
    private JPanel createDashboardPage() {
        JPanel page = new JPanel(new BorderLayout(0, 20));
        page.setOpaque(false);
        page.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // Header
        JLabel header = new JLabel("Dashboard");
        header.setFont(Theme.FONT_TITLE);
        header.setForeground(Theme.TEXT_PRIMARY);
        page.add(header, BorderLayout.NORTH);

        // Stats cards
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 16, 0));
        statsPanel.setOpaque(false);

        int available = equipmentDAO.getEquipmentCountByStatus("AVAILABLE");
        int checkedOut = equipmentDAO.getEquipmentCountByStatus("CHECKED_OUT");
        int maintenance = equipmentDAO.getEquipmentCountByStatus("MAINTENANCE");
        int retired = equipmentDAO.getEquipmentCountByStatus("RETIRED");

        statsPanel.add(Theme.createStatCard("Available", String.valueOf(available), Theme.SUCCESS));
        statsPanel.add(Theme.createStatCard("Checked Out", String.valueOf(checkedOut), Theme.WARNING));
        statsPanel.add(Theme.createStatCard("Maintenance", String.valueOf(maintenance), Theme.INFO));
        statsPanel.add(Theme.createStatCard("Retired", String.valueOf(retired), Theme.DANGER));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(statsPanel, BorderLayout.NORTH);

        // Quick actions panel
        JPanel quickActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        quickActions.setOpaque(false);
        quickActions.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));

        JButton viewEquipmentBtn = Theme.createPrimaryButton("View Equipment");
        viewEquipmentBtn.addActionListener(e -> showPanel("EQUIPMENT_LIST"));
        quickActions.add(viewEquipmentBtn);

        JButton viewRecordsBtn = Theme.createSecondaryButton("Borrow Records");
        viewRecordsBtn.addActionListener(e -> showPanel("ALL_RECORDS"));
        quickActions.add(viewRecordsBtn);

        JButton unreturnedBtn = Theme.createDangerButton("Unreturned Items");
        unreturnedBtn.addActionListener(e -> showPanel("UNRETURNED"));
        quickActions.add(unreturnedBtn);

        wrapper.add(quickActions, BorderLayout.CENTER);
        page.add(wrapper, BorderLayout.CENTER);

        return page;
    }

    // ========== Equipment Status Summary ==========
    private JPanel createEquipmentStatusPage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setOpaque(false);
        page.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel header = new JLabel("Equipment Status Summary");
        header.setFont(Theme.FONT_TITLE);
        header.setForeground(Theme.TEXT_PRIMARY);
        page.add(header, BorderLayout.NORTH);

        JPanel statsPanel = new JPanel(new GridLayout(2, 3, 16, 16));
        statsPanel.setOpaque(false);

        int available = equipmentDAO.getEquipmentCountByStatus("AVAILABLE");
        int checkedOut = equipmentDAO.getEquipmentCountByStatus("CHECKED_OUT");
        int maintenance = equipmentDAO.getEquipmentCountByStatus("MAINTENANCE");
        int retired = equipmentDAO.getEquipmentCountByStatus("RETIRED");
        int total = available + checkedOut + maintenance + retired;

        statsPanel.add(Theme.createStatCard("Total Equipment", String.valueOf(total), Theme.PRIMARY));
        statsPanel.add(Theme.createStatCard("Available", String.valueOf(available), Theme.SUCCESS));
        statsPanel.add(Theme.createStatCard("Checked Out", String.valueOf(checkedOut), Theme.WARNING));
        statsPanel.add(Theme.createStatCard("Maintenance", String.valueOf(maintenance), Theme.INFO));
        statsPanel.add(Theme.createStatCard("Retired", String.valueOf(retired), Theme.DANGER));
        statsPanel.add(Theme.createStatCard("Utilization",
                total > 0 ? String.format("%.0f%%", (double) checkedOut / total * 100) : "0%",
                Theme.ACCENT));

        page.add(statsPanel, BorderLayout.CENTER);
        return page;
    }

    // ========== Equipment List ==========
    private JPanel createEquipmentListPage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setOpaque(false);
        page.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // Header with filter
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel header = new JLabel("Equipment List");
        header.setFont(Theme.FONT_TITLE);
        header.setForeground(Theme.TEXT_PRIMARY);
        headerPanel.add(header, BorderLayout.WEST);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterPanel.setOpaque(false);

        String[] statuses = {"ALL", "AVAILABLE", "CHECKED_OUT", "MAINTENANCE", "RETIRED"};
        JComboBox<String> statusFilter = new JComboBox<>(statuses);
        statusFilter.setFont(Theme.FONT_BODY);
        statusFilter.setPreferredSize(new Dimension(160, 34));
        filterPanel.add(new JLabel("Status: ") {{ setFont(Theme.FONT_BODY); }});
        filterPanel.add(statusFilter);
        headerPanel.add(filterPanel, BorderLayout.EAST);

        page.add(headerPanel, BorderLayout.NORTH);

        String[] cols = {"ID", "Barcode", "Equipment Name", "Category", "Status", "Location"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        Theme.styleTable(table);

        loadEquipmentData(model, "ALL");

        statusFilter.addActionListener(e -> {
            model.setRowCount(0);
            loadEquipmentData(model, (String) statusFilter.getSelectedItem());
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        scroll.getViewport().setBackground(Color.WHITE);
        page.add(scroll, BorderLayout.CENTER);

        return page;
    }

    private void loadEquipmentData(DefaultTableModel model, String status) {
        List<Equipment> list;
        if ("ALL".equals(status)) {
            list = equipmentDAO.getAllEquipment();
        } else {
            list = equipmentDAO.getEquipmentByStatus(status);
        }
        for (Equipment eq : list) {
            model.addRow(new Object[]{
                    eq.getEquipmentId(), eq.getBarcode(), eq.getEquipmentName(),
                    eq.getCategoryName(), eq.getStatus(), eq.getLocation()
            });
        }
    }

    // ========== All Borrow Records ==========
    private JPanel createAllRecordsPage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setOpaque(false);
        page.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel header = new JLabel("All Borrow Records");
        header.setFont(Theme.FONT_TITLE);
        header.setForeground(Theme.TEXT_PRIMARY);
        page.add(header, BorderLayout.NORTH);

        String[] cols = {"ID", "Borrower", "Custodian", "Activity", "Type", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        Theme.styleTable(table);

        List<BorrowRecord> records = borrowRecordDAO.getAllBorrowRecords();
        for (BorrowRecord r : records) {
            model.addRow(new Object[]{
                    r.getBorrowId(), r.getBorrowerName(), r.getCustodianName(),
                    r.getClassName() != null ? r.getClassName() : "N/A",
                    r.getBorrowType(), r.getReturnStatus()
            });
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        scroll.getViewport().setBackground(Color.WHITE);
        page.add(scroll, BorderLayout.CENTER);

        return page;
    }

    // ========== Records by Status ==========
    private JPanel createRecordsByStatusPage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setOpaque(false);
        page.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel header = new JLabel("Borrow Records by Status");
        header.setFont(Theme.FONT_TITLE);
        header.setForeground(Theme.TEXT_PRIMARY);
        headerPanel.add(header, BorderLayout.WEST);

        String[] statuses = {"ACTIVE", "RETURNED", "OVERDUE"};
        JComboBox<String> statusFilter = new JComboBox<>(statuses);
        statusFilter.setFont(Theme.FONT_BODY);
        statusFilter.setPreferredSize(new Dimension(160, 34));
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterPanel.setOpaque(false);
        filterPanel.add(new JLabel("Status: ") {{ setFont(Theme.FONT_BODY); }});
        filterPanel.add(statusFilter);
        headerPanel.add(filterPanel, BorderLayout.EAST);

        page.add(headerPanel, BorderLayout.NORTH);

        String[] cols = {"ID", "Borrower", "Custodian", "Activity", "Type", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        Theme.styleTable(table);

        loadRecordsByStatus(model, "ACTIVE");

        statusFilter.addActionListener(e -> {
            model.setRowCount(0);
            loadRecordsByStatus(model, (String) statusFilter.getSelectedItem());
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        scroll.getViewport().setBackground(Color.WHITE);
        page.add(scroll, BorderLayout.CENTER);

        return page;
    }

    private void loadRecordsByStatus(DefaultTableModel model, String status) {
        List<BorrowRecord> records = borrowRecordDAO.getBorrowRecordsByStatus(status);
        for (BorrowRecord r : records) {
            model.addRow(new Object[]{
                    r.getBorrowId(), r.getBorrowerName(), r.getCustodianName(),
                    r.getClassName() != null ? r.getClassName() : "N/A",
                    r.getBorrowType(), r.getReturnStatus()
            });
        }
    }

    // ========== Unreturned Items ==========
    private JPanel createUnreturnedPage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setOpaque(false);
        page.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel header = new JLabel("Unreturned Items");
        header.setFont(Theme.FONT_TITLE);
        header.setForeground(Theme.DANGER);
        page.add(header, BorderLayout.NORTH);

        String[] cols = {"ID", "Borrower", "Activity", "Expected Return", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        Theme.styleTable(table);

        List<BorrowRecord> records = borrowRecordDAO.getUnreturnedRecords();
        for (BorrowRecord r : records) {
            model.addRow(new Object[]{
                    r.getBorrowId(), r.getBorrowerName(),
                    r.getClassName() != null ? r.getClassName() : "N/A",
                    r.getExpectedReturnDate(), r.getReturnStatus()
            });
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        scroll.getViewport().setBackground(Color.WHITE);
        page.add(scroll, BorderLayout.CENTER);

        return page;
    }

    // ========== User List (Custodians/Borrowers/Faculty) ==========
    private JPanel createUserListPage(String key, String title, String role) {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setOpaque(false);
        page.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel header = new JLabel(title);
        header.setFont(Theme.FONT_TITLE);
        header.setForeground(Theme.TEXT_PRIMARY);
        page.add(header, BorderLayout.NORTH);

        String[] cols = {"ID", "Username", "Name", "Email", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        Theme.styleTable(table);

        List<User> users;
        if ("CUSTODIAN".equals(role)) {
            users = userDAO.getActiveCustodians();
        } else if ("BORROWER".equals(role)) {
            users = userDAO.getActiveBorrowers();
        } else {
            users = userDAO.getUsersByRole(role);
        }
        for (User u : users) {
            model.addRow(new Object[]{
                    u.getUserId(), u.getUsername(),
                    u.getFirstName() + " " + u.getLastName(),
                    u.getEmail(), u.getStatus()
            });
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        scroll.getViewport().setBackground(Color.WHITE);
        page.add(scroll, BorderLayout.CENTER);

        return page;
    }

    interface Refreshable {
        void refresh();
    }
}

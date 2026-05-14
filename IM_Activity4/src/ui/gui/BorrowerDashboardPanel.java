package ui.gui;

import dao.BorrowRecordDAO;
import models.BorrowRecord;
import models.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Borrower Dashboard - view personal borrow history and all transactions
 */
public class BorrowerDashboardPanel extends JPanel {
    private MainFrame mainFrame;
    private User currentUser;
    private JPanel contentArea;
    private CardLayout contentLayout;
    private BorrowRecordDAO borrowRecordDAO;

    public BorrowerDashboardPanel(MainFrame mainFrame, User user) {
        this.mainFrame = mainFrame;
        this.currentUser = user;
        this.borrowRecordDAO = new BorrowRecordDAO();

        setLayout(new BorderLayout());
        setBackground(Theme.BG);

        // Sidebar
        SidebarPanel sidebar = new SidebarPanel(
                user.getFirstName() + " " + user.getLastName(),
                "Borrower"
        );
        sidebar.addMenuItem("📊", "Dashboard", () -> showPanel("DASHBOARD"));
        sidebar.addMenuItem("📋", "My Borrow History", () -> showPanel("MY_HISTORY"));
        sidebar.addMenuItem("📄", "All Transactions", () -> showPanel("ALL_TRANSACTIONS"));
        sidebar.setOnLogout(mainFrame::logout);
        add(sidebar, BorderLayout.WEST);

        // Content
        contentLayout = new CardLayout();
        contentArea = new JPanel(contentLayout);
        contentArea.setBackground(Theme.BG);

        contentArea.add(createDashboardPage(), "DASHBOARD");
        contentArea.add(createMyHistoryPage(), "MY_HISTORY");
        contentArea.add(createAllTransactionsPage(), "ALL_TRANSACTIONS");

        add(contentArea, BorderLayout.CENTER);
    }

    private void showPanel(String name) {
        contentLayout.show(contentArea, name);
    }

    // ========== Dashboard ==========
    private JPanel createDashboardPage() {
        JPanel page = new JPanel(new BorderLayout(0, 20));
        page.setOpaque(false);
        page.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel header = new JLabel("Welcome, " + currentUser.getFirstName() + "!");
        header.setFont(Theme.FONT_TITLE);
        header.setForeground(Theme.TEXT_PRIMARY);
        page.add(header, BorderLayout.NORTH);

        // Stats
        List<BorrowRecord> myRecords = borrowRecordDAO.getBorrowRecordsByBorrower(currentUser.getUserId());
        long activeCount = myRecords.stream().filter(r -> "ACTIVE".equals(r.getReturnStatus())).count();
        long overdueCount = myRecords.stream().filter(r -> "OVERDUE".equals(r.getReturnStatus())).count();

        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 16, 0));
        statsPanel.setOpaque(false);
        statsPanel.add(Theme.createStatCard("My Borrows", String.valueOf(myRecords.size()), Theme.PRIMARY));
        statsPanel.add(Theme.createStatCard("Active", String.valueOf(activeCount), Theme.WARNING));
        statsPanel.add(Theme.createStatCard("Overdue", String.valueOf(overdueCount), Theme.DANGER));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(statsPanel, BorderLayout.NORTH);

        // Quick actions
        JPanel quickActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        quickActions.setOpaque(false);
        quickActions.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        JButton historyBtn = Theme.createPrimaryButton("View My History");
        historyBtn.setPreferredSize(new Dimension(200, 44));
        historyBtn.addActionListener(e -> showPanel("MY_HISTORY"));
        quickActions.add(historyBtn);

        JButton allBtn = Theme.createSecondaryButton("All Transactions");
        allBtn.setPreferredSize(new Dimension(200, 44));
        allBtn.addActionListener(e -> showPanel("ALL_TRANSACTIONS"));
        quickActions.add(allBtn);

        wrapper.add(quickActions, BorderLayout.CENTER);
        page.add(wrapper, BorderLayout.CENTER);

        return page;
    }

    // ========== My History ==========
    private JPanel createMyHistoryPage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setOpaque(false);
        page.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel header = new JLabel("My Borrow History");
        header.setFont(Theme.FONT_TITLE);
        header.setForeground(Theme.TEXT_PRIMARY);
        page.add(header, BorderLayout.NORTH);

        String[] cols = {"ID", "Activity", "Borrow Date", "Expected Return", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        Theme.styleTable(table);

        List<BorrowRecord> records = borrowRecordDAO.getBorrowRecordsByBorrower(currentUser.getUserId());
        for (BorrowRecord r : records) {
            model.addRow(new Object[]{
                    r.getBorrowId(),
                    r.getClassName() != null ? r.getClassName() : "N/A",
                    r.getBorrowDate(),
                    r.getExpectedReturnDate(),
                    r.getReturnStatus()
            });
        }

        if (records.isEmpty()) {
            JLabel empty = new JLabel("You have no borrow history.", SwingConstants.CENTER);
            empty.setFont(Theme.FONT_BODY);
            empty.setForeground(Theme.TEXT_SECONDARY);
            page.add(empty, BorderLayout.CENTER);
        } else {
            JScrollPane scroll = new JScrollPane(table);
            scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
            scroll.getViewport().setBackground(Color.WHITE);
            page.add(scroll, BorderLayout.CENTER);
        }

        return page;
    }

    // ========== All Transactions ==========
    private JPanel createAllTransactionsPage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setOpaque(false);
        page.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel header = new JLabel("All Borrow Transactions");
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
}

package ui.gui;

import dao.*;
import models.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Custodian Dashboard - equipment management with checkout and return forms
 */
public class CustodianDashboardPanel extends JPanel {
    private MainFrame mainFrame;
    private User currentUser;
    private JPanel contentArea;
    private CardLayout contentLayout;
    private EquipmentDAO equipmentDAO;
    private BorrowRecordDAO borrowRecordDAO;
    private UserDAO userDAO;

    public CustodianDashboardPanel(MainFrame mainFrame, User user) {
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
                "Custodian"
        );
        sidebar.addMenuItem("📊", "Dashboard", () -> showPanel("DASHBOARD"));
        sidebar.addMenuItem("📦", "All Equipment", () -> showPanel("ALL_EQUIPMENT"));
        sidebar.addMenuItem("✅", "Available", () -> showPanel("AVAILABLE"));
        sidebar.addMenuItem("📤", "Checked Out", () -> showPanel("CHECKED_OUT"));
        sidebar.addMenuItem("🔍", "Search Equipment", () -> showPanel("SEARCH"));
        sidebar.addMenuItem("📋", "Borrow Records", () -> showPanel("RECORDS"));
        sidebar.addMenuItem("⚠", "Unreturned Items", () -> showPanel("UNRETURNED"));
        sidebar.addMenuItem("📖", "History by Class", () -> showPanel("HISTORY_CLASS"));
        sidebar.addMenuItem("👤", "History by Borrower", () -> showPanel("HISTORY_BORROWER"));
        sidebar.addMenuItem("➕", "Check Out", () -> showPanel("CHECKOUT"));
        sidebar.addMenuItem("📥", "Log Return", () -> showPanel("RETURN"));
        sidebar.setOnLogout(mainFrame::logout);
        add(sidebar, BorderLayout.WEST);

        // Content
        contentLayout = new CardLayout();
        contentArea = new JPanel(contentLayout);
        contentArea.setBackground(Theme.BG);

        contentArea.add(createDashboardPage(), "DASHBOARD");
        contentArea.add(createEquipmentListPage("ALL_EQUIPMENT", "All Equipment", null), "ALL_EQUIPMENT");
        contentArea.add(createEquipmentListPage("AVAILABLE", "Available Equipment", "AVAILABLE"), "AVAILABLE");
        contentArea.add(createEquipmentListPage("CHECKED_OUT", "Checked Out Equipment", "CHECKED_OUT"), "CHECKED_OUT");
        contentArea.add(createSearchPage(), "SEARCH");
        contentArea.add(createRecordsPage(), "RECORDS");
        contentArea.add(createUnreturnedPage(), "UNRETURNED");
        contentArea.add(createHistoryByClassPage(), "HISTORY_CLASS");
        contentArea.add(createHistoryByBorrowerPage(), "HISTORY_BORROWER");
        contentArea.add(createCheckoutPage(), "CHECKOUT");
        contentArea.add(createReturnPage(), "RETURN");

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

        JLabel header = new JLabel("Custodian Dashboard");
        header.setFont(Theme.FONT_TITLE);
        header.setForeground(Theme.TEXT_PRIMARY);
        page.add(header, BorderLayout.NORTH);

        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 16, 0));
        statsPanel.setOpaque(false);

        int available = equipmentDAO.getEquipmentCountByStatus("AVAILABLE");
        int checkedOut = equipmentDAO.getEquipmentCountByStatus("CHECKED_OUT");
        List<BorrowRecord> unreturned = borrowRecordDAO.getUnreturnedRecords();

        statsPanel.add(Theme.createStatCard("Available", String.valueOf(available), Theme.SUCCESS));
        statsPanel.add(Theme.createStatCard("Checked Out", String.valueOf(checkedOut), Theme.WARNING));
        statsPanel.add(Theme.createStatCard("Unreturned", String.valueOf(unreturned.size()), Theme.DANGER));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(statsPanel, BorderLayout.NORTH);

        // Quick actions
        JPanel quickActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        quickActions.setOpaque(false);
        quickActions.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        JButton checkoutBtn = Theme.createPrimaryButton("＋ Check Out Equipment");
        checkoutBtn.setPreferredSize(new Dimension(220, 44));
        checkoutBtn.addActionListener(e -> showPanel("CHECKOUT"));
        quickActions.add(checkoutBtn);

        JButton returnBtn = Theme.createSecondaryButton("📥 Log Return");
        returnBtn.setPreferredSize(new Dimension(180, 44));
        returnBtn.addActionListener(e -> showPanel("RETURN"));
        quickActions.add(returnBtn);

        JButton unreturnedBtn = Theme.createDangerButton("⚠ Unreturned Items");
        unreturnedBtn.setPreferredSize(new Dimension(180, 44));
        unreturnedBtn.addActionListener(e -> showPanel("UNRETURNED"));
        quickActions.add(unreturnedBtn);

        wrapper.add(quickActions, BorderLayout.CENTER);
        page.add(wrapper, BorderLayout.CENTER);

        return page;
    }

    // ========== Equipment List ==========
    private JPanel createEquipmentListPage(String key, String title, String statusFilter) {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setOpaque(false);
        page.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel header = new JLabel(title);
        header.setFont(Theme.FONT_TITLE);
        header.setForeground(Theme.TEXT_PRIMARY);
        page.add(header, BorderLayout.NORTH);

        String[] cols = {"ID", "Barcode", "Equipment Name", "Category", "Status", "Location"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        Theme.styleTable(table);

        List<Equipment> list;
        if (statusFilter == null) {
            list = equipmentDAO.getAllEquipment();
        } else {
            list = equipmentDAO.getEquipmentByStatus(statusFilter);
        }
        for (Equipment eq : list) {
            model.addRow(new Object[]{
                    eq.getEquipmentId(), eq.getBarcode(), eq.getEquipmentName(),
                    eq.getCategoryName(), eq.getStatus(), eq.getLocation()
            });
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        scroll.getViewport().setBackground(Color.WHITE);
        page.add(scroll, BorderLayout.CENTER);

        return page;
    }

    // ========== Search ==========
    private JPanel createSearchPage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setOpaque(false);
        page.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel header = new JLabel("Search Equipment by Barcode");
        header.setFont(Theme.FONT_TITLE);
        header.setForeground(Theme.TEXT_PRIMARY);
        page.add(header, BorderLayout.NORTH);

        // Search bar
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setOpaque(false);
        JTextField searchField = Theme.createTextField("Enter barcode...");
        searchField.setPreferredSize(new Dimension(300, 40));
        JButton searchBtn = Theme.createPrimaryButton("Search");
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);

        // Results card
        JPanel resultCard = Theme.createCard();
        resultCard.setLayout(new BorderLayout());
        JLabel resultText = new JLabel("Enter a barcode and click Search");
        resultText.setFont(Theme.FONT_BODY);
        resultText.setForeground(Theme.TEXT_SECONDARY);
        resultCard.add(resultText);

        JPanel topSection = new JPanel(new BorderLayout(0, 16));
        topSection.setOpaque(false);
        topSection.add(searchPanel, BorderLayout.NORTH);
        topSection.add(resultCard, BorderLayout.CENTER);

        page.add(topSection, BorderLayout.CENTER);

        // Search action
        Runnable doSearch = () -> {
            String barcode = searchField.getText().trim();
            if (barcode.isEmpty()) return;
            Equipment eq = equipmentDAO.getEquipmentByBarcode(barcode);
            if (eq == null) {
                resultText.setText("<html><b>Equipment not found</b> for barcode: " + barcode + "</html>");
            } else {
                resultText.setText(String.format(
                    "<html><div style='padding:8px'>" +
                    "<h2 style='color:#2962ff'>%s</h2>" +
                    "<table cellpadding='4'>" +
                    "<tr><td><b>ID:</b></td><td>%d</td></tr>" +
                    "<tr><td><b>Barcode:</b></td><td>%s</td></tr>" +
                    "<tr><td><b>Category:</b></td><td>%s</td></tr>" +
                    "<tr><td><b>Status:</b></td><td><span style='color:%s'>%s</span></td></tr>" +
                    "<tr><td><b>Description:</b></td><td>%s</td></tr>" +
                    "<tr><td><b>Purchase Date:</b></td><td>%s</td></tr>" +
                    "<tr><td><b>Value:</b></td><td>PHP %s</td></tr>" +
                    "<tr><td><b>Location:</b></td><td>%s</td></tr>" +
                    "</table></div></html>",
                    eq.getEquipmentName(), eq.getEquipmentId(), eq.getBarcode(),
                    eq.getCategoryName(),
                    "AVAILABLE".equals(eq.getStatus()) ? "#2ea043" : "#dc3545", eq.getStatus(),
                    eq.getDescription() != null ? eq.getDescription() : "N/A",
                    eq.getPurchaseDate() != null ? eq.getPurchaseDate() : "N/A",
                    String.format("%.2f", eq.getValue()),
                    eq.getLocation()
                ));
            }
        };
        searchBtn.addActionListener(e -> doSearch.run());
        searchField.addActionListener(e -> doSearch.run());

        return page;
    }

    // ========== Borrow Records ==========
    private JPanel createRecordsPage() {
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

        for (BorrowRecord r : borrowRecordDAO.getAllBorrowRecords()) {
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

    // ========== Unreturned ==========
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

        for (BorrowRecord r : borrowRecordDAO.getUnreturnedRecords()) {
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

    // ========== History by Class ==========
    private JPanel createHistoryByClassPage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setOpaque(false);
        page.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel header = new JLabel("Borrow History by Class");
        header.setFont(Theme.FONT_TITLE);
        header.setForeground(Theme.TEXT_PRIMARY);
        page.add(header, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setOpaque(false);
        JTextField classIdField = Theme.createTextField("Enter Class ID");
        classIdField.setPreferredSize(new Dimension(200, 40));
        JButton searchBtn = Theme.createPrimaryButton("Search");
        searchPanel.add(classIdField);
        searchPanel.add(searchBtn);

        String[] cols = {"ID", "Borrower", "Date", "Type", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        Theme.styleTable(table);

        Runnable doSearch = () -> {
            try {
                int classId = Integer.parseInt(classIdField.getText().trim());
                model.setRowCount(0);
                List<BorrowRecord> records = borrowRecordDAO.getBorrowRecordsByClass(classId);
                for (BorrowRecord r : records) {
                    model.addRow(new Object[]{
                            r.getBorrowId(), r.getBorrowerName(),
                            r.getBorrowDate(), r.getBorrowType(), r.getReturnStatus()
                    });
                }
                if (records.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "No records found for Class ID: " + classId,
                            "No Results", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid Class ID.",
                        "Invalid Input", JOptionPane.WARNING_MESSAGE);
            }
        };
        searchBtn.addActionListener(e -> doSearch.run());
        classIdField.addActionListener(e -> doSearch.run());

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel topSection = new JPanel(new BorderLayout(0, 12));
        topSection.setOpaque(false);
        topSection.add(searchPanel, BorderLayout.NORTH);
        page.add(topSection, BorderLayout.NORTH);
        page.add(scroll, BorderLayout.CENTER);

        return page;
    }

    // ========== History by Borrower ==========
    private JPanel createHistoryByBorrowerPage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setOpaque(false);
        page.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel header = new JLabel("Borrow History by Borrower");
        header.setFont(Theme.FONT_TITLE);
        header.setForeground(Theme.TEXT_PRIMARY);
        page.add(header, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setOpaque(false);
        JTextField borrowerIdField = Theme.createTextField("Enter Borrower ID");
        borrowerIdField.setPreferredSize(new Dimension(200, 40));
        JButton searchBtn = Theme.createPrimaryButton("Search");
        searchPanel.add(borrowerIdField);
        searchPanel.add(searchBtn);

        String[] cols = {"ID", "Activity", "Borrow Date", "Expected Return", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        Theme.styleTable(table);

        Runnable doSearch = () -> {
            try {
                int borrowerId = Integer.parseInt(borrowerIdField.getText().trim());
                model.setRowCount(0);
                List<BorrowRecord> records = borrowRecordDAO.getBorrowRecordsByBorrower(borrowerId);
                for (BorrowRecord r : records) {
                    model.addRow(new Object[]{
                            r.getBorrowId(),
                            r.getClassName() != null ? r.getClassName() : "N/A",
                            r.getBorrowDate(), r.getExpectedReturnDate(), r.getReturnStatus()
                    });
                }
                if (records.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "No records found for Borrower ID: " + borrowerId,
                            "No Results", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid Borrower ID.",
                        "Invalid Input", JOptionPane.WARNING_MESSAGE);
            }
        };
        searchBtn.addActionListener(e -> doSearch.run());
        borrowerIdField.addActionListener(e -> doSearch.run());

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel topSection = new JPanel(new BorderLayout(0, 12));
        topSection.setOpaque(false);
        topSection.add(searchPanel, BorderLayout.NORTH);
        page.add(topSection, BorderLayout.NORTH);
        page.add(scroll, BorderLayout.CENTER);

        return page;
    }

    // ========== Check Out Form ==========
    private JPanel createCheckoutPage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setOpaque(false);
        page.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel header = new JLabel("Check Out Equipment");
        header.setFont(Theme.FONT_TITLE);
        header.setForeground(Theme.TEXT_PRIMARY);
        page.add(header, BorderLayout.NORTH);

        JPanel formCard = Theme.createCard();
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(6, 8, 6, 8);

        int row = 0;

        // Borrower ID
        addFormField(formCard, gbc, row++, "Borrower ID:");
        JTextField borrowerIdField = Theme.createTextField("Enter borrower ID");
        addField(formCard, gbc, row++, borrowerIdField);

        // Borrow Type
        addFormField(formCard, gbc, row++, "Borrow Type:");
        JComboBox<String> borrowTypeCombo = new JComboBox<>(new String[]{"CLASS_ACTIVITY", "NON_CLASS_ACTIVITY"});
        borrowTypeCombo.setFont(Theme.FONT_BODY);
        borrowTypeCombo.setPreferredSize(new Dimension(280, 40));
        addField(formCard, gbc, row++, borrowTypeCombo);

        // Class ID / Event ID
        addFormField(formCard, gbc, row++, "Class / Event ID:");
        JTextField classEventIdField = Theme.createTextField("Class ID or Event ID");
        addField(formCard, gbc, row++, classEventIdField);

        // Equipment ID
        addFormField(formCard, gbc, row++, "Equipment ID:");
        JTextField equipmentIdField = Theme.createTextField("Enter equipment ID");
        addField(formCard, gbc, row++, equipmentIdField);

        // Quantity
        addFormField(formCard, gbc, row++, "Quantity:");
        JTextField quantityField = Theme.createTextField("Enter quantity");
        addField(formCard, gbc, row++, quantityField);

        // Expected Return Date
        addFormField(formCard, gbc, row++, "Expected Return Date:");
        JTextField returnDateField = Theme.createTextField("YYYY-MM-DD");
        addField(formCard, gbc, row++, returnDateField);

        // Condition
        addFormField(formCard, gbc, row++, "Condition on Checkout:");
        JComboBox<String> conditionCombo = new JComboBox<>(new String[]{"GOOD", "FAIR", "DAMAGED"});
        conditionCombo.setFont(Theme.FONT_BODY);
        conditionCombo.setPreferredSize(new Dimension(280, 40));
        addField(formCard, gbc, row++, conditionCombo);

        // Notes
        addFormField(formCard, gbc, row++, "Notes (optional):");
        JTextField notesField = Theme.createTextField("Any additional notes");
        addField(formCard, gbc, row++, notesField);

        // Submit button
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(20, 8, 8, 8);
        JButton submitBtn = Theme.createPrimaryButton("Check Out Equipment");
        submitBtn.setPreferredSize(new Dimension(240, 44));
        formCard.add(submitBtn, gbc);

        submitBtn.addActionListener(e -> {
            try {
                int borrowerId = Integer.parseInt(borrowerIdField.getText().trim());
                User borrower = userDAO.getActiveUserById(borrowerId);
                if (borrower == null || (!"BORROWER".equals(borrower.getRole()) && !"FACULTY".equals(borrower.getRole()))) {
                    JOptionPane.showMessageDialog(this, "Borrower not found or inactive.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String borrowType = (String) borrowTypeCombo.getSelectedItem();
                Integer classId = null;
                Integer eventId = null;
                int cid = Integer.parseInt(classEventIdField.getText().trim());

                if ("CLASS_ACTIVITY".equals(borrowType)) {
                    classId = cid;
                    if (!borrowRecordDAO.classExists(classId)) {
                        JOptionPane.showMessageDialog(this, "Class not found.", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                } else {
                    eventId = cid;
                    if (!borrowRecordDAO.eventExists(eventId)) {
                        JOptionPane.showMessageDialog(this, "Event not found.", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }

                int equipmentId = Integer.parseInt(equipmentIdField.getText().trim());
                Equipment equipment = equipmentDAO.getEquipmentById(equipmentId);
                if (equipment == null) {
                    JOptionPane.showMessageDialog(this, "Equipment not found.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (!"AVAILABLE".equals(equipment.getStatus())) {
                    JOptionPane.showMessageDialog(this, "Equipment is not available.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                int quantity = Integer.parseInt(quantityField.getText().trim());
                if (quantity <= 0) {
                    JOptionPane.showMessageDialog(this, "Quantity must be > 0.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String returnDate = returnDateField.getText().trim();
                java.time.LocalDate.parse(returnDate); // validate format

                String condition = (String) conditionCombo.getSelectedItem();
                String notes = notesField.getText().trim();
                if (notes.isEmpty()) notes = null;

                int borrowId = borrowRecordDAO.createBorrowWithProcedure(
                        borrowerId, currentUser.getUserId(), borrowType,
                        classId, eventId, returnDate, notes,
                        equipmentId, quantity, condition
                );

                if (borrowId > 0) {
                    JOptionPane.showMessageDialog(this,
                            "Checkout successful!\nBorrow ID: " + borrowId,
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                    borrowerIdField.setText("");
                    classEventIdField.setText("");
                    equipmentIdField.setText("");
                    quantityField.setText("");
                    returnDateField.setText("");
                    notesField.setText("");
                } else {
                    JOptionPane.showMessageDialog(this, "Checkout failed. Check inputs.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please check numeric fields.", "Invalid Input", JOptionPane.WARNING_MESSAGE);
            } catch (java.time.format.DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Date must be YYYY-MM-DD format.", "Invalid Date", JOptionPane.WARNING_MESSAGE);
            }
        });

        JScrollPane scroll = new JScrollPane(formCard);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.BG);
        page.add(scroll, BorderLayout.CENTER);

        return page;
    }

    // ========== Log Return Form ==========
    private JPanel createReturnPage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setOpaque(false);
        page.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel header = new JLabel("Log Return Items");
        header.setFont(Theme.FONT_TITLE);
        header.setForeground(Theme.TEXT_PRIMARY);
        page.add(header, BorderLayout.NORTH);

        JPanel formCard = Theme.createCard();
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(6, 8, 6, 8);

        int row = 0;

        addFormField(formCard, gbc, row++, "Borrow ID:");
        JTextField borrowIdField = Theme.createTextField("Enter borrow ID");
        addField(formCard, gbc, row++, borrowIdField);

        addFormField(formCard, gbc, row++, "Equipment ID:");
        JTextField equipmentIdField = Theme.createTextField("Enter equipment ID");
        addField(formCard, gbc, row++, equipmentIdField);

        addFormField(formCard, gbc, row++, "Condition on Return:");
        JComboBox<String> conditionCombo = new JComboBox<>(new String[]{"GOOD", "FAIR", "DAMAGED"});
        conditionCombo.setFont(Theme.FONT_BODY);
        conditionCombo.setPreferredSize(new Dimension(280, 40));
        addField(formCard, gbc, row++, conditionCombo);

        addFormField(formCard, gbc, row++, "Damage Notes (optional):");
        JTextField damageNotesField = Theme.createTextField("Describe any damage");
        addField(formCard, gbc, row++, damageNotesField);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(20, 8, 8, 8);
        JButton submitBtn = Theme.createPrimaryButton("Log Return");
        submitBtn.setPreferredSize(new Dimension(240, 44));
        formCard.add(submitBtn, gbc);

        submitBtn.addActionListener(e -> {
            try {
                int borrowId = Integer.parseInt(borrowIdField.getText().trim());
                if (!borrowRecordDAO.borrowRecordExists(borrowId)) {
                    JOptionPane.showMessageDialog(this, "Borrow record not found.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String status = borrowRecordDAO.getBorrowRecordStatus(borrowId);
                if (status == null || "RETURNED".equals(status)) {
                    JOptionPane.showMessageDialog(this, "Record already returned or invalid.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                int equipmentId = Integer.parseInt(equipmentIdField.getText().trim());
                if (!borrowRecordDAO.borrowDetailExists(borrowId, equipmentId)) {
                    JOptionPane.showMessageDialog(this, "Equipment not part of this borrow record.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String condition = (String) conditionCombo.getSelectedItem();
                String damageNotes = damageNotesField.getText().trim();
                if (damageNotes.isEmpty()) damageNotes = null;

                boolean detailUpdated = borrowRecordDAO.updateBorrowDetailReturn(borrowId, equipmentId, condition, damageNotes);
                boolean recordUpdated = borrowRecordDAO.markBorrowRecordReturned(borrowId);
                String equipmentStatus = "DAMAGED".equals(condition) ? "MAINTENANCE" : "AVAILABLE";
                boolean equipmentUpdated = equipmentDAO.updateEquipmentStatus(equipmentId, equipmentStatus);

                if (detailUpdated && recordUpdated && equipmentUpdated) {
                    JOptionPane.showMessageDialog(this, "Return logged successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    borrowIdField.setText("");
                    equipmentIdField.setText("");
                    damageNotesField.setText("");
                } else {
                    JOptionPane.showMessageDialog(this, "Return update incomplete. Verify the record.", "Warning", JOptionPane.WARNING_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please check numeric fields.", "Invalid Input", JOptionPane.WARNING_MESSAGE);
            }
        });

        JScrollPane scroll = new JScrollPane(formCard);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.BG);
        page.add(scroll, BorderLayout.CENTER);

        return page;
    }

    // ========== Helpers ==========
    private void addFormField(JPanel panel, GridBagConstraints gbc, int row, String label) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.FONT_BODY);
        lbl.setForeground(Theme.TEXT_SECONDARY);
        panel.add(lbl, gbc);
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row, JComponent field) {
        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }
}

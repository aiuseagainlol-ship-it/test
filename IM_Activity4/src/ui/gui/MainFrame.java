package ui.gui;

import models.User;
import utils.DatabaseConnection;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Main application frame - manages navigation between login and role-based panels
 */
public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private User currentUser;

    public MainFrame() {
        setTitle("Equipment Borrowing System - Saint Louis University");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 700));
        setSize(1200, 750);
        setLocationRelativeTo(null);

        // Set look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Icon
        //setIconImage(createAppIcon());

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        // Login panel
        contentPanel.add(new LoginPanel(this), "LOGIN");

        add(contentPanel);
        cardLayout.show(contentPanel, "LOGIN");

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                DatabaseConnection.closeConnection();
            }
        });
    }

    /**
     * Called when login succeeds - navigates to appropriate dashboard
     */
    public void onLoginSuccess(User user) {
        this.currentUser = user;

        // Remove old dashboard if exists
        if (contentPanel.getComponentCount() > 1) {
            contentPanel.remove(1);
        }

        JPanel dashboard = createDashboard(user);
        contentPanel.add(dashboard, "DASHBOARD");
        cardLayout.show(contentPanel, "DASHBOARD");

        // Refresh frame
        revalidate();
        repaint();
    }

    /**
     * Logout and return to login screen
     */
    public void logout() {
        this.currentUser = null;
        cardLayout.show(contentPanel, "LOGIN");
        // Remove dashboard
        if (contentPanel.getComponentCount() > 1) {
            contentPanel.remove(1);
        }
        revalidate();
        repaint();
    }

    private JPanel createDashboard(User user) {
        switch (user.getRole()) {
            case "ADMIN":
                return new AdminDashboardPanel(this, user);
            case "CUSTODIAN":
                return new CustodianDashboardPanel(this, user);
            case "BORROWER":
                return new BorrowerDashboardPanel(this, user);
            default:
                JPanel p = new JPanel(new BorderLayout());
                p.add(new JLabel("Unknown role: " + user.getRole(), SwingConstants.CENTER));
                return p;
        }
    }
}

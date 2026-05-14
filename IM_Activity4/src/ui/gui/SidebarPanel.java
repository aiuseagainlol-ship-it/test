package ui.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Sidebar navigation panel with role-based menu items
 */
public class SidebarPanel extends JPanel {
    private List<SidebarItem> items = new ArrayList<>();
    private SidebarItem activeItem;
    private JLabel userLabel;
    private JLabel roleLabel;
    private JPanel itemsPanel;
    private Runnable onLogout;

    public SidebarPanel(String userName, String role) {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(Theme.SIDEBAR_WIDTH, 0));
        setBackground(Theme.SIDEBAR_BG);

        // Header with logo/title
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(24, 20, 16, 20));

        JLabel logo = new JLabel("⚙");
        logo.setFont(new Font("Segoe UI", Font.PLAIN, 32));
        logo.setForeground(Theme.ACCENT);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(logo);
        header.add(Box.createVerticalStrut(8));

        JLabel title = new JLabel("Equipment");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(title);

        JLabel subtitle = new JLabel("Borrowing System");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(150, 160, 180));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(subtitle);

        add(header, BorderLayout.NORTH);

        // Menu items
        itemsPanel = new JPanel();
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        itemsPanel.setOpaque(false);
        itemsPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));

        JScrollPane scroll = new JScrollPane(itemsPanel);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(scroll, BorderLayout.CENTER);

        // Footer with user info and logout
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(12, 16, 16, 16));

        JPanel userInfo = new JPanel();
        userInfo.setLayout(new BoxLayout(userInfo, BoxLayout.Y_AXIS));
        userInfo.setOpaque(false);

        userLabel = new JLabel(userName);
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        userLabel.setForeground(Color.WHITE);
        userInfo.add(userLabel);

        roleLabel = new JLabel(role);
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        roleLabel.setForeground(new Color(150, 160, 180));
        userInfo.add(roleLabel);

        footer.add(userInfo, BorderLayout.CENTER);

        JButton logoutBtn = new JButton("⏻") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) {
                    g2.setColor(new Color(220, 53, 69, 40));
                } else {
                    g2.setColor(new Color(255, 255, 255, 15));
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        logoutBtn.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        logoutBtn.setForeground(new Color(200, 200, 200));
        logoutBtn.setBorderPainted(false);
        logoutBtn.setContentAreaFilled(false);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.setPreferredSize(new Dimension(36, 36));
        logoutBtn.setToolTipText("Logout");
        logoutBtn.addActionListener(e -> { if (onLogout != null) onLogout.run(); });
        footer.add(logoutBtn, BorderLayout.EAST);

        add(footer, BorderLayout.SOUTH);
    }

    public void addMenuItem(String icon, String label, Runnable action) {
        SidebarItem item = new SidebarItem(icon, label, action);
        items.add(item);
        itemsPanel.add(item);
        itemsPanel.add(Box.createVerticalStrut(2));
        if (items.size() == 1) setActiveItem(item);
        revalidate();
    }

    public void setActiveItem(SidebarItem item) {
        if (activeItem != null) activeItem.setActive(false);
        activeItem = item;
        if (item != null) item.setActive(true);
        repaint();
    }

    public void setOnLogout(Runnable onLogout) {
        this.onLogout = onLogout;
    }

    public void setUserName(String name) {
        userLabel.setText(name);
    }

    /**
     * A single sidebar menu item
     */
    public class SidebarItem extends JPanel {
        private String label;
        private Runnable action;
        private boolean active = false;
        private boolean hovered = false;
        private JLabel iconLabel;
        private JLabel textLabel;

        public SidebarItem(String icon, String label, Runnable action) {
            this.label = label;
            this.action = action;
            setLayout(new BorderLayout());
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));

            iconLabel = new JLabel(icon);
            iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            iconLabel.setPreferredSize(new Dimension(32, 42));
            iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
            add(iconLabel, BorderLayout.WEST);

            textLabel = new JLabel(label);
            textLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            add(textLabel, BorderLayout.CENTER);

            updateColors();

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
                @Override
                public void mouseClicked(MouseEvent e) {
                    setActiveItem(SidebarItem.this);
                    if (action != null) action.run();
                }
            });
        }

        public void setActive(boolean active) {
            this.active = active;
            updateColors();
            repaint();
        }

        private void updateColors() {
            if (active) {
                iconLabel.setForeground(Theme.ACCENT);
                textLabel.setForeground(Color.WHITE);
            } else {
                iconLabel.setForeground(new Color(150, 160, 180));
                textLabel.setForeground(new Color(180, 190, 200));
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int h = getHeight();
            int w = getWidth();
            if (active) {
                g2.setColor(Theme.SIDEBAR_ACTIVE);
                g2.fillRoundRect(8, 4, w - 16, h - 8, 8, 8);
            } else if (hovered) {
                g2.setColor(Theme.SIDEBAR_HOVER);
                g2.fillRoundRect(8, 4, w - 16, h - 8, 8, 8);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}

import ui.gui.MainFrame;
import utils.DatabaseConnection;

import javax.swing.*;
import java.awt.*;

/**
 * Main Application Class
 * Equipment Borrowing System - Entry point for the application
 * This application manages the borrowing of equipment in laboratory classes
 */
public class Main {
    public static void main(String[] args) {
        // Set system properties for better rendering
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        try {
            // Try to load database early to catch connection issues
            DatabaseConnection.getConnection();
            DatabaseConnection.closeConnection();
        } catch (Exception e) {
            System.err.println("Warning: Database connection could not be established.");
            System.err.println("The application will still launch, but database operations may fail.");
            System.err.println("Error: " + e.getMessage());
        }

        // Launch GUI on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}

            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}

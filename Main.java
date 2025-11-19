package miniroyale;

import javax.swing.*;

/**
 * MiniRoyale - Intense 2D Battle Game
 * Main entry point with login system
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Set system look and feel
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            // Start with login screen
            new LoginFrame().setVisible(true);
            
            System.out.println("=== MINIROYALE STARTED ===");
            System.out.println("Mini Militia-Style Combat Game");
            System.out.println("- Detailed character models");
            System.out.println("- 4-layer parallax backgrounds");
            System.out.println("- Aggressive combat system");
            System.out.println("- Smart tactical AI");
        });
    }
}

package smartcampus;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import smartcampus.view.LoginFrame;

/**
 * Application entry point for the Smart Campus Management System.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
                // Fallback to default Swing Look and Feel
            }
            new LoginFrame().setVisible(true);
        });
    }
}

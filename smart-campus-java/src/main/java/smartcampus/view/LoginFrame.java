package smartcampus.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import smartcampus.controller.AuthController;
import smartcampus.database.DatabaseConnection;
import smartcampus.model.User;
import smartcampus.util.CampusException;
import smartcampus.util.UITheme;

/**
 * Login screen supporting Admin and Student authentication.
 */
public class LoginFrame extends JFrame {
    private final AuthController authController = new AuthController();
    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginFrame() {
        setTitle("Smart Campus Management System - Sign In");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(860, 520);
        setMinimumSize(new Dimension(780, 480));
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new GridLayout(1, 2));

        // Left branding panel
        JPanel leftPanel = new JPanel(new BorderLayout(0, 16));
        leftPanel.setBackground(UITheme.BG_SIDEBAR);
        leftPanel.setBorder(BorderFactory.createEmptyBorder(44, 40, 44, 40));

        JLabel brandLabel = new JLabel("SmartCampus");
        brandLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        brandLabel.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                "<html><body style='width:280px; color:#cbd5e1; line-height:1.5;'>"
                + "Unified campus operations for Student Records, Lost &amp; Found tracking, "
                + "Peer Skill Sharing, and Emergency Alerts."
                + "</body></html>"
        );
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));

        JLabel credHint = new JLabel(
                "<html><body style='color:#94a3b8; font-size:11px;'>"
                + "<b>Test Credentials</b><br/>"
                + "Admin: admin / admin123<br/>"
                + "Student: student1 / student123"
                + "</body></html>"
        );

        JPanel leftContent = new JPanel(new BorderLayout(0, 16));
        leftContent.setOpaque(false);
        leftContent.add(brandLabel, BorderLayout.NORTH);
        leftContent.add(subtitle, BorderLayout.CENTER);

        leftPanel.add(leftContent, BorderLayout.NORTH);
        leftPanel.add(credHint, BorderLayout.SOUTH);

        // Right login form panel
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setBorder(BorderFactory.createEmptyBorder(40, 44, 40, 44));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.weightx = 1.0;

        JLabel formTitle = new JLabel("Account Sign In");
        formTitle.setFont(UITheme.FONT_DISPLAY);
        formTitle.setForeground(UITheme.TEXT_PRIMARY);
        gbc.gridy = 0;
        rightPanel.add(formTitle, gbc);

        JLabel formDesc = new JLabel("Enter your campus credentials to continue.");
        formDesc.setFont(UITheme.FONT_BODY);
        formDesc.setForeground(UITheme.TEXT_MUTED);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 20, 0);
        rightPanel.add(formDesc, gbc);

        JLabel userLbl = new JLabel("Username");
        userLbl.setFont(UITheme.FONT_BODY_BOLD);
        userLbl.setForeground(UITheme.TEXT_PRIMARY);
        gbc.gridy = 2;
        gbc.insets = new Insets(4, 0, 4, 0);
        rightPanel.add(userLbl, gbc);

        usernameField = UITheme.styledField(20);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 12, 0);
        rightPanel.add(usernameField, gbc);

        JLabel passLbl = new JLabel("Password");
        passLbl.setFont(UITheme.FONT_BODY_BOLD);
        passLbl.setForeground(UITheme.TEXT_PRIMARY);
        gbc.gridy = 4;
        gbc.insets = new Insets(4, 0, 4, 0);
        rightPanel.add(passLbl, gbc);

        passwordField = new JPasswordField(20);
        passwordField.setFont(UITheme.FONT_BODY);
        passwordField.setBorder(UITheme.inputBorder());
        passwordField.setPreferredSize(new Dimension(passwordField.getPreferredSize().width, 36));
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 20, 0);
        rightPanel.add(passwordField, gbc);

        JButton loginButton = UITheme.primaryButton("Sign In");
        loginButton.addActionListener(e -> performLogin());
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 10, 0);
        rightPanel.add(loginButton, gbc);

        JButton dbCheckButton = UITheme.secondaryButton("Test MySQL Connection");
        dbCheckButton.addActionListener(e -> checkDbConnection());
        gbc.gridy = 7;
        rightPanel.add(dbCheckButton, gbc);

        getRootPane().setDefaultButton(loginButton);

        root.add(leftPanel);
        root.add(rightPanel);
        setContentPane(root);
    }

    private void performLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        try {
            User user = authController.login(username, password);
            DashboardFrame dashboard = new DashboardFrame(user);
            dashboard.setVisible(true);
            dispose();
        } catch (CampusException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Authentication Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void checkDbConnection() {
        if (DatabaseConnection.testConnection()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Connected successfully to MySQL database 'smart_campus'.",
                    "Database Connection OK",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Could not connect to MySQL. Ensure MySQL is running and 'smart_campus' schema is imported.",
                    "Database Connection Failed",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }
}

package smartcampus.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import smartcampus.controller.AuthController;
import smartcampus.controller.EmergencyAlertController;
import smartcampus.controller.LostFoundController;
import smartcampus.controller.SkillController;
import smartcampus.controller.StudentController;
import smartcampus.model.EmergencyAlert;
import smartcampus.model.LostFoundItem;
import smartcampus.model.User;
import smartcampus.util.CampusException;
import smartcampus.util.UITheme;

/**
 * Main Role-Based Dashboard Frame for Admin and Student users.
 */
public class DashboardFrame extends JFrame {
    private static final String CARD_OVERVIEW = "OVERVIEW";
    private static final String CARD_STUDENTS = "STUDENTS";
    private static final String CARD_LOST_FOUND = "LOST_FOUND";
    private static final String CARD_SKILLS = "SKILLS";
    private static final String CARD_ALERTS = "ALERTS";

    private final User currentUser;
    private final AuthController authController = new AuthController();
    private final StudentController studentController = new StudentController();
    private final LostFoundController lostFoundController = new LostFoundController();
    private final SkillController skillController = new SkillController();
    private final EmergencyAlertController alertController = new EmergencyAlertController();

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainViewport = new JPanel(cardLayout);
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();

    private JLabel headerBreadcrumb;
    private JLabel kpiStudentsVal = new JLabel("0");
    private JLabel kpiLostFoundVal = new JLabel("0");
    private JLabel kpiSkillsVal = new JLabel("0");
    private JLabel kpiAlertsVal = new JLabel("0");
    private JPanel recentAlertsContainer;

    private StudentPanel studentPanel;
    private LostFoundPanel lostFoundPanel;
    private SkillSharingPanel skillSharingPanel;
    private EmergencyAlertPanel emergencyAlertPanel;

    public DashboardFrame(User user) {
        this.currentUser = user;
        setTitle("Smart Campus Management System - " + (user.isAdmin() ? "Admin Portal" : "Student Portal"));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 760);
        setMinimumSize(new Dimension(1024, 660));
        setLocationRelativeTo(null);
        initUI();
        refreshOverview();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_CANVAS);

        root.add(buildSidebar(), BorderLayout.WEST);

        JPanel rightArea = new JPanel(new BorderLayout());
        rightArea.setBackground(UITheme.BG_CANVAS);
        rightArea.add(buildTopHeader(), BorderLayout.NORTH);

        studentPanel = new StudentPanel(currentUser);
        lostFoundPanel = new LostFoundPanel(currentUser);
        skillSharingPanel = new SkillSharingPanel(currentUser);
        emergencyAlertPanel = new EmergencyAlertPanel(currentUser);

        mainViewport.setBackground(UITheme.BG_CANVAS);
        mainViewport.add(buildOverviewPanel(), CARD_OVERVIEW);
        mainViewport.add(studentPanel, CARD_STUDENTS);
        mainViewport.add(lostFoundPanel, CARD_LOST_FOUND);
        mainViewport.add(skillSharingPanel, CARD_SKILLS);
        mainViewport.add(emergencyAlertPanel, CARD_ALERTS);

        rightArea.add(mainViewport, BorderLayout.CENTER);
        root.add(rightArea, BorderLayout.CENTER);

        setContentPane(root);
        switchCard(CARD_OVERVIEW, "Dashboard Overview");
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(248, 0));
        sidebar.setBackground(UITheme.BG_SIDEBAR);
        sidebar.setBorder(BorderFactory.createEmptyBorder(24, 16, 20, 16));

        JLabel brand = new JLabel("SmartCampus");
        brand.setFont(new Font("SansSerif", Font.BOLD, 20));
        brand.setForeground(Color.WHITE);
        brand.setBorder(BorderFactory.createEmptyBorder(0, 8, 24, 8));

        JPanel navList = new JPanel();
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setOpaque(false);

        addNavButton(navList, CARD_OVERVIEW, "Overview", "Dashboard Overview");
        addNavButton(navList, CARD_STUDENTS, currentUser.isAdmin() ? "Student Management" : "Student Directory", "Students");
        addNavButton(navList, CARD_LOST_FOUND, "Lost & Found", "Lost & Found");
        addNavButton(navList, CARD_SKILLS, "Skill Sharing", "Skill Sharing");
        addNavButton(navList, CARD_ALERTS, "Emergency Alerts", "Emergency Alerts");

        JPanel topWrap = new JPanel(new BorderLayout());
        topWrap.setOpaque(false);
        topWrap.add(brand, BorderLayout.NORTH);
        topWrap.add(navList, BorderLayout.CENTER);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(UITheme.FONT_BODY_BOLD);
        logoutBtn.setForeground(new Color(248, 113, 113));
        logoutBtn.setBackground(new Color(30, 41, 59));
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.setHorizontalAlignment(SwingConstants.LEFT);
        logoutBtn.addActionListener(e -> handleLogout());

        sidebar.add(topWrap, BorderLayout.NORTH);
        sidebar.add(logoutBtn, BorderLayout.SOUTH);
        return sidebar;
    }

    private void addNavButton(JPanel container, String cardKey, String label, String breadcrumbTitle) {
        JButton btn = new JButton(label);
        btn.setFont(UITheme.FONT_BODY_BOLD);
        btn.setForeground(new Color(203, 213, 225));
        btn.setBackground(UITheme.BG_SIDEBAR);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> switchCard(cardKey, breadcrumbTitle));

        navButtons.put(cardKey, btn);
        container.add(btn);
        container.add(Box.createVerticalStrut(4));
    }

    private JPanel buildTopHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_SUBTLE),
                BorderFactory.createEmptyBorder(14, 24, 14, 24)
        ));

        headerBreadcrumb = new JLabel("Smart Campus / Dashboard Overview");
        headerBreadcrumb.setFont(UITheme.FONT_HEADING);
        headerBreadcrumb.setForeground(UITheme.TEXT_PRIMARY);

        JLabel userBadge = new JLabel(currentUser.getDisplaySummary());
        userBadge.setFont(UITheme.FONT_BODY);
        userBadge.setForeground(UITheme.TEXT_SECONDARY);

        header.add(headerBreadcrumb, BorderLayout.WEST);
        header.add(userBadge, BorderLayout.EAST);
        return header;
    }

    private JPanel buildOverviewPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBackground(UITheme.BG_CANVAS);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 16, 0));
        kpiRow.setOpaque(false);
        kpiRow.add(UITheme.createKpiCard("Registered Students", kpiStudentsVal, "Active campus directory"));
        kpiRow.add(UITheme.createKpiCard("Pending Lost & Found", kpiLostFoundVal, "Awaiting claim or match"));
        kpiRow.add(UITheme.createKpiCard("Shared Skills", kpiSkillsVal, "Peer mentors available"));
        kpiRow.add(UITheme.createKpiCard("High-Priority Alerts", kpiAlertsVal, "Urgent announcements"));

        JPanel alertsSection = new JPanel(new BorderLayout(0, 12));
        alertsSection.setBackground(Color.WHITE);
        alertsSection.setBorder(UITheme.cardBorder());

        JPanel sectionTop = new JPanel(new BorderLayout());
        sectionTop.setOpaque(false);
        JLabel sectionTitle = new JLabel("Active Emergency & Campus Announcements");
        sectionTitle.setFont(UITheme.FONT_HEADING);
        sectionTitle.setForeground(UITheme.TEXT_PRIMARY);

        JButton refreshBtn = UITheme.secondaryButton("Refresh Data");
        refreshBtn.addActionListener(e -> refreshOverview());

        sectionTop.add(sectionTitle, BorderLayout.WEST);
        sectionTop.add(refreshBtn, BorderLayout.EAST);

        recentAlertsContainer = new JPanel();
        recentAlertsContainer.setLayout(new BoxLayout(recentAlertsContainer, BoxLayout.Y_AXIS));
        recentAlertsContainer.setOpaque(false);

        JScrollPane scroll = new JScrollPane(recentAlertsContainer);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Color.WHITE);

        alertsSection.add(sectionTop, BorderLayout.NORTH);
        alertsSection.add(scroll, BorderLayout.CENTER);

        panel.add(kpiRow, BorderLayout.NORTH);
        panel.add(alertsSection, BorderLayout.CENTER);
        return panel;
    }

    private void switchCard(String cardKey, String title) {
        cardLayout.show(mainViewport, cardKey);
        headerBreadcrumb.setText("Smart Campus / " + title);

        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(cardKey);
            JButton btn = entry.getValue();
            btn.setBackground(active ? UITheme.BG_SIDEBAR_ACTIVE : UITheme.BG_SIDEBAR);
            btn.setForeground(active ? Color.WHITE : new Color(203, 213, 225));
        }

        switch (cardKey) {
            case CARD_OVERVIEW -> refreshOverview();
            case CARD_STUDENTS -> studentPanel.loadStudents();
            case CARD_LOST_FOUND -> lostFoundPanel.loadItems();
            case CARD_SKILLS -> skillSharingPanel.loadSkills();
            case CARD_ALERTS -> emergencyAlertPanel.loadAlerts();
            default -> { }
        }
    }

    private void refreshOverview() {
        try {
            int studentCount = studentController.getAllStudents().size();
            List<LostFoundItem> items = lostFoundController.getAllItems();
            long pendingCount = items.stream()
                    .filter(i -> i.getStatus() == LostFoundItem.Status.PENDING)
                    .count();
            int skillCount = skillController.getAllSkills().size();
            List<EmergencyAlert> alerts = alertController.getAllAlerts();
            long highAlerts = alerts.stream()
                    .filter(a -> a.getPriority() == EmergencyAlert.Priority.HIGH)
                    .count();

            kpiStudentsVal.setText(String.valueOf(studentCount));
            kpiLostFoundVal.setText(String.valueOf(pendingCount));
            kpiSkillsVal.setText(String.valueOf(skillCount));
            kpiAlertsVal.setText(String.valueOf(highAlerts));

            recentAlertsContainer.removeAll();
            if (alerts.isEmpty()) {
                JLabel empty = new JLabel("No active campus alerts.");
                empty.setFont(UITheme.FONT_BODY);
                empty.setForeground(UITheme.TEXT_MUTED);
                recentAlertsContainer.add(empty);
            } else {
                for (EmergencyAlert alert : alerts) {
                    recentAlertsContainer.add(createAlertRow(alert));
                    recentAlertsContainer.add(Box.createVerticalStrut(10));
                }
            }
            recentAlertsContainer.revalidate();
            recentAlertsContainer.repaint();
        } catch (CampusException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Dashboard Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createAlertRow(EmergencyAlert alert) {
        boolean isHigh = alert.getPriority() == EmergencyAlert.Priority.HIGH;
        JPanel row = new JPanel(new BorderLayout(8, 4));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        row.setBackground(isHigh ? UITheme.STATUS_DANGER_BG : UITheme.BG_CANVAS);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(isHigh ? new Color(252, 165, 165) : UITheme.BORDER_SUBTLE, 1),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));

        JLabel title = new JLabel(alert.getTitle());
        title.setFont(UITheme.FONT_BODY_BOLD);
        title.setForeground(isHigh ? UITheme.STATUS_DANGER : UITheme.TEXT_PRIMARY);

        JLabel meta = new JLabel(alert.getPriority().name() + " Priority · " + alert.getAlertDate());
        meta.setFont(UITheme.FONT_SMALL);
        meta.setForeground(isHigh ? UITheme.STATUS_DANGER : UITheme.TEXT_MUTED);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(title, BorderLayout.WEST);
        top.add(meta, BorderLayout.EAST);

        JLabel desc = new JLabel("<html><body style='width:720px;'>" + alert.getDescription() + "</body></html>");
        desc.setFont(UITheme.FONT_BODY);
        desc.setForeground(UITheme.TEXT_SECONDARY);

        row.add(top, BorderLayout.NORTH);
        row.add(desc, BorderLayout.CENTER);
        return row;
    }

    private void handleLogout() {
        authController.logout(currentUser);
        new LoginFrame().setVisible(true);
        dispose();
    }
}

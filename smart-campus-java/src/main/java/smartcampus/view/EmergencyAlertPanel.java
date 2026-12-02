package smartcampus.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import smartcampus.controller.EmergencyAlertController;
import smartcampus.model.EmergencyAlert;
import smartcampus.model.User;
import smartcampus.util.CampusException;
import smartcampus.util.UITheme;

/**
 * Emergency Alerts Swing Panel.
 * Highlights HIGH priority announcements visually in the table.
 * Admins can publish and delete alerts; Students can view and search notifications.
 */
public class EmergencyAlertPanel extends JPanel {
    private final User currentUser;
    private final EmergencyAlertController controller = new EmergencyAlertController();

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField searchField = UITheme.styledField(22);

    private final JTextField titleField = UITheme.styledField(16);
    private final JTextArea descArea = new JTextArea(4, 16);
    private final JTextField dateField = UITheme.styledField(12);
    private final JComboBox<EmergencyAlert.Priority> priorityCombo =
            new JComboBox<>(EmergencyAlert.Priority.values());

    public EmergencyAlertPanel(User user) {
        this.currentUser = user;
        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        String[] cols = {"ID", "Priority", "Title", "Description", "Date"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UITheme.styleTable(table);
        installPriorityHighlighter();

        dateField.setText(LocalDate.now().toString());

        add(buildToolbar(), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
        loadAlerts();
    }

    private void installPriorityHighlighter() {
        DefaultTableCellRenderer highlightRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        tbl, value, isSelected, hasFocus, row, col);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                String priority = String.valueOf(tbl.getValueAt(row, 1));
                if (!isSelected) {
                    if ("HIGH".equals(priority)) {
                        lbl.setBackground(UITheme.STATUS_DANGER_BG);
                        lbl.setForeground(UITheme.STATUS_DANGER);
                        lbl.setFont(UITheme.FONT_BODY_BOLD);
                    } else if ("MEDIUM".equals(priority)) {
                        lbl.setBackground(new Color(255, 251, 235));
                        lbl.setForeground(UITheme.TEXT_PRIMARY);
                        lbl.setFont(col == 1 ? UITheme.FONT_BODY_BOLD : UITheme.FONT_BODY);
                    } else {
                        lbl.setBackground(Color.WHITE);
                        lbl.setForeground(UITheme.TEXT_PRIMARY);
                        lbl.setFont(UITheme.FONT_BODY);
                    }
                }
                return lbl;
            }
        };
        table.setDefaultRenderer(Object.class, highlightRenderer);
    }

    private JPanel buildToolbar() {
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(UITheme.cardBorder());

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        JButton searchBtn = UITheme.primaryButton("Search");
        JButton resetBtn = UITheme.secondaryButton("All Alerts");
        searchBtn.addActionListener(e -> searchAlerts());
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            loadAlerts();
        });
        left.add(new JLabel("Filter Alerts:"));
        left.add(searchField);
        left.add(searchBtn);
        left.add(resetBtn);
        toolbar.add(left, BorderLayout.WEST);

        if (currentUser.isAdmin()) {
            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            right.setOpaque(false);
            JButton deleteBtn = UITheme.dangerButton("Delete Selected");
            deleteBtn.addActionListener(e -> deleteSelected());
            right.add(deleteBtn);
            toolbar.add(right, BorderLayout.EAST);
        }
        return toolbar;
    }

    private JPanel buildContent() {
        JPanel content = new JPanel(new BorderLayout(16, 0));
        content.setOpaque(false);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_SUBTLE));
        scroll.getViewport().setBackground(Color.WHITE);
        content.add(scroll, BorderLayout.CENTER);

        if (currentUser.isAdmin()) {
            content.add(buildCreateAlertForm(), BorderLayout.EAST);
        }
        return content;
    }

    private JPanel buildCreateAlertForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(UITheme.cardBorder());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.weightx = 1.0;

        JLabel title = new JLabel("Publish Emergency Alert");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 12, 0);
        form.add(title, gbc);

        int r = 1;
        r = addRow(form, gbc, r, "Alert Title", titleField);
        r = addRow(form, gbc, r, "Priority Level", priorityCombo);
        r = addRow(form, gbc, r, "Alert Date (YYYY-MM-DD)", dateField);

        JLabel descLbl = new JLabel("Description");
        descLbl.setFont(UITheme.FONT_SMALL);
        gbc.gridy = r++;
        gbc.insets = new Insets(4, 0, 2, 0);
        form.add(descLbl, gbc);

        descArea.setFont(UITheme.FONT_BODY);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setBorder(UITheme.inputBorder());
        gbc.gridy = r++;
        gbc.insets = new Insets(0, 0, 12, 0);
        form.add(new JScrollPane(descArea), gbc);

        JButton publishBtn = UITheme.dangerButton("Broadcast Alert");
        publishBtn.addActionListener(e -> createAlert());
        gbc.gridy = r;
        form.add(publishBtn, gbc);

        return form;
    }

    private int addRow(JPanel panel, GridBagConstraints gbc, int row, String label, Component comp) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.FONT_SMALL);
        lbl.setForeground(UITheme.TEXT_SECONDARY);
        gbc.gridy = row++;
        gbc.insets = new Insets(4, 0, 2, 0);
        panel.add(lbl, gbc);

        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 8, 0);
        panel.add(comp, gbc);
        return row;
    }

    public final void loadAlerts() {
        try {
            renderAlerts(controller.getAllAlerts());
        } catch (CampusException ex) {
            showError(ex.getMessage());
        }
    }

    private void searchAlerts() {
        try {
            renderAlerts(controller.searchAlerts(searchField.getText()));
        } catch (CampusException ex) {
            showError(ex.getMessage());
        }
    }

    private void renderAlerts(List<EmergencyAlert> alerts) {
        tableModel.setRowCount(0);
        for (EmergencyAlert a : alerts) {
            tableModel.addRow(new Object[]{
                    a.getAlertId(),
                    a.getPriority().name(),
                    a.getTitle(),
                    a.getDescription(),
                    a.getAlertDate().toString()
            });
        }
    }

    private void createAlert() {
        try {
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            EmergencyAlert alert = new EmergencyAlert(
                    0,
                    titleField.getText().trim(),
                    descArea.getText().trim(),
                    date,
                    (EmergencyAlert.Priority) priorityCombo.getSelectedItem(),
                    currentUser.getUserId()
            );
            controller.createAlert(alert, currentUser.getUsername());
            loadAlerts();
            titleField.setText("");
            descArea.setText("");
            JOptionPane.showMessageDialog(this, "Emergency alert published.");
        } catch (DateTimeParseException ex) {
            showError("Enter date in YYYY-MM-DD format.");
        } catch (CampusException ex) {
            showError(ex.getMessage());
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showError("Select an alert row to delete.");
            return;
        }
        int id = Integer.parseInt(String.valueOf(tableModel.getValueAt(row, 0)));
        try {
            controller.deleteAlert(id, currentUser.getUsername());
            loadAlerts();
        } catch (CampusException ex) {
            showError(ex.getMessage());
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Emergency Alert Error", JOptionPane.ERROR_MESSAGE);
    }
}

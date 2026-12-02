package smartcampus.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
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
import javax.swing.table.DefaultTableModel;
import smartcampus.controller.LostFoundController;
import smartcampus.model.LostFoundItem;
import smartcampus.model.User;
import smartcampus.util.CampusException;
import smartcampus.util.UITheme;

/**
 * Lost & Found Swing Panel.
 * Students report lost/found items and search. Admins can update Claimed/Pending status.
 */
public class LostFoundPanel extends JPanel {
    private final User currentUser;
    private final LostFoundController controller = new LostFoundController();

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField searchField = UITheme.styledField(22);

    private final JComboBox<LostFoundItem.ReportType> typeCombo =
            new JComboBox<>(LostFoundItem.ReportType.values());
    private final JTextField itemNameField = UITheme.styledField(16);
    private final JTextArea descArea = new JTextArea(3, 16);
    private final JTextField locationField = UITheme.styledField(16);
    private final JTextField dateField = UITheme.styledField(12);
    private final JTextField contactField = UITheme.styledField(16);

    public LostFoundPanel(User user) {
        this.currentUser = user;
        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        String[] cols = {"ID", "Type", "Item Name", "Location", "Date", "Contact", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UITheme.styleTable(table);

        dateField.setText(LocalDate.now().toString());

        add(buildToolbar(), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
        loadItems();
    }

    private JPanel buildToolbar() {
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(UITheme.cardBorder());

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        JButton searchBtn = UITheme.primaryButton("Search");
        JButton resetBtn = UITheme.secondaryButton("All Items");
        searchBtn.addActionListener(e -> searchItems());
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            loadItems();
        });
        left.add(new JLabel("Search Item or Location:"));
        left.add(searchField);
        left.add(searchBtn);
        left.add(resetBtn);

        toolbar.add(left, BorderLayout.WEST);

        if (currentUser.isAdmin()) {
            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            right.setOpaque(false);
            JButton claimedBtn = UITheme.primaryButton("Mark Claimed");
            JButton pendingBtn = UITheme.secondaryButton("Mark Pending");
            JButton deleteBtn = UITheme.dangerButton("Delete");

            claimedBtn.addActionListener(e -> updateSelectedStatus(LostFoundItem.Status.CLAIMED));
            pendingBtn.addActionListener(e -> updateSelectedStatus(LostFoundItem.Status.PENDING));
            deleteBtn.addActionListener(e -> deleteSelected());

            right.add(claimedBtn);
            right.add(pendingBtn);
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
        content.add(buildReportForm(), BorderLayout.EAST);
        return content;
    }

    private JPanel buildReportForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(UITheme.cardBorder());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.weightx = 1.0;

        JLabel title = new JLabel("Report Lost or Found Item");
        title.setFont(UITheme.FONT_HEADING);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 12, 0);
        form.add(title, gbc);

        int r = 1;
        r = addLabeled(form, gbc, r, "Report Type", typeCombo);
        r = addLabeled(form, gbc, r, "Item Name", itemNameField);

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
        gbc.insets = new Insets(0, 0, 8, 0);
        form.add(new JScrollPane(descArea), gbc);

        r = addLabeled(form, gbc, r, "Location", locationField);
        r = addLabeled(form, gbc, r, "Date (YYYY-MM-DD)", dateField);
        r = addLabeled(form, gbc, r, "Contact Information", contactField);

        JButton submitBtn = UITheme.primaryButton("Submit Report");
        submitBtn.addActionListener(e -> submitReport());
        gbc.gridy = r;
        gbc.insets = new Insets(10, 0, 0, 0);
        form.add(submitBtn, gbc);

        return form;
    }

    private int addLabeled(JPanel panel, GridBagConstraints gbc, int row, String label, java.awt.Component comp) {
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

    public final void loadItems() {
        try {
            renderItems(controller.getAllItems());
        } catch (CampusException ex) {
            showError(ex.getMessage());
        }
    }

    private void searchItems() {
        try {
            renderItems(controller.searchItems(searchField.getText()));
        } catch (CampusException ex) {
            showError(ex.getMessage());
        }
    }

    private void renderItems(List<LostFoundItem> items) {
        tableModel.setRowCount(0);
        for (LostFoundItem item : items) {
            tableModel.addRow(new Object[]{
                    item.getItemId(),
                    item.getReportType().name(),
                    item.getItemName(),
                    item.getLocation(),
                    item.getReportedDate().toString(),
                    item.getContactInfo(),
                    item.getStatus().name()
            });
        }
    }

    private void submitReport() {
        try {
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            LostFoundItem item = new LostFoundItem(
                    0,
                    (LostFoundItem.ReportType) typeCombo.getSelectedItem(),
                    itemNameField.getText().trim(),
                    descArea.getText().trim(),
                    locationField.getText().trim(),
                    date,
                    contactField.getText().trim(),
                    LostFoundItem.Status.PENDING,
                    currentUser.getUserId()
            );
            controller.reportItem(item, currentUser.getUsername());
            loadItems();
            itemNameField.setText("");
            descArea.setText("");
            locationField.setText("");
            contactField.setText("");
            JOptionPane.showMessageDialog(this, "Report submitted.");
        } catch (DateTimeParseException ex) {
            showError("Enter date in YYYY-MM-DD format.");
        } catch (CampusException ex) {
            showError(ex.getMessage());
        }
    }

    private void updateSelectedStatus(LostFoundItem.Status status) {
        int row = table.getSelectedRow();
        if (row < 0) {
            showError("Select an item in the table first.");
            return;
        }
        int itemId = Integer.parseInt(String.valueOf(tableModel.getValueAt(row, 0)));
        try {
            controller.updateItemStatus(itemId, status, currentUser.getUsername());
            loadItems();
        } catch (CampusException ex) {
            showError(ex.getMessage());
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showError("Select an item to delete.");
            return;
        }
        int itemId = Integer.parseInt(String.valueOf(tableModel.getValueAt(row, 0)));
        try {
            controller.deleteItem(itemId, currentUser.getUsername());
            loadItems();
        } catch (CampusException ex) {
            showError(ex.getMessage());
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Lost & Found Error", JOptionPane.ERROR_MESSAGE);
    }
}

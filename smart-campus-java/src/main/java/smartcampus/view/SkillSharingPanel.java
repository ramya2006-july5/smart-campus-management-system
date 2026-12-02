package smartcampus.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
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
import smartcampus.controller.SkillController;
import smartcampus.model.Skill;
import smartcampus.model.User;
import smartcampus.util.CampusException;
import smartcampus.util.UITheme;

/**
 * Skill Sharing Swing Panel.
 * Students post technical or non-technical skills and search peer offerings.
 */
public class SkillSharingPanel extends JPanel {
    private final User currentUser;
    private final SkillController controller = new SkillController();

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField searchField = UITheme.styledField(22);

    private final JTextField skillNameField = UITheme.styledField(16);
    private final JComboBox<Skill.Category> categoryCombo = new JComboBox<>(Skill.Category.values());
    private final JTextArea descArea = new JTextArea(3, 16);
    private final JTextField studentNameField = UITheme.styledField(16);
    private final JTextField contactField = UITheme.styledField(16);

    public SkillSharingPanel(User user) {
        this.currentUser = user;
        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        String[] cols = {"ID", "Skill Name", "Category", "Description", "Student Mentor", "Contact Details"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UITheme.styleTable(table);

        studentNameField.setText(user.getFullName());

        add(buildToolbar(), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
        loadSkills();
    }

    private JPanel buildToolbar() {
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(UITheme.cardBorder());

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        JButton searchBtn = UITheme.primaryButton("Search");
        JButton resetBtn = UITheme.secondaryButton("Show All");
        searchBtn.addActionListener(e -> searchSkills());
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            loadSkills();
        });
        left.add(new JLabel("Search Skill or Mentor:"));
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
        content.add(buildPostForm(), BorderLayout.EAST);
        return content;
    }

    private JPanel buildPostForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(UITheme.cardBorder());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.weightx = 1.0;

        JLabel title = new JLabel("Share a Skill You Can Teach");
        title.setFont(UITheme.FONT_HEADING);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 12, 0);
        form.add(title, gbc);

        int r = 1;
        r = addRow(form, gbc, r, "Skill Name", skillNameField);
        r = addRow(form, gbc, r, "Category", categoryCombo);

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

        r = addRow(form, gbc, r, "Student Name", studentNameField);
        r = addRow(form, gbc, r, "Contact Details", contactField);

        JButton postBtn = UITheme.primaryButton("Post Skill");
        postBtn.addActionListener(e -> postSkill());
        gbc.gridy = r;
        gbc.insets = new Insets(10, 0, 0, 0);
        form.add(postBtn, gbc);

        return form;
    }

    private int addRow(JPanel panel, GridBagConstraints gbc, int row, String label, java.awt.Component comp) {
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

    public final void loadSkills() {
        try {
            renderSkills(controller.getAllSkills());
        } catch (CampusException ex) {
            showError(ex.getMessage());
        }
    }

    private void searchSkills() {
        try {
            renderSkills(controller.searchSkills(searchField.getText()));
        } catch (CampusException ex) {
            showError(ex.getMessage());
        }
    }

    private void renderSkills(List<Skill> skills) {
        tableModel.setRowCount(0);
        for (Skill s : skills) {
            tableModel.addRow(new Object[]{
                    s.getSkillId(),
                    s.getSkillName(),
                    s.getCategory().name(),
                    s.getDescription(),
                    s.getStudentName(),
                    s.getContactDetails()
            });
        }
    }

    private void postSkill() {
        try {
            Skill skill = new Skill(
                    0,
                    skillNameField.getText().trim(),
                    (Skill.Category) categoryCombo.getSelectedItem(),
                    descArea.getText().trim(),
                    studentNameField.getText().trim(),
                    contactField.getText().trim(),
                    currentUser.getUserId()
            );
            controller.postSkill(skill, currentUser.getUsername());
            loadSkills();
            skillNameField.setText("");
            descArea.setText("");
            contactField.setText("");
            JOptionPane.showMessageDialog(this, "Skill posted to campus board.");
        } catch (CampusException ex) {
            showError(ex.getMessage());
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showError("Select a skill entry to remove.");
            return;
        }
        int id = Integer.parseInt(String.valueOf(tableModel.getValueAt(row, 0)));
        try {
            controller.deleteSkill(id, currentUser.getUsername());
            loadSkills();
        } catch (CampusException ex) {
            showError(ex.getMessage());
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Skill Sharing Error", JOptionPane.ERROR_MESSAGE);
    }
}

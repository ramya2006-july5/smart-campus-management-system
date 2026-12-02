package smartcampus.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import smartcampus.controller.StudentController;
import smartcampus.model.Student;
import smartcampus.model.User;
import smartcampus.util.CampusException;
import smartcampus.util.UITheme;

/**
 * Student Management GUI Panel.
 * Admins can Add, Update, Delete, Search, and Export CSV.
 * Students can search and view the campus directory.
 */
public class StudentPanel extends JPanel {
    private final User currentUser;
    private final StudentController controller = new StudentController();

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField searchField = UITheme.styledField(22);

    private final JTextField idField = UITheme.styledField(14);
    private final JTextField nameField = UITheme.styledField(16);
    private final JTextField deptField = UITheme.styledField(16);
    private final JComboBox<Integer> yearCombo = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5, 6});
    private final JTextField emailField = UITheme.styledField(18);
    private final JTextField phoneField = UITheme.styledField(14);

    public StudentPanel(User user) {
        this.currentUser = user;
        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        String[] columns = {"Student ID", "Name", "Department", "Year", "Email", "Phone Number"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UITheme.styleTable(table);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                populateFormFromSelectedRow();
            }
        });

        add(buildToolbar(), BorderLayout.NORTH);
        add(buildCenterContent(), BorderLayout.CENTER);
        loadStudents();
    }

    private JPanel buildToolbar() {
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(UITheme.cardBorder());

        JPanel searchGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchGroup.setOpaque(false);
        JButton searchBtn = UITheme.primaryButton("Search");
        JButton resetBtn = UITheme.secondaryButton("Show All");
        searchBtn.addActionListener(e -> performSearch());
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            loadStudents();
        });
        searchGroup.add(new JLabel("Search ID or Name:"));
        searchGroup.add(searchField);
        searchGroup.add(searchBtn);
        searchGroup.add(resetBtn);

        JPanel actionGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionGroup.setOpaque(false);
        JButton exportBtn = UITheme.secondaryButton("Export CSV");
        exportBtn.addActionListener(e -> exportCsv());
        actionGroup.add(exportBtn);

        toolbar.add(searchGroup, BorderLayout.WEST);
        toolbar.add(actionGroup, BorderLayout.EAST);
        return toolbar;
    }

    private JPanel buildCenterContent() {
        JPanel center = new JPanel(new BorderLayout(16, 0));
        center.setOpaque(false);

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_SUBTLE));
        tableScroll.getViewport().setBackground(Color.WHITE);
        center.add(tableScroll, BorderLayout.CENTER);

        if (currentUser.isAdmin()) {
            center.add(buildAdminFormPanel(), BorderLayout.EAST);
        }
        return center;
    }

    private JPanel buildAdminFormPanel() {
        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(Color.WHITE);
        formCard.setBorder(UITheme.cardBorder());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 0, 4, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.weightx = 1.0;

        JLabel title = new JLabel("Student Record Form");
        title.setFont(UITheme.FONT_HEADING);
        title.setForeground(UITheme.TEXT_PRIMARY);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 12, 0);
        formCard.add(title, gbc);

        int row = 1;
        row = addFieldRow(formCard, gbc, row, "Student ID", idField);
        row = addFieldRow(formCard, gbc, row, "Full Name", nameField);
        row = addFieldRow(formCard, gbc, row, "Department", deptField);

        JLabel yearLbl = new JLabel("Academic Year");
        yearLbl.setFont(UITheme.FONT_SMALL);
        gbc.gridy = row++;
        gbc.insets = new Insets(4, 0, 2, 0);
        formCard.add(yearLbl, gbc);

        yearCombo.setFont(UITheme.FONT_BODY);
        yearCombo.setBackground(Color.WHITE);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 8, 0);
        formCard.add(yearCombo, gbc);

        row = addFieldRow(formCard, gbc, row, "Email", emailField);
        row = addFieldRow(formCard, gbc, row, "Phone Number", phoneField);

        JPanel btnGrid = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        btnGrid.setOpaque(false);

        JButton addBtn = UITheme.primaryButton("Add");
        JButton updateBtn = UITheme.secondaryButton("Update");
        JButton deleteBtn = UITheme.dangerButton("Delete");
        JButton clearBtn = UITheme.secondaryButton("Clear");

        addBtn.addActionListener(e -> addStudent());
        updateBtn.addActionListener(e -> updateStudent());
        deleteBtn.addActionListener(e -> deleteStudent());
        clearBtn.addActionListener(e -> clearForm());

        btnGrid.add(addBtn);
        btnGrid.add(updateBtn);
        btnGrid.add(deleteBtn);
        btnGrid.add(clearBtn);

        gbc.gridy = row;
        gbc.insets = new Insets(10, 0, 0, 0);
        formCard.add(btnGrid, gbc);

        return formCard;
    }

    private int addFieldRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JTextField field) {
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(UITheme.FONT_SMALL);
        lbl.setForeground(UITheme.TEXT_SECONDARY);
        gbc.gridy = row++;
        gbc.insets = new Insets(4, 0, 2, 0);
        panel.add(lbl, gbc);

        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 8, 0);
        panel.add(field, gbc);
        return row;
    }

    public final void loadStudents() {
        try {
            renderTable(controller.getAllStudents());
        } catch (CampusException ex) {
            showError(ex.getMessage());
        }
    }

    private void performSearch() {
        try {
            renderTable(controller.searchStudents(searchField.getText()));
        } catch (CampusException ex) {
            showError(ex.getMessage());
        }
    }

    private void renderTable(List<Student> students) {
        tableModel.setRowCount(0);
        for (Student s : students) {
            tableModel.addRow(new Object[]{
                    s.getStudentId(),
                    s.getName(),
                    s.getDepartment(),
                    s.getYear(),
                    s.getEmail(),
                    s.getPhoneNumber()
            });
        }
    }

    private void populateFormFromSelectedRow() {
        int r = table.getSelectedRow();
        if (r < 0) return;
        idField.setText(String.valueOf(tableModel.getValueAt(r, 0)));
        nameField.setText(String.valueOf(tableModel.getValueAt(r, 1)));
        deptField.setText(String.valueOf(tableModel.getValueAt(r, 2)));
        yearCombo.setSelectedItem(Integer.parseInt(String.valueOf(tableModel.getValueAt(r, 3))));
        emailField.setText(String.valueOf(tableModel.getValueAt(r, 4)));
        phoneField.setText(String.valueOf(tableModel.getValueAt(r, 5)));
    }

    private Student readForm() {
        Integer year = (Integer) yearCombo.getSelectedItem();
        return new Student(
                idField.getText().trim(),
                nameField.getText().trim(),
                deptField.getText().trim(),
                year != null ? year : 1,
                emailField.getText().trim(),
                phoneField.getText().trim()
        );
    }

    private void addStudent() {
        try {
            controller.addStudent(readForm(), currentUser.getUsername());
            loadStudents();
            clearForm();
            JOptionPane.showMessageDialog(this, "Student registered successfully.");
        } catch (CampusException ex) {
            showError(ex.getMessage());
        }
    }

    private void updateStudent() {
        try {
            controller.updateStudent(readForm(), currentUser.getUsername());
            loadStudents();
            JOptionPane.showMessageDialog(this, "Student record updated.");
        } catch (CampusException ex) {
            showError(ex.getMessage());
        }
    }

    private void deleteStudent() {
        String studentId = idField.getText().trim();
        if (studentId.isEmpty()) {
            showError("Select a student record to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete student " + studentId + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                controller.deleteStudent(studentId, currentUser.getUsername());
                loadStudents();
                clearForm();
            } catch (CampusException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void exportCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("students_export.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                controller.exportCsv(chooser.getSelectedFile(), currentUser.getUsername());
                JOptionPane.showMessageDialog(this, "Exported CSV to " + chooser.getSelectedFile().getAbsolutePath());
            } catch (CampusException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        deptField.setText("");
        yearCombo.setSelectedIndex(0);
        emailField.setText("");
        phoneField.setText("");
        table.clearSelection();
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Student Management Error", JOptionPane.ERROR_MESSAGE);
    }
}


package vn.seminar.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;

public class TaskManagementApp extends JFrame {

    // ================= COLORS =================

    private static final Color NAVY = new Color(27, 39, 64);
    private static final Color NAVY_LIGHT = new Color(43, 58, 88);
    private static final Color BACKGROUND = new Color(245, 247, 251);
    private static final Color WHITE = Color.WHITE;
    private static final Color BLUE = new Color(63, 105, 210);
    private static final Color TEXT = new Color(43, 53, 70);
    private static final Color MUTED = new Color(125, 137, 155);
    private static final Color BORDER = new Color(228, 233, 241);

    // ================= COMPONENTS =================

    private JTable taskTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;

    private JTextField txtSearch;

    private JLabel lblTotal;
    private JLabel lblTodo;
    private JLabel lblProgress;
    private JLabel lblCompleted;
    private JLabel lblPageTitle;

    private JButton btnAdd;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnClear;

    private JButton menuDashboard;
    private JButton menuAll;
    private JButton menuProgress;
    private JButton menuCompleted;

    private int nextId = 1;
    private int activeMenu = 0;

    // ================= CONSTRUCTOR =================

    public TaskManagementApp() {

        configureLookAndFeel();

        setTitle("TaskFlow | Task Management");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 680));
        setSize(1180, 760);
        setLocationRelativeTo(null);
        setName("taskManagementFrame");

        initComponents();
        loadSampleData();
        updateStatistics();
        updateMenuStyles();
    }

    private void configureLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info
                    : UIManager.getInstalledLookAndFeels()) {

                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            // Use the default Look and Feel.
        }
    }

    // ================= INITIALIZE =================

    private void initComponents() {

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BACKGROUND);

        root.add(createSidebar(), BorderLayout.WEST);
        root.add(createMainContent(), BorderLayout.CENTER);

        setContentPane(root);
    }

    // ================= SIDEBAR =================

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel();

        sidebar.setName("sidebar");
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBackground(NAVY);
        sidebar.setLayout(
                new BoxLayout(sidebar, BoxLayout.Y_AXIS)
        );
        sidebar.setBorder(
                new EmptyBorder(28, 18, 20, 18)
        );

        JLabel logo = new JLabel("TASKFLOW");
        logo.setName("appLogo");
        logo.setFont(new Font("SansSerif", Font.BOLD, 23));
        logo.setForeground(WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("WORKSPACE");
        subtitle.setFont(new Font("SansSerif", Font.BOLD, 10));
        subtitle.setForeground(new Color(165, 179, 203));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(subtitle);
        sidebar.add(Box.createVerticalStrut(42));

        JLabel menuLabel = new JLabel("MENU");
        menuLabel.setFont(new Font("SansSerif", Font.BOLD, 10));
        menuLabel.setForeground(new Color(150, 165, 190));
        menuLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(menuLabel);
        sidebar.add(Box.createVerticalStrut(12));

        menuDashboard = createMenuButton("Dashboard", 0);
        menuAll = createMenuButton("All Tasks", 1);
        menuProgress = createMenuButton("In Progress", 2);
        menuCompleted = createMenuButton("Completed", 3);

        sidebar.add(menuDashboard);
        sidebar.add(Box.createVerticalStrut(8));

        sidebar.add(menuAll);
        sidebar.add(Box.createVerticalStrut(8));

        sidebar.add(menuProgress);
        sidebar.add(Box.createVerticalStrut(8));

        sidebar.add(menuCompleted);

        sidebar.add(Box.createVerticalGlue());

        // Workspace profile

        JPanel profile = new JPanel(new BorderLayout(10, 0));
        profile.setName("workspaceProfile");
        profile.setOpaque(false);
        profile.setBorder(
                new EmptyBorder(14, 3, 4, 3)
        );

        JLabel avatar = new JLabel("DC", SwingConstants.CENTER);
        avatar.setOpaque(true);
        avatar.setBackground(new Color(83, 111, 174));
        avatar.setForeground(WHITE);
        avatar.setFont(new Font("SansSerif", Font.BOLD, 13));
        avatar.setPreferredSize(new Dimension(40, 40));

        JPanel profileText = new JPanel();
        profileText.setOpaque(false);
        profileText.setLayout(
                new BoxLayout(profileText, BoxLayout.Y_AXIS)
        );

        JLabel name = new JLabel("My Workspace");
        name.setForeground(WHITE);
        name.setFont(new Font("SansSerif", Font.BOLD, 12));

        JLabel role = new JLabel("Personal account");
        role.setForeground(new Color(170, 183, 204));
        role.setFont(new Font("SansSerif", Font.PLAIN, 10));

        profileText.add(name);
        profileText.add(Box.createVerticalStrut(4));
        profileText.add(role);

        profile.add(avatar, BorderLayout.WEST);
        profile.add(profileText, BorderLayout.CENTER);

        JPanel separator = new JPanel();
        separator.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 1)
        );
        separator.setPreferredSize(new Dimension(190, 1));
        separator.setBackground(new Color(66, 80, 106));
        separator.setOpaque(true);

        sidebar.add(separator);
        sidebar.add(profile);

        return sidebar;
    }

    private JButton createMenuButton(
            String text, final int menuId) {

        JButton button = new JButton(text);

        button.setName("menu" + menuId);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("SansSerif", Font.PLAIN, 13));
        button.setForeground(new Color(220, 228, 241));
        button.setBackground(NAVY);

        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);

        button.setBorder(
                new EmptyBorder(13, 15, 13, 12)
        );

        button.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 46)
        );
        button.setPreferredSize(
                new Dimension(195, 46)
        );

        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        button.addActionListener((ActionEvent e) -> {

            activeMenu = menuId;

            updateMenuStyles();
            applyMenuFilter(menuId);
            updatePageTitle(menuId);
        });

        return button;
    }

    private void updateMenuStyles() {

        JButton[] menus = {
            menuDashboard,
            menuAll,
            menuProgress,
            menuCompleted
        };

        for (int i = 0; i < menus.length; i++) {

            if (menus[i] != null) {

                menus[i].setBackground(
                        i == activeMenu ? NAVY_LIGHT : NAVY
                );

                menus[i].setForeground(WHITE);
            }
        }
    }

    // ================= MAIN CONTENT =================

    private JPanel createMainContent() {

        JPanel content = new JPanel(
                new BorderLayout(0, 22)
        );

        content.setName("mainContent");
        content.setBackground(BACKGROUND);
        content.setBorder(
                new EmptyBorder(28, 30, 28, 30)
        );

        content.add(
                createHeader(),
                BorderLayout.NORTH
        );

        JPanel center = new JPanel(
                new BorderLayout(0, 20)
        );

        center.setOpaque(false);

        center.add(
                createStatistics(),
                BorderLayout.NORTH
        );

        center.add(
                createTaskSection(),
                BorderLayout.CENTER
        );

        content.add(center, BorderLayout.CENTER);

        return content;
    }

    // ================= HEADER =================

    private JPanel createHeader() {

        JPanel header = new JPanel(
                new BorderLayout()
        );

        header.setOpaque(false);
        header.setBorder(
                new EmptyBorder(0, 0, 2, 0)
        );

        JPanel titles = new JPanel();

        titles.setOpaque(false);
        titles.setLayout(
                new BoxLayout(titles, BoxLayout.Y_AXIS)
        );

        lblPageTitle = new JLabel("Dashboard");
        lblPageTitle.setName("lblPageTitle");
        lblPageTitle.setFont(
                new Font("SansSerif", Font.BOLD, 28)
        );
        lblPageTitle.setForeground(TEXT);

        JLabel description = new JLabel(
                "Organize your work, follow progress and stay productive."
        );

        description.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );
        description.setForeground(MUTED);

        titles.add(lblPageTitle);
        titles.add(Box.createVerticalStrut(7));
        titles.add(description);

        btnAdd = new JButton("+  Add New Task");
        btnAdd.setName("btnAdd");

        stylePrimaryButton(btnAdd);

        btnAdd.addActionListener(
                e -> openTaskDialog(false, -1)
        );

        header.add(titles, BorderLayout.WEST);
        header.add(btnAdd, BorderLayout.EAST);

        return header;
    }

    // ================= STATISTICS =================

    private JPanel createStatistics() {

        JPanel panel = new JPanel(
                new GridLayout(1, 4, 15, 0)
        );

        panel.setOpaque(false);

        panel.add(createStatCard(
                "TOTAL TASKS", "0",
                new Color(75, 115, 220), "lblTotal"
        ));

        panel.add(createStatCard(
                "TO DO", "0",
                new Color(218, 151, 55), "lblTodo"
        ));

        panel.add(createStatCard(
                "IN PROGRESS", "0",
                new Color(52, 151, 143), "lblProgress"
        ));

        panel.add(createStatCard(
                "COMPLETED", "0",
                new Color(65, 155, 99), "lblCompleted"
        ));

        return panel;
    }

    private JPanel createStatCard(
            String title,
            String value,
            Color accent,
            String componentName) {

        JPanel card = new JPanel(
                new BorderLayout(0, 12)
        );

        card.setBackground(WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDER, 1, true),
                        new EmptyBorder(17, 18, 17, 18)
                )
        );

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
                new Font("SansSerif", Font.BOLD, 10)
        );
        titleLabel.setForeground(MUTED);

        JLabel valueLabel = new JLabel(value);

        valueLabel.setName(componentName);
        valueLabel.setFont(
                new Font("SansSerif", Font.BOLD, 29)
        );
        valueLabel.setForeground(accent);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        if ("lblTotal".equals(componentName)) {
            lblTotal = valueLabel;
        }

        if ("lblTodo".equals(componentName)) {
            lblTodo = valueLabel;
        }

        if ("lblProgress".equals(componentName)) {
            lblProgress = valueLabel;
        }

        if ("lblCompleted".equals(componentName)) {
            lblCompleted = valueLabel;
        }

        return card;
    }

    // ================= TASK SECTION =================

    private JPanel createTaskSection() {

        JPanel section = new JPanel(
                new BorderLayout(0, 15)
        );

        section.setName("taskSection");
        section.setBackground(WHITE);

        section.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDER, 1, true),
                        new EmptyBorder(19, 20, 17, 20)
                )
        );

        // Section heading and search

        JPanel top = new JPanel(
                new BorderLayout()
        );

        top.setOpaque(false);

        JLabel sectionTitle = new JLabel("Task Overview");

        sectionTitle.setFont(
                new Font("SansSerif", Font.BOLD, 17)
        );

        sectionTitle.setForeground(TEXT);

        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 0)
        );

        searchPanel.setOpaque(false);

        txtSearch = new JTextField(18);
        txtSearch.setName("txtSearch");
        txtSearch.setPreferredSize(
                new Dimension(205, 36)
        );

        txtSearch.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );

        txtSearch.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDER, 1, true),
                        new EmptyBorder(5, 9, 5, 9)
                )
        );

        JButton searchButton = new JButton("Search");
        searchButton.setName("btnSearch");

        styleSecondaryButton(searchButton);

        searchButton.addActionListener(
                e -> searchTask()
        );

        txtSearch.addActionListener(
                e -> searchTask()
        );

        searchPanel.add(txtSearch);
        searchPanel.add(searchButton);

        top.add(sectionTitle, BorderLayout.WEST);
        top.add(searchPanel, BorderLayout.EAST);

        // Table model

        tableModel = new DefaultTableModel(
                new Object[]{
                    "ID",
                    "TASK NAME",
                    "PRIORITY",
                    "STATUS"
                },
                0
        ) {
            @Override
            public boolean isCellEditable(
                    int row, int column) {
                return false;
            }
        };

        taskTable = new JTable(tableModel);

        taskTable.setName("taskTable");
        taskTable.setRowHeight(44);
        taskTable.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );

        taskTable.setForeground(TEXT);
        taskTable.setBackground(WHITE);

        taskTable.setSelectionBackground(
                new Color(230, 238, 253)
        );

        taskTable.setSelectionForeground(TEXT);
        taskTable.setShowVerticalLines(false);

        taskTable.setGridColor(
                new Color(239, 242, 247)
        );

        taskTable.setIntercellSpacing(
                new Dimension(0, 1)
        );

        taskTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        taskTable.setFillsViewportHeight(true);

        // Table header

        JTableHeader tableHeader =
                taskTable.getTableHeader();

        tableHeader.setPreferredSize(
                new Dimension(0, 40)
        );

        tableHeader.setBackground(
                new Color(247, 249, 252)
        );

        tableHeader.setForeground(MUTED);

        tableHeader.setFont(
                new Font("SansSerif", Font.BOLD, 10)
        );

        tableHeader.setReorderingAllowed(false);

        tableHeader.setBorder(
                BorderFactory.createMatteBorder(
                        0, 0, 1, 0, BORDER
                )
        );

        // Column widths

        taskTable.getColumnModel()
                .getColumn(0).setPreferredWidth(55);

        taskTable.getColumnModel()
                .getColumn(1).setPreferredWidth(330);

        taskTable.getColumnModel()
                .getColumn(2).setPreferredWidth(125);

        taskTable.getColumnModel()
                .getColumn(3).setPreferredWidth(145);

        // Search sorter

        sorter = new TableRowSorter<DefaultTableModel>(
                tableModel
        );

        taskTable.setRowSorter(sorter);

        // Custom renderers

        taskTable.getColumnModel()
                .getColumn(2)
                .setCellRenderer(
                        new BadgeRenderer(true)
                );

        taskTable.getColumnModel()
                .getColumn(3)
                .setCellRenderer(
                        new BadgeRenderer(false)
                );

        taskTable.getSelectionModel()
                .addListSelectionListener(e -> {

                    if (!e.getValueIsAdjusting()) {
                        updateSelectedTaskButtons();
                    }
                });

        JScrollPane scroll = new JScrollPane(taskTable);

        scroll.setName("taskTableScroll");
        scroll.setBorder(
                BorderFactory.createEmptyBorder()
        );

        scroll.getViewport().setBackground(WHITE);

        // Action buttons

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 0)
        );

        actions.setOpaque(false);

        btnUpdate = new JButton("Edit");
        btnUpdate.setName("btnUpdate");

        styleSecondaryButton(btnUpdate);

        btnUpdate.addActionListener(
                e -> editSelectedTask()
        );

        btnDelete = new JButton("Delete");
        btnDelete.setName("btnDelete");

        styleDangerButton(btnDelete);

        btnDelete.addActionListener(
                e -> deleteSelectedTask()
        );

        btnClear = new JButton("Clear Selection");
        btnClear.setName("btnClear");

        styleSecondaryButton(btnClear);

        btnClear.addActionListener(e -> {

            taskTable.clearSelection();
            updateSelectedTaskButtons();
        });

        actions.add(btnUpdate);
        actions.add(btnDelete);
        actions.add(btnClear);

        section.add(top, BorderLayout.NORTH);
        section.add(scroll, BorderLayout.CENTER);
        section.add(actions, BorderLayout.SOUTH);

        updateSelectedTaskButtons();

        return section;
    }

    // ================= ADD / EDIT DIALOG =================

    private void openTaskDialog(
            boolean editing,
            int modelRow) {

        final JDialog dialog = new JDialog(
                this,
                editing ? "Edit Task" : "Create New Task",
                true
        );

        dialog.setName("taskDialog");
        dialog.setDefaultCloseOperation(
                JDialog.DISPOSE_ON_CLOSE
        );

        dialog.setResizable(false);

        JPanel form = new JPanel(
                new GridLayout(0, 1, 6, 6)
        );

        form.setBorder(
                new EmptyBorder(18, 20, 12, 20)
        );

        form.setBackground(WHITE);

        JLabel nameLabel = new JLabel("Task name");

        JTextField nameField = new JTextField(24);
        nameField.setName("dialogTaskName");

        nameField.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );

        JLabel priorityLabel = new JLabel("Priority");

        JComboBox<String> priorityBox =
                new JComboBox<>(
                        new String[]{
                            "Low", "Medium", "High"
                        }
                );

        priorityBox.setName("dialogPriority");

        JLabel statusLabel = new JLabel("Status");

        JComboBox<String> statusBox =
                new JComboBox<>(
                        new String[]{
                            "To Do",
                            "In Progress",
                            "Completed"
                        }
                );

        statusBox.setName("dialogStatus");

        nameLabel.setForeground(TEXT);
        priorityLabel.setForeground(TEXT);
        statusLabel.setForeground(TEXT);

        // Load selected task when editing

        if (editing && modelRow >= 0) {

            nameField.setText(
                    tableModel.getValueAt(
                            modelRow, 1
                    ).toString()
            );

            priorityBox.setSelectedItem(
                    tableModel.getValueAt(
                            modelRow, 2
                    )
            );

            statusBox.setSelectedItem(
                    tableModel.getValueAt(
                            modelRow, 3
                    )
            );
        }

        form.add(nameLabel);
        form.add(nameField);

        form.add(priorityLabel);
        form.add(priorityBox);

        form.add(statusLabel);
        form.add(statusBox);

        // Dialog buttons

        JButton saveButton = new JButton(
                editing ? "Save Changes" : "Create Task"
        );

        saveButton.setName("btnDialogSave");

        stylePrimaryButton(saveButton);

        JButton cancelButton = new JButton("Cancel");
        cancelButton.setName("btnDialogCancel");

        styleSecondaryButton(cancelButton);

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 12)
        );

        buttons.setBackground(WHITE);

        buttons.setBorder(
                new EmptyBorder(0, 10, 10, 15)
        );

        buttons.add(cancelButton);
        buttons.add(saveButton);

        JPanel content = new JPanel(
                new BorderLayout()
        );

        content.setBackground(WHITE);
        content.add(form, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);

        // Save action

        saveButton.addActionListener(e -> {

            String taskName = nameField.getText().trim();

            if (taskName.isEmpty()) {

                JOptionPane.showMessageDialog(
                        dialog,
                        "Task name cannot be empty.",
                        "Validation",
                        JOptionPane.WARNING_MESSAGE
                );

                nameField.requestFocusInWindow();
                return;
            }

            if (editing) {

                tableModel.setValueAt(
                        taskName, modelRow, 1
                );

                tableModel.setValueAt(
                        priorityBox.getSelectedItem(),
                        modelRow, 2
                );

                tableModel.setValueAt(
                        statusBox.getSelectedItem(),
                        modelRow, 3
                );

            } else {

                tableModel.addRow(
                        new Object[]{
                            nextId++,
                            taskName,
                            priorityBox.getSelectedItem(),
                            statusBox.getSelectedItem()
                        }
                );
            }

            updateStatistics();

            taskTable.clearSelection();

            updateSelectedTaskButtons();

            dialog.dispose();
        });

        cancelButton.addActionListener(
                e -> dialog.dispose()
        );

        dialog.setContentPane(content);

        dialog.pack();

        dialog.setMinimumSize(
                new Dimension(390, 340)
        );

        dialog.setLocationRelativeTo(this);

        dialog.getRootPane().setDefaultButton(
                saveButton
        );

        dialog.setVisible(true);
    }

    // ================= EDIT TASK =================

    private void editSelectedTask() {

        int viewRow = taskTable.getSelectedRow();

        if (viewRow < 0) {

            showInfo("Please select a task to edit.");
            return;
        }

        int modelRow =
                taskTable.convertRowIndexToModel(viewRow);

        openTaskDialog(true, modelRow);
    }

    // ================= DELETE TASK =================

    private void deleteSelectedTask() {

        int viewRow = taskTable.getSelectedRow();

        if (viewRow < 0) {

            showInfo("Please select a task to delete.");
            return;
        }

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this task?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (answer == JOptionPane.YES_OPTION) {

            int modelRow =
                    taskTable.convertRowIndexToModel(viewRow);

            tableModel.removeRow(modelRow);

            updateStatistics();

            taskTable.clearSelection();

            updateSelectedTaskButtons();
        }
    }

    // ================= SEARCH =================

    private void searchTask() {

        String keyword = txtSearch.getText().trim();

        if (keyword.isEmpty()) {

            sorter.setRowFilter(null);

        } else {

            sorter.setRowFilter(
                    RowFilter.regexFilter(
                            "(?i)" + Pattern.quote(keyword),
                            1
                    )
            );
        }
    }

    // ================= MENU FILTER =================

    private void applyMenuFilter(int menuId) {

        switch (menuId) {

            case 1:

                sorter.setRowFilter(null);
                break;

            case 2:

                sorter.setRowFilter(
                        RowFilter.regexFilter(
                                "^In Progress$", 3
                        )
                );

                break;

            case 3:

                sorter.setRowFilter(
                        RowFilter.regexFilter(
                                "^Completed$", 3
                        )
                );

                break;

            default:

                sorter.setRowFilter(null);
                break;
        }
    }

    private void updatePageTitle(int menuId) {

        if (lblPageTitle == null) {
            return;
        }

        switch (menuId) {

            case 1:
                lblPageTitle.setText("All Tasks");
                break;

            case 2:
                lblPageTitle.setText("In Progress");
                break;

            case 3:
                lblPageTitle.setText("Completed");
                break;

            default:
                lblPageTitle.setText("Dashboard");
                break;
        }
    }

    // ================= STATISTICS =================

    private void updateStatistics() {

        int total = tableModel.getRowCount();

        int todo = 0;
        int progress = 0;
        int completed = 0;

        for (int i = 0; i < total; i++) {

            String status =
                    tableModel.getValueAt(i, 3).toString();

            if ("To Do".equals(status)) {
                todo++;
            }

            if ("In Progress".equals(status)) {
                progress++;
            }

            if ("Completed".equals(status)) {
                completed++;
            }
        }

        lblTotal.setText(String.valueOf(total));
        lblTodo.setText(String.valueOf(todo));
        lblProgress.setText(String.valueOf(progress));
        lblCompleted.setText(String.valueOf(completed));
    }

    private void updateSelectedTaskButtons() {

        boolean selected =
                taskTable != null
                && taskTable.getSelectedRow() >= 0;

        if (btnUpdate != null) {
            btnUpdate.setEnabled(selected);
        }

        if (btnDelete != null) {
            btnDelete.setEnabled(selected);
        }
    }

    private void showInfo(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "TaskFlow",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ================= SAMPLE DATA =================

    private void loadSampleData() {

        addSample(
                "Complete Java assignment",
                "High",
                "In Progress"
        );

        addSample(
                "Prepare seminar presentation",
                "High",
                "To Do"
        );

        addSample(
                "Review testing concepts",
                "Medium",
                "In Progress"
        );

        addSample(
                "Read English vocabulary",
                "Low",
                "Completed"
        );

        addSample(
                "Update project documentation",
                "Medium",
                "To Do"
        );

        addSample(
                "Practice automation testing",
                "High",
                "Completed"
        );
    }

    private void addSample(
            String name,
            String priority,
            String status) {

        tableModel.addRow(
                new Object[]{
                    nextId++,
                    name,
                    priority,
                    status
                }
        );
    }

    // ================= BUTTON STYLES =================

    private void stylePrimaryButton(JButton button) {

        button.setBackground(BLUE);
        button.setForeground(WHITE);

        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);

        button.setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        button.setBorder(
                new EmptyBorder(11, 18, 11, 18)
        );

        button.setFocusPainted(false);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        button.setMargin(
                new Insets(0, 0, 0, 0)
        );
    }

    private void styleSecondaryButton(JButton button) {

        button.setBackground(WHITE);
        button.setForeground(TEXT);

        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);

        button.setFont(
                new Font("SansSerif", Font.PLAIN, 11)
        );

        button.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDER, 1, true),
                        new EmptyBorder(8, 13, 8, 13)
                )
        );

        button.setFocusPainted(false);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );
    }

    private void styleDangerButton(JButton button) {

        button.setBackground(
                new Color(255, 244, 244)
        );

        button.setForeground(
                new Color(184, 67, 67)
        );

        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);

        button.setFont(
                new Font("SansSerif", Font.PLAIN, 11)
        );

        button.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(
                                new Color(244, 216, 216),
                                1,
                                true
                        ),
                        new EmptyBorder(8, 13, 8, 13)
                )
        );

        button.setFocusPainted(false);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );
    }

    // ================= TABLE BADGES =================

    private class BadgeRenderer
            extends DefaultTableCellRenderer {

        private final boolean priorityColumn;

        BadgeRenderer(boolean priorityColumn) {

            this.priorityColumn = priorityColumn;

            setHorizontalAlignment(
                    SwingConstants.CENTER
            );

            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean selected,
                boolean focus,
                int row,
                int column) {

            super.getTableCellRendererComponent(
                    table,
                    value,
                    selected,
                    focus,
                    row,
                    column
            );

            String text = String.valueOf(value);

            setText(text);

            setFont(
                    new Font("SansSerif", Font.BOLD, 11)
            );

            Color foreground = TEXT;

            if (priorityColumn) {

                if ("High".equals(text)) {

                    foreground =
                            new Color(190, 70, 70);

                } else if ("Medium".equals(text)) {

                    foreground =
                            new Color(175, 125, 40);

                } else {

                    foreground =
                            new Color(65, 115, 180);
                }

            } else {

                if ("Completed".equals(text)) {

                    foreground =
                            new Color(55, 140, 85);

                } else if ("In Progress".equals(text)) {

                    foreground =
                            new Color(55, 120, 175);

                } else {

                    foreground =
                            new Color(175, 125, 45);
                }
            }

            if (selected) {

                setBackground(
                        table.getSelectionBackground()
                );

                setForeground(
                        table.getSelectionForeground()
                );

            } else {

                setBackground(WHITE);
                setForeground(foreground);
            }

            return this;
        }
    }

    // ================= MAIN =================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            new TaskManagementApp().setVisible(true);

        });
    }
}

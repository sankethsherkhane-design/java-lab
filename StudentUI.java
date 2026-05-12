import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class StudentUI extends JFrame {
    private StudentManager manager;
    private JPanel sidebar;
    private JPanel contentPanel;
    private CardLayout cardLayout;
    
    // Components for Add/Update Form
    private JTextField idField, nameField, mathField, scienceField, englishField;
    private JButton saveBtn;
    private boolean isUpdateMode = false;

    // Components for View Records
    private JTable recordTable;
    private DefaultTableModel recordModel;
    private JTextField recordSearchField;

    // Components for Rank List
    private JTable rankTable;
    private DefaultTableModel rankModel;

    // Colors
    private final Color DARK_BG = new Color(33, 37, 41);
    private final Color SIDEBAR_BG = new Color(52, 58, 64);
    private final Color ACCENT_BLUE = new Color(13, 110, 253);
    private final Color TEXT_WHITE = Color.WHITE;
    private final Color HOVER_COLOR = new Color(73, 80, 87);

    public StudentUI() {
        manager = new StudentManager();
        setTitle("Student Report Card System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // Sidebar
        sidebar = new JPanel();
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(200, getHeight()));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        
        JLabel logoLabel = new JLabel("STUDENT MS");
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logoLabel.setForeground(TEXT_WHITE);
        logoLabel.setBorder(BorderFactory.createEmptyBorder(30, 20, 30, 20));
        sidebar.add(logoLabel);

        addSidebarButton("Dashboard", "DASHBOARD");
        addSidebarButton("Add Student", "FORM");
        addSidebarButton("View Records", "TABLE");
        addSidebarButton("Rank List", "RANK");

        add(sidebar, BorderLayout.WEST);

        // Content Panel
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(DARK_BG);

        contentPanel.add(createDashboardPanel(), "DASHBOARD");
        contentPanel.add(createFormPanel(), "FORM");
        contentPanel.add(createRecordsPanel(), "TABLE");
        contentPanel.add(createRankPanel(), "RANK");

        add(contentPanel, BorderLayout.CENTER);
    }

    private void addSidebarButton(String text, String cardName) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(200, 50));
        btn.setBackground(SIDEBAR_BG);
        btn.setForeground(TEXT_WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(HOVER_COLOR); }
            public void mouseExited(MouseEvent e) { btn.setBackground(SIDEBAR_BG); }
        });
        
        btn.addActionListener(e -> {
            cardLayout.show(contentPanel, cardName);
            if (cardName.equals("TABLE")) refreshTable();
            if (cardName.equals("RANK")) refreshRankTable();
            if (cardName.equals("DASHBOARD")) updateDashboard();
        });
        
        sidebar.add(btn);
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 20, 20));
        panel.setBackground(DARK_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        
        // Stats Cards (Placeholder labels for now)
        panel.add(createStatCard("Total Students", "0"));
        panel.add(createStatCard("Pass Rate", "0%"));
        panel.add(createStatCard("Top Performer", "-"));
        panel.add(createStatCard("Average Score", "0"));
        
        return panel;
    }

    private JPanel createStatCard(String title, String value) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBackground(SIDEBAR_BG);
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel t = new JLabel(title);
        t.setForeground(new Color(173, 181, 189));
        t.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        
        JLabel v = new JLabel(value);
        v.setForeground(TEXT_WHITE);
        v.setFont(new Font("Segoe UI", Font.BOLD, 32));
        v.setName(title); // Use name to identify for updates
        
        card.add(t, BorderLayout.NORTH);
        card.add(v, BorderLayout.CENTER);
        return card;
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(DARK_BG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Student Details");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(TEXT_WHITE);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(title, gbc);

        gbc.gridwidth = 1;
        String[] labels = {"Student ID:", "Full Name:", "Math Score:", "Science Score:", "English Score:"};
        JTextField[] fields = {
            idField = createStyledTextField(),
            nameField = createStyledTextField(),
            mathField = createStyledTextField(),
            scienceField = createStyledTextField(),
            englishField = createStyledTextField()
        };

        for (int i = 0; i < labels.length; i++) {
            gbc.gridy++;
            gbc.gridx = 0;
            JLabel lbl = new JLabel(labels[i]);
            lbl.setForeground(TEXT_WHITE);
            panel.add(lbl, gbc);
            
            gbc.gridx = 1;
            panel.add(fields[i], gbc);
        }

        gbc.gridy++;
        gbc.gridx = 1;
        saveBtn = new JButton("Save Record");
        styleButton(saveBtn, ACCENT_BLUE);
        saveBtn.addActionListener(e -> handleSave());
        panel.add(saveBtn, gbc);

        return panel;
    }

    private JPanel createRecordsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(DARK_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Search Bar
        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setOpaque(false);
        recordSearchField = createStyledTextField();
        recordSearchField.setPreferredSize(new Dimension(300, 35));
        recordSearchField.addActionListener(e -> handleSearch());
        
        JButton searchBtn = new JButton("Search");
        styleButton(searchBtn, SIDEBAR_BG);
        searchBtn.addActionListener(e -> handleSearch());
        
        top.add(new JLabel("Search (ID/Name):") {{ setForeground(TEXT_WHITE); }}, BorderLayout.WEST);
        top.add(recordSearchField, BorderLayout.CENTER);
        top.add(searchBtn, BorderLayout.EAST);
        
        panel.add(top, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID", "Name", "Math", "Science", "English", "Total", "%", "Grade", "Rank"};
        recordModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        recordTable = new JTable(recordModel);
        styleTable(recordTable);
        
        JScrollPane scroll = new JScrollPane(recordTable);
        scroll.getViewport().setBackground(DARK_BG);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        panel.add(scroll, BorderLayout.CENTER);

        // Buttons
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        
        JButton editBtn = new JButton("Edit");
        styleButton(editBtn, ACCENT_BLUE);
        editBtn.addActionListener(e -> handleEdit());
        
        JButton deleteBtn = new JButton("Delete");
        styleButton(deleteBtn, Color.RED.darker());
        deleteBtn.addActionListener(e -> handleDelete());

        actions.add(editBtn);
        actions.add(deleteBtn);
        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createRankPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(DARK_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Student Rank List");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(TEXT_WHITE);
        panel.add(title, BorderLayout.NORTH);

        // Table
        String[] cols = {"Rank", "ID", "Name", "Total", "%", "Grade"};
        rankModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        rankTable = new JTable(rankModel);
        styleTable(rankTable);
        
        JScrollPane scroll = new JScrollPane(rankTable);
        scroll.getViewport().setBackground(DARK_BG);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    // Styling Helpers
    private JTextField createStyledTextField() {
        JTextField f = new JTextField();
        f.setBackground(SIDEBAR_BG);
        f.setForeground(TEXT_WHITE);
        f.setCaretColor(TEXT_WHITE);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(HOVER_COLOR),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        return f;
    }

    private void styleButton(JButton b, Color bg) {
        b.setBackground(bg);
        b.setForeground(TEXT_WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setMargin(new Insets(10, 20, 10, 20));
    }

    private void styleTable(JTable table) {
        table.setBackground(DARK_BG);
        table.setForeground(TEXT_WHITE);
        table.setGridColor(HOVER_COLOR);
        table.setRowHeight(30);
        table.setSelectionBackground(ACCENT_BLUE);
        table.setSelectionForeground(TEXT_WHITE);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        JTableHeader header = table.getTableHeader();
        header.setBackground(SIDEBAR_BG);
        header.setForeground(TEXT_WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBorder(BorderFactory.createEmptyBorder());
    }

    // Logic Handlers
    private void handleSave() {
        try {
            String id = idField.getText();
            String name = nameField.getText();
            double m = Double.parseDouble(mathField.getText());
            double s = Double.parseDouble(scienceField.getText());
            double e = Double.parseDouble(englishField.getText());

            if (id.isEmpty() || name.isEmpty()) throw new Exception("All fields are required.");
            if (m < 0 || m > 100 || s < 0 || s > 100 || e < 0 || e > 100) 
                throw new Exception("Marks must be between 0 and 100.");

            Student student = new Student(id, name, m, s, e);
            if (isUpdateMode) {
                manager.updateStudent(student);
                JOptionPane.showMessageDialog(this, "Record updated successfully!");
            } else {
                manager.addStudent(student);
                JOptionPane.showMessageDialog(this, "Record added successfully!");
            }
            clearForm();
            cardLayout.show(contentPanel, "TABLE");
            refreshTable();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for marks.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleSearch() {
        String q = recordSearchField.getText();
        List<Student> results = manager.searchStudents(q);
        populateRecordTable(results);
    }

    private void handleDelete() {
        int row = recordTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a record to delete.");
            return;
        }
        String id = (String) recordModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete ID: " + id + "?");
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                manager.deleteStudent(id);
                refreshTable();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }

    private void handleEdit() {
        int row = recordTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a record to edit.");
            return;
        }
        String id = (String) recordModel.getValueAt(row, 0);
        manager.findStudentById(id).ifPresent(s -> {
            idField.setText(s.getId());
            idField.setEditable(false);
            nameField.setText(s.getName());
            mathField.setText(String.valueOf(s.getMath()));
            scienceField.setText(String.valueOf(s.getScience()));
            englishField.setText(String.valueOf(s.getEnglish()));
            isUpdateMode = true;
            saveBtn.setText("Update Record");
            cardLayout.show(contentPanel, "FORM");
        });
    }

    private void clearForm() {
        idField.setText("");
        idField.setEditable(true);
        nameField.setText("");
        mathField.setText("");
        scienceField.setText("");
        englishField.setText("");
        isUpdateMode = false;
        saveBtn.setText("Save Record");
    }

    private void refreshTable() {
        populateRecordTable(manager.getAllStudents());
    }

    private void refreshRankTable() {
        List<Student> students = manager.getAllStudents();
        students.sort((s1, s2) -> Integer.compare(s1.getRank(), s2.getRank()));
        populateRankTable(students);
    }

    public void addSampleData() {
        try {
            manager.addStudent(new Student("S101", "Alice Smith", 85, 92, 78));
            manager.addStudent(new Student("S102", "Bob Johnson", 70, 65, 80));
            manager.addStudent(new Student("S103", "Charlie Brown", 95, 88, 91));
            manager.addStudent(new Student("S104", "David Wilson", 55, 60, 58));
            manager.addStudent(new Student("S105", "Eva Davis", 40, 45, 50));
            refreshTable();
            updateDashboard();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void populateRecordTable(List<Student> students) {
        recordModel.setRowCount(0);
        for (Student s : students) {
            recordModel.addRow(new Object[]{
                s.getId(), s.getName(), s.getMath(), s.getScience(), s.getEnglish(),
                s.getTotal(), String.format("%.2f", s.getPercentage()), s.getGrade(), s.getRank()
            });
        }
    }

    private void populateRankTable(List<Student> students) {
        rankModel.setRowCount(0);
        for (Student s : students) {
            rankModel.addRow(new Object[]{
                s.getRank(), s.getId(), s.getName(), s.getTotal(), 
                String.format("%.2f", s.getPercentage()), s.getGrade()
            });
        }
    }

    private void updateDashboard() {
        List<Student> all = manager.getAllStudents();
        int total = all.size();
        long passCount = all.stream().filter(s -> !s.getGrade().equals("F")).count();
        double avg = all.stream().mapToDouble(Student::getPercentage).average().orElse(0.0);
        String top = all.stream()
                .max((s1, s2) -> Double.compare(s1.getPercentage(), s2.getPercentage()))
                .map(Student::getName).orElse("-");

        // This is a bit hacky but works for the demo: find the labels by their "name" and update text
        updateStatCardValue("Total Students", String.valueOf(total));
        updateStatCardValue("Pass Rate", total == 0 ? "0%" : String.format("%.1f%%", (passCount * 100.0 / total)));
        updateStatCardValue("Top Performer", top);
        updateStatCardValue("Average Score", String.format("%.1f", avg));
    }

    private void updateStatCardValue(String name, String val) {
        for (Component c : contentPanel.getComponents()) {
            if (c instanceof JPanel) {
                findAndSetLabel((JPanel) c, name, val);
            }
        }
    }

    private void findAndSetLabel(JPanel p, String name, String val) {
        for (Component c : p.getComponents()) {
            if (c instanceof JLabel && name.equals(c.getName())) {
                ((JLabel) c).setText(val);
            } else if (c instanceof JPanel) {
                findAndSetLabel((JPanel) c, name, val);
            }
        }
    }
}

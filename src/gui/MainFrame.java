package gui;

import models.*;
import filehandling.*;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class MainFrame extends JFrame {
    private Institution institution;
    private JPanel mainPanel;
    private CardLayout cardLayout;

    // Color scheme
    public static final Color BG_DARK = new Color(18, 22, 36);
    public static final Color BG_CARD = new Color(26, 32, 52);
    public static final Color ACCENT = new Color(99, 179, 237);
    public static final Color ACCENT2 = new Color(72, 149, 239);
    public static final Color SUCCESS = new Color(72, 199, 142);
    public static final Color WARNING = new Color(255, 184, 77);
    public static final Color DANGER = new Color(252, 92, 101);
    public static final Color TEXT_PRIMARY = new Color(237, 242, 247);
    public static final Color TEXT_SECONDARY = new Color(160, 174, 192);
    public static final Color BORDER_COLOR = new Color(45, 55, 80);

    // Status bar
    private JLabel statusLabel;
    private JLabel institutionLabel;

    public MainFrame() {
        setTitle("Smart Timetable Generator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 750);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);

        // Try to load existing data
        institution = JSONHandler.loadFromJSON();

        if (institution == null) {
            showSetupDialog();
        }

        initUI();
        setVisible(true);
    }

    private void showSetupDialog() {
        JDialog dialog = new JDialog(this, "Welcome - Setup Institution", true);
        dialog.setSize(480, 280);
        dialog.setLocationRelativeTo(null);
        dialog.setResizable(false);

        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(BG_CARD);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JLabel titleLabel = new JLabel("Smart Timetable Generator", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(ACCENT);

        JLabel subLabel = new JLabel("Enter your institution name to get started:", SwingConstants.CENTER);
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subLabel.setForeground(TEXT_SECONDARY);

        JTextField nameField = new JTextField();
        nameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        nameField.setBackground(BG_DARK);
        nameField.setForeground(TEXT_PRIMARY);
        nameField.setCaretColor(ACCENT);
        nameField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ACCENT, 2),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        JButton startBtn = createStyledButton("Start  →", ACCENT, BG_DARK);
        startBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));

        startBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please enter institution name!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            institution = new Institution(name);
            JSONHandler.saveToJSON(institution);
            dialog.dispose();
        });

        nameField.addActionListener(e -> startBtn.doClick());

        JPanel centerPanel = new JPanel(new GridLayout(3, 1, 0, 12));
        centerPanel.setBackground(BG_CARD);
        centerPanel.add(subLabel);
        centerPanel.add(nameField);
        centerPanel.add(startBtn);

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(centerPanel, BorderLayout.CENTER);

        dialog.add(panel);
        dialog.setVisible(true);

        if (institution == null) {
            System.exit(0);
        }
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // IMPORTANT:
        // Create CardLayout BEFORE sidebar because
        // the dashboard button is selected inside createSidebar()
        // and it calls showPanel()
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(BG_DARK);

        // Top bar
        JPanel topBar = createTopBar();
        add(topBar, BorderLayout.NORTH);

        // Sidebar
        JPanel sidebar = createSidebar();
        add(sidebar, BorderLayout.WEST);

        // Main panels
        mainPanel.add(new DashboardPanel(this), "DASHBOARD");
        mainPanel.add(new BuildingPanel(this), "BUILDINGS");
        mainPanel.add(new DepartmentPanel(this), "DEPARTMENTS");
        mainPanel.add(new TimetablePanel(this), "TIMETABLE");

        add(mainPanel, BorderLayout.CENTER);

        // Status bar
        JPanel statusBar = createStatusBar();
        add(statusBar, BorderLayout.SOUTH);

        // Show first page
        showPanel("DASHBOARD");
    }

    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(BG_CARD);
        topBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
            BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));
        topBar.setPreferredSize(new Dimension(0, 60));

        institutionLabel = new JLabel("🏫  " + institution.getName());
        institutionLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        institutionLabel.setForeground(TEXT_PRIMARY);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightPanel.setBackground(BG_CARD);

        JButton saveBtn = createStyledButton("💾 Save", SUCCESS, BG_CARD);
        saveBtn.addActionListener(e -> saveData());

        JButton exportCSVBtn = createStyledButton("📊 Export CSV", WARNING, BG_CARD);
        exportCSVBtn.addActionListener(e -> exportAllCSV());

        JButton renameBtn = createStyledButton("✏ Rename", ACCENT, BG_CARD);
        renameBtn.addActionListener(e -> renameInstitution());

        rightPanel.add(renameBtn);
        rightPanel.add(exportCSVBtn);
        rightPanel.add(saveBtn);

        topBar.add(institutionLabel, BorderLayout.WEST);
        topBar.add(rightPanel, BorderLayout.EAST);

        return topBar;
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(BG_CARD);
        sidebar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER_COLOR),
            BorderFactory.createEmptyBorder(20, 10, 20, 10)
        ));
        sidebar.setPreferredSize(new Dimension(200, 0));

        String[][] menuItems = {
            {"🏠", "Dashboard", "DASHBOARD"},
            {"🏢", "Buildings", "BUILDINGS"},
            {"🏛", "Departments", "DEPARTMENTS"},
            {"📅", "Timetable", "TIMETABLE"}
        };

        ButtonGroup group = new ButtonGroup();
        for (String[] item : menuItems) {
            JToggleButton btn = createNavButton(item[0], item[1], item[2]);
            group.add(btn);
            sidebar.add(btn);
            sidebar.add(Box.createVerticalStrut(5));
            if (item[2].equals("DASHBOARD")) btn.setSelected(true);
        }

        sidebar.add(Box.createVerticalGlue());

        JLabel versionLabel = new JLabel("v1.0.0", SwingConstants.CENTER);
        versionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        versionLabel.setForeground(TEXT_SECONDARY);
        versionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(versionLabel);

        return sidebar;
    }

    private JToggleButton createNavButton(String icon, String text, String panelName) {
        JToggleButton btn = new JToggleButton(icon + "  " + text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setForeground(TEXT_SECONDARY);
        btn.setBackground(BG_CARD);
        btn.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));

        btn.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                btn.setBackground(new Color(35, 45, 70));
                btn.setForeground(ACCENT);
                btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 3, 0, 0, ACCENT),
                    BorderFactory.createEmptyBorder(12, 12, 12, 15)
                ));
                showPanel(panelName);
            } else {
                btn.setBackground(BG_CARD);
                btn.setForeground(TEXT_SECONDARY);
                btn.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));
            }
        });

        return btn;
    }

    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(new Color(12, 15, 28));
        statusBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR),
            BorderFactory.createEmptyBorder(5, 15, 5, 15)
        ));

        statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(TEXT_SECONDARY);

        JLabel statsLabel = new JLabel(getStatsText());
        statsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statsLabel.setForeground(TEXT_SECONDARY);

        statusBar.add(statusLabel, BorderLayout.WEST);
        statusBar.add(statsLabel, BorderLayout.EAST);

        return statusBar;
    }

    // ─── Public helpers ───────────────────────────────────────────────────────

    public Institution getInstitution() { return institution; }

    public void showPanel(String name) {

        // Prevent crash during startup
        if (cardLayout == null || mainPanel == null) {
            return;
        }

        cardLayout.show(mainPanel, name);

        for (Component c : mainPanel.getComponents()) {
            if (c.isVisible() && c instanceof Refreshable) {
                ((Refreshable) c).refresh();
            }
        }
    }

    public void setStatus(String msg) {
        if (statusLabel != null) statusLabel.setText(msg);
    }

    public void saveData() {
        JSONHandler.saveToJSON(institution);
        setStatus("✅ Data saved successfully at " + java.time.LocalTime.now().withNano(0));
        refreshInstitutionLabel();
    }

    public void refreshInstitutionLabel() {
        if (institutionLabel != null)
            institutionLabel.setText("🏫  " + institution.getName());
    }

    private String getStatsText() {
        return "Buildings: " + institution.getTotalBuildings()
             + "  |  Departments: " + institution.getTotalDepartments()
             + "  |  Rooms: " + institution.getTotalRooms()
             + "  |  Available: " + institution.getTotalAvailableRooms();
    }

    private void renameInstitution() {
        String newName = JOptionPane.showInputDialog(this,
            "Enter new institution name:", institution.getName());
        if (newName != null && !newName.trim().isEmpty()) {
            institution.setName(newName.trim());
            saveData();
        }
    }

    private void exportAllCSV() {
        CSVHandler.exportBuildingReport(institution);
        CSVHandler.exportAllTimetables(institution);
        setStatus("✅ CSV files exported to 'data/' folder");
        JOptionPane.showMessageDialog(this,
            "Exported:\n• data/building_report.csv\n• data/all_timetables.csv",
            "Export Successful", JOptionPane.INFORMATION_MESSAGE);
    }

    // ─── Utility ──────────────────────────────────────────────────────────────

    public static JButton createStyledButton(String text, Color fg, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(fg);
        btn.setBackground(bg);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(fg.darker(), 1),
            BorderFactory.createEmptyBorder(7, 16, 7, 16)
        ));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(fg.darker()); btn.setForeground(Color.WHITE); }
            public void mouseExited(MouseEvent e) { btn.setBackground(bg); btn.setForeground(fg); }
        });

        return btn;
    }

    public interface Refreshable {
        void refresh();
    }
}

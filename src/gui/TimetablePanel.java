package gui;

import models.*;
import filehandling.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class TimetablePanel extends JPanel implements MainFrame.Refreshable {
    private MainFrame frame;

    private JComboBox<String> deptBox;
    private JComboBox<String> yearBox;
    private JTextField sectionField;
    private JTable timetableTable;
    private DefaultTableModel tableModel;

    private Timetable currentTimetable = null;

    private static final String[] DAYS = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"};
    private static final String[] TIME_SLOTS = {
        "08:00-09:00", "09:00-10:00", "10:00-11:00", "11:00-12:00",
        "12:00-01:00", "01:00-02:00", "02:00-03:00", "03:00-04:00"
    };

    public TimetablePanel(MainFrame frame) {
        this.frame = frame;
        setBackground(MainFrame.BG_DARK);
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        buildUI();
    }

    private void buildUI() {
        JLabel title = new JLabel("📅  Timetable Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(MainFrame.TEXT_PRIMARY);
        add(title, BorderLayout.NORTH);

        // Selector bar
        JPanel selectorBar = createSelectorBar();
        add(selectorBar, BorderLayout.CENTER);

        // Table area (initially hidden, shown after selection)
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setBackground(MainFrame.BG_DARK);

        String[] cols = {"Day / Time", "08:00-09:00", "09:00-10:00", "10:00-11:00",
            "11:00-12:00", "12:00-01:00", "01:00-02:00", "02:00-03:00", "03:00-04:00"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        timetableTable = new JTable(tableModel);
        styleTable();

        JScrollPane scroll = new JScrollPane(timetableTable);
        scroll.setBorder(BorderFactory.createLineBorder(MainFrame.BORDER_COLOR));
        scroll.getViewport().setBackground(MainFrame.BG_DARK);
        scroll.setBackground(MainFrame.BG_DARK);

        JPanel actionPanel = createActionBar();

        bottomPanel.add(scroll, BorderLayout.CENTER);
        bottomPanel.add(actionPanel, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JPanel createSelectorBar() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        panel.setBackground(MainFrame.BG_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainFrame.BORDER_COLOR),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        JLabel deptLabel = styledLabel("Department:");
        deptBox = new JComboBox<>();
        styleCombo(deptBox);

        JLabel yearLabel = styledLabel("Year:");
        yearBox = new JComboBox<>(new String[]{"1st Year", "2nd Year", "3rd Year", "4th Year"});
        styleCombo(yearBox);

        JLabel sectionLabel = styledLabel("Section:");
        sectionField = new JTextField("A", 5);
        sectionField.setBackground(MainFrame.BG_DARK);
        sectionField.setForeground(MainFrame.TEXT_PRIMARY);
        sectionField.setCaretColor(MainFrame.ACCENT);
        sectionField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainFrame.BORDER_COLOR),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        sectionField.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JButton loadBtn = MainFrame.createStyledButton("Load / Create", MainFrame.ACCENT, MainFrame.BG_CARD);
        loadBtn.addActionListener(e -> loadOrCreateTimetable());

        panel.add(deptLabel); panel.add(deptBox);
        panel.add(yearLabel); panel.add(yearBox);
        panel.add(sectionLabel); panel.add(sectionField);
        panel.add(loadBtn);

        return panel;
    }

    private JPanel createActionBar() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panel.setBackground(MainFrame.BG_DARK);

        JButton addEntryBtn = MainFrame.createStyledButton("➕ Add Entry", MainFrame.SUCCESS, MainFrame.BG_DARK);
        addEntryBtn.addActionListener(e -> addTimetableEntry());

        JButton editEntryBtn = MainFrame.createStyledButton("✏ Edit Entry", MainFrame.ACCENT, MainFrame.BG_DARK);
        editEntryBtn.addActionListener(e -> editTimetableEntry());

        JButton delEntryBtn = MainFrame.createStyledButton("🗑 Delete Entry", MainFrame.DANGER, MainFrame.BG_DARK);
        delEntryBtn.addActionListener(e -> deleteEntry());

        JButton exportBtn = MainFrame.createStyledButton("📊 Export CSV", MainFrame.WARNING, MainFrame.BG_DARK);
        exportBtn.addActionListener(e -> exportCurrentTimetable());

        JButton clearBtn = MainFrame.createStyledButton("🗑 Clear All", MainFrame.DANGER, MainFrame.BG_DARK);
        clearBtn.addActionListener(e -> clearTimetable());

        panel.add(addEntryBtn);
        panel.add(editEntryBtn);
        panel.add(delEntryBtn);
        panel.add(Box.createHorizontalStrut(20));
        panel.add(exportBtn);
        panel.add(clearBtn);

        return panel;
    }

    // ─── Actions ─────────────────────────────────────────────────────────────

    private void loadOrCreateTimetable() {
        String dept = (String) deptBox.getSelectedItem();
        String year = (String) yearBox.getSelectedItem();
        String section = sectionField.getText().trim().toUpperCase();

        if (dept == null || dept.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Please add departments first!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (section.isEmpty()) section = "A";

        currentTimetable = frame.getInstitution().getTimetable(dept, year, section);
        if (currentTimetable == null) {
            currentTimetable = new Timetable(dept, year, section);
            frame.getInstitution().addTimetable(currentTimetable);
            frame.saveData();
        }

        refreshTable();
        frame.setStatus("✅ Timetable loaded: " + dept + " - " + year + " - Section " + section);
    }

    private void addTimetableEntry() {
        if (currentTimetable == null) {
            JOptionPane.showMessageDialog(frame, "Load or create a timetable first!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Department dept = frame.getInstitution().getDepartment(currentTimetable.getDepartment());

        JComboBox<String> dayBox = new JComboBox<>(DAYS);
        JComboBox<String> timeBox = new JComboBox<>(TIME_SLOTS);

        List<String> subjects = dept != null ? dept.getSubjects() : List.of();
        JComboBox<String> subjectBox = new JComboBox<>(subjects.toArray(new String[0]));
        JTextField customSubject = new JTextField();

        List<String> teachers = frame.getInstitution().getTeachers();
        JComboBox<String> teacherBox = new JComboBox<>(teachers.toArray(new String[0]));

        // Build room list
        java.util.List<String> roomOptions = new java.util.ArrayList<>();
        String buildingName = "";
        for (Building b : frame.getInstitution().getBuildings()) {
            for (Floor f : b.getFloors()) {
                for (Room r : f.getRooms()) {
                    roomOptions.add(b.getBuildingName() + " | Floor " + f.getFloorNumber() + " | " + r.getRoomNumber() + " [" + r.getRoomType() + "]");
                }
            }
        }
        JComboBox<String> roomBox = new JComboBox<>(roomOptions.toArray(new String[0]));

        Object[] msg = {
            "Day:", dayBox,
            "Time Slot:", timeBox,
            "Subject (from list):", subjectBox,
            "Or enter custom subject:", customSubject,
            "Teacher:", teacherBox,
            "Room:", roomBox
        };

        int res = JOptionPane.showConfirmDialog(frame, msg, "Add Timetable Entry", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            String day = (String) dayBox.getSelectedItem();
            String time = (String) timeBox.getSelectedItem();

            if (currentTimetable.hasConflict(day, time)) {
                JOptionPane.showMessageDialog(frame, "⚠️ Conflict! This slot is already occupied!", "Conflict Detected", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String subject = customSubject.getText().trim().isEmpty()
                ? (String) subjectBox.getSelectedItem()
                : customSubject.getText().trim();
            String teacher = teachers.isEmpty() ? "N/A" : (String) teacherBox.getSelectedItem();

            String roomSel = roomOptions.isEmpty() ? "N/A" : (String) roomBox.getSelectedItem();
            String roomNo = "N/A", building = "N/A";
            if (!roomSel.equals("N/A") && roomSel.contains("|")) {
                String[] parts = roomSel.split(" \\| ");
                building = parts[0];
                roomNo = parts[2].split(" \\[")[0];
            }

            currentTimetable.addEntry(new Timetable.TimetableEntry(day, time, subject, teacher, roomNo, building));
            frame.saveData();
            refreshTable();
            frame.setStatus("✅ Entry added: " + day + " " + time + " - " + subject);
        }
    }

    private void editTimetableEntry() {
        if (currentTimetable == null) return;
        int row = timetableTable.getSelectedRow();
        int col = timetableTable.getSelectedColumn();
        if (row == -1 || col <= 0) {
            JOptionPane.showMessageDialog(frame, "Click on a filled cell to edit.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String day = DAYS[row];
        String time = TIME_SLOTS[col - 1];
        Timetable.TimetableEntry entry = currentTimetable.getEntries().stream()
            .filter(e -> e.getDay().equals(day) && e.getTimeSlot().equals(time))
            .findFirst().orElse(null);

        if (entry == null) {
            JOptionPane.showMessageDialog(frame, "No entry in this slot.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JTextField subjectField = new JTextField(entry.getSubject());
        JTextField teacherField = new JTextField(entry.getTeacher());
        JTextField roomField = new JTextField(entry.getRoomNumber());

        Object[] msg = {"Subject:", subjectField, "Teacher:", teacherField, "Room:", roomField};
        int res = JOptionPane.showConfirmDialog(frame, msg, "Edit Entry: " + day + " " + time, JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            entry.setSubject(subjectField.getText().trim());
            entry.setTeacher(teacherField.getText().trim());
            entry.setRoomNumber(roomField.getText().trim());
            frame.saveData();
            refreshTable();
        }
    }

    private void deleteEntry() {
        if (currentTimetable == null) return;
        int row = timetableTable.getSelectedRow();
        int col = timetableTable.getSelectedColumn();
        if (row == -1 || col <= 0) return;

        String day = DAYS[row];
        String time = TIME_SLOTS[col - 1];
        currentTimetable.getEntries().removeIf(e -> e.getDay().equals(day) && e.getTimeSlot().equals(time));
        frame.saveData();
        refreshTable();
        frame.setStatus("✅ Entry deleted: " + day + " " + time);
    }

    private void exportCurrentTimetable() {
        if (currentTimetable == null) return;
        CSVHandler.exportTimetableToCSV(currentTimetable);
        frame.setStatus("✅ Timetable exported to CSV");
        JOptionPane.showMessageDialog(frame, "Exported to data/ folder!", "Export", JOptionPane.INFORMATION_MESSAGE);
    }

    private void clearTimetable() {
        if (currentTimetable == null) return;
        int res = JOptionPane.showConfirmDialog(frame, "Clear all entries?", "Confirm", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (res == JOptionPane.YES_OPTION) {
            currentTimetable.getEntries().clear();
            frame.saveData();
            refreshTable();
        }
    }

    // ─── Refresh ─────────────────────────────────────────────────────────────

    @Override
    public void refresh() {
        deptBox.removeAllItems();
        for (Department d : frame.getInstitution().getDepartments())
            deptBox.addItem(d.getDepartmentName());
        if (currentTimetable != null) refreshTable();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (String day : DAYS) {
            Object[] row = new Object[TIME_SLOTS.length + 1];
            row[0] = day;
            for (int i = 0; i < TIME_SLOTS.length; i++) {
                final int fi = i;
                String slot = TIME_SLOTS[i];
                if (currentTimetable != null) {
                    currentTimetable.getEntries().stream()
                        .filter(e -> e.getDay().equals(day) && e.getTimeSlot().equals(slot))
                        .findFirst()
                        .ifPresent(e -> row[fi + 1] = e.getSubject() + "\n" + e.getTeacher());
                }
            }
            tableModel.addRow(row);
        }
    }

    // ─── Style helpers ────────────────────────────────────────────────────────

    private void styleTable() {
        timetableTable.setBackground(MainFrame.BG_DARK);
        timetableTable.setForeground(MainFrame.TEXT_PRIMARY);
        timetableTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        timetableTable.setRowHeight(55);
        timetableTable.setShowGrid(true);
        timetableTable.setGridColor(MainFrame.BORDER_COLOR);
        timetableTable.setSelectionBackground(new Color(35, 75, 120));
        timetableTable.setSelectionForeground(Color.WHITE);
        timetableTable.getTableHeader().setBackground(MainFrame.BG_CARD);
        timetableTable.getTableHeader().setForeground(MainFrame.ACCENT);
        timetableTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));

        // Color cells with content
        timetableTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean f, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, f, r, c);
                setHorizontalAlignment(SwingConstants.CENTER);
                if (c == 0) {
                    setBackground(MainFrame.BG_CARD);
                    setForeground(MainFrame.ACCENT);
                    setFont(new Font("Segoe UI", Font.BOLD, 12));
                } else if (v != null && !v.toString().isEmpty()) {
                    setBackground(new Color(30, 60, 40));
                    setForeground(MainFrame.SUCCESS);
                    setFont(new Font("Segoe UI", Font.PLAIN, 11));
                } else {
                    setBackground(MainFrame.BG_DARK);
                    setForeground(MainFrame.TEXT_SECONDARY);
                    setText("Free");
                }
                setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
                return this;
            }
        });

        timetableTable.getColumnModel().getColumn(0).setPreferredWidth(90);
    }

    private JLabel styledLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(MainFrame.TEXT_SECONDARY);
        return l;
    }

    private void styleCombo(JComboBox<String> box) {
        box.setBackground(MainFrame.BG_DARK);
        box.setForeground(MainFrame.TEXT_PRIMARY);
        box.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        box.setPreferredSize(new Dimension(160, 32));
    }
}

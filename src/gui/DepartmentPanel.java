package gui;

import models.*;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

public class DepartmentPanel extends JPanel implements MainFrame.Refreshable {
    private MainFrame frame;
    private JList<String> deptList;
    private DefaultListModel<String> deptModel;
    private JPanel detailPanel;
    private String currentDept = null;

    // Detail fields
    private JLabel deptNameLabel;
    private JLabel buildingLabel;
    private JLabel floorLabel;
    private DefaultListModel<String> yearsModel;
    private DefaultListModel<String> subjectsModel;
    private JList<String> teachersList;
    private DefaultListModel<String> teachersModel;

    public DepartmentPanel(MainFrame frame) {
        this.frame = frame;
        setBackground(MainFrame.BG_DARK);
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        buildUI();
    }

    private void buildUI() {
        JLabel title = new JLabel("🏛  Department Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(MainFrame.TEXT_PRIMARY);
        add(title, BorderLayout.NORTH);

        // Left: dept list
        JPanel leftPanel = new JPanel(new BorderLayout(8, 8));
        leftPanel.setBackground(MainFrame.BG_CARD);
        leftPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainFrame.BORDER_COLOR),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        leftPanel.setPreferredSize(new Dimension(220, 0));

        JLabel listTitle = new JLabel("Departments");
        listTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        listTitle.setForeground(MainFrame.ACCENT);

        deptModel = new DefaultListModel<>();
        deptList = new JList<>(deptModel);
        deptList.setBackground(MainFrame.BG_DARK);
        deptList.setForeground(MainFrame.TEXT_PRIMARY);
        deptList.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        deptList.setSelectionBackground(new Color(35, 55, 90));
        deptList.setSelectionForeground(MainFrame.ACCENT);
        deptList.setCellRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean sel, boolean foc) {
                super.getListCellRendererComponent(l, v, i, sel, foc);
                setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
                return this;
            }
        });

        deptList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && deptList.getSelectedValue() != null) {
                currentDept = deptList.getSelectedValue();
                showDeptDetail();
            }
        });

        JScrollPane scroll = new JScrollPane(deptList);
        scroll.setBorder(BorderFactory.createLineBorder(MainFrame.BORDER_COLOR));
        scroll.getViewport().setBackground(MainFrame.BG_DARK);

        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 5, 0));
        btnPanel.setBackground(MainFrame.BG_CARD);
        JButton addBtn = MainFrame.createStyledButton("+ Add", MainFrame.SUCCESS, MainFrame.BG_CARD);
        JButton delBtn = MainFrame.createStyledButton("🗑 Del", MainFrame.DANGER, MainFrame.BG_CARD);
        addBtn.addActionListener(e -> addDepartment());
        delBtn.addActionListener(e -> deleteDepartment());
        btnPanel.add(addBtn);
        btnPanel.add(delBtn);

        leftPanel.add(listTitle, BorderLayout.NORTH);
        leftPanel.add(scroll, BorderLayout.CENTER);
        leftPanel.add(btnPanel, BorderLayout.SOUTH);

        // Right: detail panel
        detailPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        detailPanel.setBackground(MainFrame.BG_DARK);
        detailPanel.add(createInfoCard());
        detailPanel.add(createYearsSubjectsCard());
        detailPanel.add(createTeachersCard());

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, detailPanel);
        split.setDividerLocation(220);
        split.setDividerSize(3);
        split.setBorder(null);
        split.setBackground(MainFrame.BG_DARK);

        add(split, BorderLayout.CENTER);
        refresh();
    }

    private JPanel createInfoCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(MainFrame.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainFrame.BORDER_COLOR),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel title = new JLabel("📋 Info & Location");
        title.setFont(new Font("Segoe UI", Font.BOLD, 13));
        title.setForeground(MainFrame.ACCENT);

        deptNameLabel = infoLabel("Department: —");
        buildingLabel = infoLabel("Building: —");
        floorLabel = infoLabel("Floor: —");

        JButton assignBuildingBtn = MainFrame.createStyledButton("🏢 Assign Building/Floor", MainFrame.ACCENT, MainFrame.BG_CARD);
        assignBuildingBtn.addActionListener(e -> assignLocation());

        card.add(title);
        card.add(Box.createVerticalStrut(15));
        card.add(deptNameLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(buildingLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(floorLabel);
        card.add(Box.createVerticalStrut(20));
        card.add(assignBuildingBtn);

        return card;
    }

    private JPanel createYearsSubjectsCard() {
        JPanel card = new JPanel(new GridLayout(2, 1, 0, 10));
        card.setBackground(MainFrame.BG_DARK);

        // Years
        JPanel yearsCard = new JPanel(new BorderLayout(5, 5));
        yearsCard.setBackground(MainFrame.BG_CARD);
        yearsCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainFrame.BORDER_COLOR),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        JLabel yearsTitle = new JLabel("📚 Years");
        yearsTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        yearsTitle.setForeground(MainFrame.ACCENT);
        yearsModel = new DefaultListModel<>();
        JList<String> yearsList = styledList(yearsModel);
        JPanel yearsBtnPanel = new JPanel(new GridLayout(1, 2, 5, 0));
        yearsBtnPanel.setBackground(MainFrame.BG_CARD);
        JButton addYear = MainFrame.createStyledButton("+ Add", MainFrame.SUCCESS, MainFrame.BG_CARD);
        JButton delYear = MainFrame.createStyledButton("🗑 Del", MainFrame.DANGER, MainFrame.BG_CARD);
        addYear.addActionListener(e -> addYear());
        delYear.addActionListener(e -> {
            String sel = yearsList.getSelectedValue();
            if (sel != null && currentDept != null) {
                frame.getInstitution().getDepartment(currentDept).removeYear(sel);
                frame.saveData(); showDeptDetail();
            }
        });
        yearsBtnPanel.add(addYear); yearsBtnPanel.add(delYear);
        yearsCard.add(yearsTitle, BorderLayout.NORTH);
        yearsCard.add(new JScrollPane(yearsList), BorderLayout.CENTER);
        yearsCard.add(yearsBtnPanel, BorderLayout.SOUTH);

        // Subjects
        JPanel subjectsCard = new JPanel(new BorderLayout(5, 5));
        subjectsCard.setBackground(MainFrame.BG_CARD);
        subjectsCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainFrame.BORDER_COLOR),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        JLabel subjectsTitle = new JLabel("📖 Subjects");
        subjectsTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        subjectsTitle.setForeground(MainFrame.ACCENT);
        subjectsModel = new DefaultListModel<>();
        JList<String> subsList = styledList(subjectsModel);
        JPanel subsBtnPanel = new JPanel(new GridLayout(1, 2, 5, 0));
        subsBtnPanel.setBackground(MainFrame.BG_CARD);
        JButton addSub = MainFrame.createStyledButton("+ Add", MainFrame.SUCCESS, MainFrame.BG_CARD);
        JButton delSub = MainFrame.createStyledButton("🗑 Del", MainFrame.DANGER, MainFrame.BG_CARD);
        addSub.addActionListener(e -> addSubject());
        delSub.addActionListener(e -> {
            String sel = subsList.getSelectedValue();
            if (sel != null && currentDept != null) {
                frame.getInstitution().getDepartment(currentDept).removeSubject(sel);
                frame.saveData(); showDeptDetail();
            }
        });
        subsBtnPanel.add(addSub); subsBtnPanel.add(delSub);
        subjectsCard.add(subjectsTitle, BorderLayout.NORTH);
        subjectsCard.add(new JScrollPane(subsList), BorderLayout.CENTER);
        subjectsCard.add(subsBtnPanel, BorderLayout.SOUTH);

        card.add(yearsCard);
        card.add(subjectsCard);
        return card;
    }

    private JPanel createTeachersCard() {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBackground(MainFrame.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainFrame.BORDER_COLOR),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JLabel title = new JLabel("👨‍🏫 Teachers (Global)");
        title.setFont(new Font("Segoe UI", Font.BOLD, 13));
        title.setForeground(MainFrame.ACCENT);

        teachersModel = new DefaultListModel<>();
        teachersList = styledList(teachersModel);

        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 5, 0));
        btnPanel.setBackground(MainFrame.BG_CARD);
        JButton addBtn = MainFrame.createStyledButton("+ Add", MainFrame.SUCCESS, MainFrame.BG_CARD);
        JButton delBtn = MainFrame.createStyledButton("🗑 Del", MainFrame.DANGER, MainFrame.BG_CARD);
        addBtn.addActionListener(e -> addTeacher());
        delBtn.addActionListener(e -> deleteTeacher());
        btnPanel.add(addBtn); btnPanel.add(delBtn);

        card.add(title, BorderLayout.NORTH);
        card.add(new JScrollPane(teachersList), BorderLayout.CENTER);
        card.add(btnPanel, BorderLayout.SOUTH);

        return card;
    }

    // ─── Actions ─────────────────────────────────────────────────────────────

    private void addDepartment() {
        String name = JOptionPane.showInputDialog(frame, "Department Name:");
        if (name != null && !name.trim().isEmpty()) {
            name = name.trim();
            if (frame.getInstitution().getDepartment(name) != null) {
                JOptionPane.showMessageDialog(frame, "Department already exists!");
                return;
            }
            frame.getInstitution().addDepartment(new Department(name));
            frame.saveData(); refresh();
        }
    }

    private void deleteDepartment() {
        if (currentDept == null) return;
        int res = JOptionPane.showConfirmDialog(frame, "Delete department '" + currentDept + "'?",
            "Confirm", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (res == JOptionPane.YES_OPTION) {
            frame.getInstitution().removeDepartment(currentDept);
            currentDept = null;
            frame.saveData(); refresh();
        }
    }

    private void assignLocation() {
        if (currentDept == null) return;
        Department dept = frame.getInstitution().getDepartment(currentDept);
        List<Building> buildings = frame.getInstitution().getBuildings();
        if (buildings.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Add buildings first!");
            return;
        }

        String[] bNames = buildings.stream().map(Building::getBuildingName).toArray(String[]::new);
        JComboBox<String> bBox = new JComboBox<>(bNames);
        if (!dept.getAssignedBuilding().isEmpty()) bBox.setSelectedItem(dept.getAssignedBuilding());

        String[] floorOpts = new String[buildings.get(0).getTotalFloors() + 1];
        floorOpts[0] = "Entire Building";
        for (int i = 1; i <= buildings.get(0).getTotalFloors(); i++) floorOpts[i] = "Floor " + i;
        JComboBox<String> fBox = new JComboBox<>(floorOpts);

        bBox.addActionListener(e -> {
            Building sel = frame.getInstitution().getBuilding((String) bBox.getSelectedItem());
            if (sel == null) return;
            fBox.removeAllItems();
            fBox.addItem("Entire Building");
            for (int i = 1; i <= sel.getTotalFloors(); i++) fBox.addItem("Floor " + i);
        });

        Object[] msg = {"Select Building:", bBox, "Select Floor:", fBox};
        int res = JOptionPane.showConfirmDialog(frame, msg, "Assign Location", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            dept.setAssignedBuilding((String) bBox.getSelectedItem());
            String floorSel = (String) fBox.getSelectedItem();
            dept.setAssignedFloor(floorSel.equals("Entire Building") ? -1 :
                Integer.parseInt(floorSel.split(" ")[1]));
            frame.saveData(); showDeptDetail();
        }
    }

    private void addYear() {
        if (currentDept == null) return;
        String[] years = {"1st Year", "2nd Year", "3rd Year", "4th Year"};
        String sel = (String) JOptionPane.showInputDialog(frame, "Select Year:", "Add Year",
            JOptionPane.PLAIN_MESSAGE, null, years, years[0]);
        if (sel != null) {
            frame.getInstitution().getDepartment(currentDept).addYear(sel);
            frame.saveData(); showDeptDetail();
        }
    }

    private void addSubject() {
        if (currentDept == null) return;
        String sub = JOptionPane.showInputDialog(frame, "Subject Name:");
        if (sub != null && !sub.trim().isEmpty()) {
            frame.getInstitution().getDepartment(currentDept).addSubject(sub.trim());
            frame.saveData(); showDeptDetail();
        }
    }

    private void addTeacher() {
        String name = JOptionPane.showInputDialog(frame, "Teacher Name:");
        if (name != null && !name.trim().isEmpty()) {
            frame.getInstitution().addTeacher(name.trim());
            frame.saveData(); showDeptDetail();
        }
    }

    private void deleteTeacher() {
        String sel = teachersList.getSelectedValue();
        if (sel != null) {
            frame.getInstitution().removeTeacher(sel);
            frame.saveData(); showDeptDetail();
        }
    }

    // ─── Refresh ──────────────────────────────────────────────────────────────

    @Override
    public void refresh() {
        deptModel.clear();
        for (Department d : frame.getInstitution().getDepartments())
            deptModel.addElement(d.getDepartmentName());

        teachersModel.clear();
        for (String t : frame.getInstitution().getTeachers())
            teachersModel.addElement(t);

        if (currentDept != null) showDeptDetail();
    }

    private void showDeptDetail() {
        if (currentDept == null) return;
        Department dept = frame.getInstitution().getDepartment(currentDept);
        if (dept == null) return;

        deptNameLabel.setText("Department: " + dept.getDepartmentName());
        buildingLabel.setText("Building: " + (dept.getAssignedBuilding().isEmpty() ? "—" : dept.getAssignedBuilding()));
        floorLabel.setText("Floor: " + (dept.getAssignedFloor() == -1 ? "Entire Building" : "Floor " + dept.getAssignedFloor()));

        yearsModel.clear();
        dept.getYears().forEach(yearsModel::addElement);

        subjectsModel.clear();
        dept.getSubjects().forEach(subjectsModel::addElement);

        teachersModel.clear();
        frame.getInstitution().getTeachers().forEach(teachersModel::addElement);
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private JLabel infoLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        l.setForeground(MainFrame.TEXT_PRIMARY);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JList<String> styledList(DefaultListModel<String> model) {
        JList<String> list = new JList<>(model);
        list.setBackground(MainFrame.BG_DARK);
        list.setForeground(MainFrame.TEXT_PRIMARY);
        list.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        list.setSelectionBackground(new Color(35, 55, 90));
        list.setSelectionForeground(MainFrame.ACCENT);
        return list;
    }
}

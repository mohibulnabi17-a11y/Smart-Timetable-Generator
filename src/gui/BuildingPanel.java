package gui;

import models.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class BuildingPanel extends JPanel implements MainFrame.Refreshable {
    private MainFrame frame;
    private JList<String> buildingList;
    private DefaultListModel<String> buildingModel;
    private JList<String> floorList;
    private DefaultListModel<String> floorModel;
    private JTable roomTable;
    private DefaultTableModel roomTableModel;
    private JLabel selectedBuildingLabel;
    private JLabel selectedFloorLabel;
    private JLabel statusInfoLabel;

    private String currentBuilding = null;
    private int currentFloor = -1;

    public BuildingPanel(MainFrame frame) {
        this.frame = frame;
        setBackground(MainFrame.BG_DARK);
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        buildUI();
    }

    private void buildUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(MainFrame.BG_DARK);

        JLabel title = new JLabel("🏢  Building Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(MainFrame.TEXT_PRIMARY);

        statusInfoLabel = new JLabel("Select a building to manage floors and rooms");
        statusInfoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        statusInfoLabel.setForeground(MainFrame.TEXT_SECONDARY);

        header.add(title, BorderLayout.WEST);
        header.add(statusInfoLabel, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Three-column layout
        JPanel contentPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        contentPanel.setBackground(MainFrame.BG_DARK);

        contentPanel.add(createBuildingColumn());
        contentPanel.add(createFloorColumn());
        contentPanel.add(createRoomColumn());

        add(contentPanel, BorderLayout.CENTER);
    }

    // ─── Column 1: Buildings ─────────────────────────────────────────────────

    private JPanel createBuildingColumn() {
        JPanel panel = createCard("🏢 Buildings");

        buildingModel = new DefaultListModel<>();
        buildingList = createStyledList(buildingModel);

        buildingList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && buildingList.getSelectedValue() != null) {
                currentBuilding = buildingList.getSelectedValue().split(" \\(")[0];
                currentFloor = -1;
                refreshFloors();
                clearRooms();
                updateStatusInfo();
            }
        });

        JScrollPane scroll = styledScroll(buildingList);

        JPanel btnPanel = new JPanel(new GridLayout(1, 3, 5, 0));
        btnPanel.setBackground(MainFrame.BG_CARD);
        JButton addBtn = MainFrame.createStyledButton("+ Add", MainFrame.SUCCESS, MainFrame.BG_CARD);
        JButton editBtn = MainFrame.createStyledButton("✏ Edit", MainFrame.ACCENT, MainFrame.BG_CARD);
        JButton delBtn = MainFrame.createStyledButton("🗑 Del", MainFrame.DANGER, MainFrame.BG_CARD);

        addBtn.addActionListener(e -> addBuilding());
        editBtn.addActionListener(e -> editBuilding());
        delBtn.addActionListener(e -> deleteBuilding());

        btnPanel.add(addBtn);
        btnPanel.add(editBtn);
        btnPanel.add(delBtn);

        selectedBuildingLabel = new JLabel("No building selected");
        selectedBuildingLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        selectedBuildingLabel.setForeground(MainFrame.TEXT_SECONDARY);

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return wrapWithLabel(panel, selectedBuildingLabel);
    }

    // ─── Column 2: Floors ────────────────────────────────────────────────────

    private JPanel createFloorColumn() {
        JPanel panel = createCard("🏗 Floors");

        floorModel = new DefaultListModel<>();
        floorList = createStyledList(floorModel);

        floorList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && floorList.getSelectedValue() != null) {
                String sel = floorList.getSelectedValue();
                try {
                    currentFloor = Integer.parseInt(sel.split("Floor ")[1].split(" ")[0]);
                    refreshRooms();
                    updateStatusInfo();
                } catch (Exception ex) { /* ignore */ }
            }
        });

        JScrollPane scroll = styledScroll(floorList);

        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 5, 0));
        btnPanel.setBackground(MainFrame.BG_CARD);
        JButton addRoomBtn = MainFrame.createStyledButton("+ Rooms", MainFrame.SUCCESS, MainFrame.BG_CARD);
        JButton assignBtn = MainFrame.createStyledButton("🏛 Assign", MainFrame.ACCENT, MainFrame.BG_CARD);

        addRoomBtn.addActionListener(e -> addRoomsToFloor());
        assignBtn.addActionListener(e -> assignFloorToDept());

        btnPanel.add(addRoomBtn);
        btnPanel.add(assignBtn);

        selectedFloorLabel = new JLabel("No floor selected");
        selectedFloorLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        selectedFloorLabel.setForeground(MainFrame.TEXT_SECONDARY);

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return wrapWithLabel(panel, selectedFloorLabel);
    }

    // ─── Column 3: Rooms ─────────────────────────────────────────────────────

    private JPanel createRoomColumn() {
        JPanel panel = createCard("🚪 Rooms");

        String[] columns = {"Room No.", "Type", "Year", "Section", "Status"};
        roomTableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        roomTable = new JTable(roomTableModel);
        styleTable(roomTable);

        JScrollPane scroll = styledScroll(roomTable);

        JPanel btnPanel = new JPanel(new GridLayout(1, 3, 5, 0));
        btnPanel.setBackground(MainFrame.BG_CARD);
        JButton addBtn = MainFrame.createStyledButton("+ Add", MainFrame.SUCCESS, MainFrame.BG_CARD);
        JButton editBtn = MainFrame.createStyledButton("✏ Edit", MainFrame.ACCENT, MainFrame.BG_CARD);
        JButton delBtn = MainFrame.createStyledButton("🗑 Del", MainFrame.DANGER, MainFrame.BG_CARD);

        addBtn.addActionListener(e -> addRoom());
        editBtn.addActionListener(e -> editRoom());
        delBtn.addActionListener(e -> deleteRoom());

        btnPanel.add(addBtn);
        btnPanel.add(editBtn);
        btnPanel.add(delBtn);

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    // ─── Actions ─────────────────────────────────────────────────────────────

    private void addBuilding() {
        JTextField nameField = new JTextField();
        JTextField floorsField = new JTextField("3");
        Object[] msg = {"Building Name:", nameField, "Number of Floors:", floorsField};
        int res = JOptionPane.showConfirmDialog(frame, msg, "Add Building", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            try {
                int floors = Integer.parseInt(floorsField.getText().trim());
                if (name.isEmpty() || floors <= 0) throw new Exception();
                if (frame.getInstitution().getBuilding(name) != null) {
                    JOptionPane.showMessageDialog(frame, "Building already exists!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                frame.getInstitution().addBuilding(new Building(name, floors));
                frame.saveData();
                refresh();
                frame.setStatus("✅ Building '" + name + "' added with " + floors + " floors");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Invalid input!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void editBuilding() {
        if (currentBuilding == null) { showSelectWarning("building"); return; }
        Building b = frame.getInstitution().getBuilding(currentBuilding);
        JTextField nameField = new JTextField(b.getBuildingName());
        Object[] msg = {"New Building Name:", nameField};
        int res = JOptionPane.showConfirmDialog(frame, msg, "Edit Building", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            if (!name.isEmpty()) {
                b.setBuildingName(name);
                currentBuilding = name;
                frame.saveData();
                refresh();
            }
        }
    }

    private void deleteBuilding() {
        if (currentBuilding == null) { showSelectWarning("building"); return; }
        int res = JOptionPane.showConfirmDialog(frame,
            "Delete building '" + currentBuilding + "' and all its floors/rooms?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (res == JOptionPane.YES_OPTION) {
            frame.getInstitution().removeBuilding(currentBuilding);
            currentBuilding = null;
            currentFloor = -1;
            frame.saveData();
            refresh();
        }
    }

    private void addRoomsToFloor() {
        if (currentBuilding == null || currentFloor == -1) { showSelectWarning("floor"); return; }
        Floor floor = frame.getInstitution().getBuilding(currentBuilding).getFloor(currentFloor);

        JTextField countField = new JTextField("5");
        JTextField prefixField = new JTextField(currentBuilding.substring(0, 1) + currentFloor);
        JCheckBox teacherRoomCheck = new JCheckBox("Include Teacher's Room?");
        teacherRoomCheck.setForeground(MainFrame.TEXT_PRIMARY);
        teacherRoomCheck.setBackground(MainFrame.BG_DARK);
        JTextField teacherRoomField = new JTextField(prefixField.getText() + "-T");

        Object[] msg = {
            "Number of Class Rooms:", countField,
            "Room Number Prefix:", prefixField,
            teacherRoomCheck, "Teacher Room Number:", teacherRoomField
        };

        int res = JOptionPane.showConfirmDialog(frame, msg, "Add Rooms to Floor " + currentFloor, JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                int count = Integer.parseInt(countField.getText().trim());
                String prefix = prefixField.getText().trim();
                for (int i = 1; i <= count; i++) {
                    String roomNo = prefix + "-" + String.format("%02d", i);
                    if (floor.getRoom(roomNo) == null)
                        floor.addRoom(new Room(roomNo, "CLASS"));
                }
                if (teacherRoomCheck.isSelected()) {
                    String tRoom = teacherRoomField.getText().trim();
                    if (floor.getRoom(tRoom) == null)
                        floor.addRoom(new Room(tRoom, "TEACHER"));
                }
                frame.saveData();
                refreshRooms();
                refreshFloors();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Invalid input!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void assignFloorToDept() {
        if (currentBuilding == null || currentFloor == -1) { showSelectWarning("floor"); return; }
        Floor floor = frame.getInstitution().getBuilding(currentBuilding).getFloor(currentFloor);

        List<Department> depts = frame.getInstitution().getDepartments();
        if (depts.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "No departments yet. Add departments first!", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String[] deptNames = depts.stream().map(Department::getDepartmentName).toArray(String[]::new);
        JComboBox<String> deptBox = new JComboBox<>(deptNames);
        if (!floor.getAssignedDepartment().isEmpty())
            deptBox.setSelectedItem(floor.getAssignedDepartment());

        String[] years = {"1st Year", "2nd Year", "3rd Year", "4th Year", "All Years"};
        JComboBox<String> yearBox = new JComboBox<>(years);
        if (!floor.getAssignedYear().isEmpty())
            yearBox.setSelectedItem(floor.getAssignedYear());

        Object[] msg = {"Assign Department:", deptBox, "Assign Year:", yearBox};
        int res = JOptionPane.showConfirmDialog(frame, msg, "Assign Floor to Department", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            floor.setAssignedDepartment((String) deptBox.getSelectedItem());
            floor.setAssignedYear((String) yearBox.getSelectedItem());
            frame.saveData();
            refreshFloors();
            frame.setStatus("✅ Floor " + currentFloor + " assigned to " + deptBox.getSelectedItem());
        }
    }

    private void addRoom() {
        if (currentBuilding == null || currentFloor == -1) { showSelectWarning("floor"); return; }
        Floor floor = frame.getInstitution().getBuilding(currentBuilding).getFloor(currentFloor);

        JTextField roomNoField = new JTextField();
        String[] types = {"CLASS", "TEACHER"};
        JComboBox<String> typeBox = new JComboBox<>(types);

        Object[] msg = {"Room Number:", roomNoField, "Room Type:", typeBox};
        int res = JOptionPane.showConfirmDialog(frame, msg, "Add Room", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            String roomNo = roomNoField.getText().trim();
            if (roomNo.isEmpty()) return;
            if (floor.getRoom(roomNo) != null) {
                JOptionPane.showMessageDialog(frame, "Room already exists!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            floor.addRoom(new Room(roomNo, (String) typeBox.getSelectedItem()));
            frame.saveData();
            refreshRooms();
            refreshFloors();
        }
    }

    private void editRoom() {
        int row = roomTable.getSelectedRow();
        if (row == -1 || currentBuilding == null || currentFloor == -1) { showSelectWarning("room"); return; }
        Floor floor = frame.getInstitution().getBuilding(currentBuilding).getFloor(currentFloor);
        String roomNo = (String) roomTableModel.getValueAt(row, 0);
        Room room = floor.getRoom(roomNo);

        String[] years = {"", "1st Year", "2nd Year", "3rd Year", "4th Year"};
        JComboBox<String> yearBox = new JComboBox<>(years);
        yearBox.setSelectedItem(room.getAssignedYear());

        JTextField sectionField = new JTextField(room.getAssignedSection());
        JTextField newRoomNo = new JTextField(room.getRoomNumber());
        String[] types = {"CLASS", "TEACHER"};
        JComboBox<String> typeBox = new JComboBox<>(types);
        typeBox.setSelectedItem(room.getRoomType());

        Object[] msg = {"Room Number:", newRoomNo, "Type:", typeBox, "Assign Year:", yearBox, "Section:", sectionField};
        int res = JOptionPane.showConfirmDialog(frame, msg, "Edit Room: " + roomNo, JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            room.setRoomNumber(newRoomNo.getText().trim());
            room.setRoomType((String) typeBox.getSelectedItem());
            room.setAssignedYear((String) yearBox.getSelectedItem());
            room.setAssignedSection(sectionField.getText().trim());
            room.setOccupied(!room.getAssignedYear().isEmpty());
            frame.saveData();
            refreshRooms();
            refreshFloors();
        }
    }

    private void deleteRoom() {
        int row = roomTable.getSelectedRow();
        if (row == -1 || currentBuilding == null || currentFloor == -1) { showSelectWarning("room"); return; }
        Floor floor = frame.getInstitution().getBuilding(currentBuilding).getFloor(currentFloor);
        String roomNo = (String) roomTableModel.getValueAt(row, 0);
        int res = JOptionPane.showConfirmDialog(frame, "Delete room " + roomNo + "?",
            "Confirm", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (res == JOptionPane.YES_OPTION) {
            floor.removeRoom(roomNo);
            frame.saveData();
            refreshRooms();
            refreshFloors();
        }
    }

    // ─── Refresh helpers ──────────────────────────────────────────────────────

    @Override
    public void refresh() {
        refreshBuildings();
        refreshFloors();
        refreshRooms();
    }

    private void refreshBuildings() {
        buildingModel.clear();
        for (Building b : frame.getInstitution().getBuildings()) {
            buildingModel.addElement(b.getBuildingName() + " (" + b.getTotalFloors() + " floors)");
        }
    }

    private void refreshFloors() {
        floorModel.clear();
        if (currentBuilding == null) return;
        Building b = frame.getInstitution().getBuilding(currentBuilding);
        if (b == null) return;
        for (Floor f : b.getFloors()) {
            String dept = f.getAssignedDepartment().isEmpty() ? "" : " [" + f.getAssignedDepartment() + " - " + f.getAssignedYear() + "]";
            floorModel.addElement("Floor " + f.getFloorNumber() + " (" + f.getTotalRooms() + " rooms)" + dept);
        }
        selectedBuildingLabel.setText("Building: " + currentBuilding);
    }

    private void refreshRooms() {
        roomTableModel.setRowCount(0);
        if (currentBuilding == null || currentFloor == -1) return;
        Building b = frame.getInstitution().getBuilding(currentBuilding);
        if (b == null) return;
        Floor floor = b.getFloor(currentFloor);
        if (floor == null) return;
        for (Room r : floor.getRooms()) {
            roomTableModel.addRow(new Object[]{
                r.getRoomNumber(), r.getRoomType(),
                r.getAssignedYear(), r.getAssignedSection(),
                r.isOccupied() ? "Occupied" : "Available"
            });
        }
        selectedFloorLabel.setText("Floor: " + currentFloor + " | Rooms: " + floor.getTotalRooms() + " | Available: " + floor.getAvailableRooms());
    }

    private void clearRooms() {
        roomTableModel.setRowCount(0);
    }

    private void updateStatusInfo() {
        if (currentBuilding != null && currentFloor != -1) {
            Building b = frame.getInstitution().getBuilding(currentBuilding);
            Floor f = b.getFloor(currentFloor);
            statusInfoLabel.setText("Building: " + currentBuilding + "  |  Floor " + currentFloor
                + "  |  Rooms: " + f.getTotalRooms() + "  |  Available: " + f.getAvailableRooms());
        }
    }

    // ─── UI helpers ───────────────────────────────────────────────────────────

    private JPanel createCard(String title) {
        JPanel card = new JPanel(new BorderLayout(8, 8));
        card.setBackground(MainFrame.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainFrame.BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(MainFrame.ACCENT);
        titleLabel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, MainFrame.BORDER_COLOR));
        card.add(titleLabel, BorderLayout.NORTH);

        return card;
    }

    private JPanel wrapWithLabel(JPanel panel, JLabel label) {
        JPanel wrap = new JPanel(new BorderLayout(0, 5));
        wrap.setBackground(MainFrame.BG_DARK);
        wrap.add(panel, BorderLayout.CENTER);
        wrap.add(label, BorderLayout.SOUTH);
        return wrap;
    }

    private JList<String> createStyledList(DefaultListModel<String> model) {
        JList<String> list = new JList<>(model);
        list.setBackground(MainFrame.BG_DARK);
        list.setForeground(MainFrame.TEXT_PRIMARY);
        list.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        list.setSelectionBackground(new Color(35, 55, 90));
        list.setSelectionForeground(MainFrame.ACCENT);
        list.setCellRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean sel, boolean focus) {
                super.getListCellRendererComponent(l, v, i, sel, focus);
                setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                return this;
            }
        });
        return list;
    }

    private JScrollPane styledScroll(Component c) {
        JScrollPane scroll = new JScrollPane(c);
        scroll.setBackground(MainFrame.BG_DARK);
        scroll.getViewport().setBackground(MainFrame.BG_DARK);
        scroll.setBorder(BorderFactory.createLineBorder(MainFrame.BORDER_COLOR));
        return scroll;
    }

    private void styleTable(JTable table) {

        table.setBackground(MainFrame.BG_DARK);
        table.setForeground(MainFrame.TEXT_PRIMARY);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(28);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 2));

        table.setSelectionBackground(new Color(35, 55, 90));
        table.setSelectionForeground(MainFrame.ACCENT);

        JTableHeader header = table.getTableHeader();
        header.setBackground(MainFrame.BG_CARD);
        header.setForeground(MainFrame.ACCENT);
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));

        // Status column color
        table.getColumnModel().getColumn(4)
                .setCellRenderer(new DefaultTableCellRenderer() {

                    @Override
                    public Component getTableCellRendererComponent(
                            JTable t,
                            Object value,
                            boolean selected,
                            boolean focused,
                            int row,
                            int column) {

                        super.getTableCellRendererComponent(
                                t, value, selected, focused, row, column);

                        setHorizontalAlignment(SwingConstants.CENTER);

                        if (!selected) {

                            String status = value == null ? "" : value.toString();

                            if (status.equalsIgnoreCase("Available")) {
                                setForeground(MainFrame.SUCCESS);
                            } else if (status.equalsIgnoreCase("Occupied")) {
                                setForeground(MainFrame.DANGER);
                            } else {
                                setForeground(MainFrame.TEXT_SECONDARY);
                            }

                            setBackground(MainFrame.BG_DARK);
                        }

                        return this;
                    }
                });

        // Center all columns
        DefaultTableCellRenderer center =
                new DefaultTableCellRenderer();

        center.setHorizontalAlignment(SwingConstants.CENTER);

        for (int i = 0; i < table.getColumnCount(); i++) {

            if (i != 4) {
                table.getColumnModel()
                        .getColumn(i)
                        .setCellRenderer(center);
            }
        }
    }

    private void showSelectWarning(String item) {
        JOptionPane.showMessageDialog(
                frame,
                "Please select a " + item + " first!",
                "Selection Required",
                JOptionPane.WARNING_MESSAGE
        );
    }

}

package gui;

import models.*;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class DashboardPanel extends JPanel implements MainFrame.Refreshable {
    private MainFrame frame;
    private JPanel statsPanel;

    public DashboardPanel(MainFrame frame) {
        this.frame = frame;
        setBackground(MainFrame.BG_DARK);
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        buildUI();
    }

    private void buildUI() {
        // Title
        JLabel title = new JLabel("Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(MainFrame.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Overview of " + frame.getInstitution().getName());
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(MainFrame.TEXT_SECONDARY);

        JPanel headerPanel = new JPanel(new GridLayout(2, 1));
        headerPanel.setBackground(MainFrame.BG_DARK);
        headerPanel.add(title);
        headerPanel.add(subtitle);

        add(headerPanel, BorderLayout.NORTH);

        // Stats grid
        statsPanel = new JPanel(new GridLayout(2, 3, 15, 15));
        statsPanel.setBackground(MainFrame.BG_DARK);
        add(statsPanel, BorderLayout.CENTER);

        // Quick actions
        JPanel actionsPanel = createQuickActions();
        add(actionsPanel, BorderLayout.SOUTH);

        refresh();
    }

    @Override
    public void refresh() {
        if (statsPanel == null) return;
        statsPanel.removeAll();

        Institution inst = frame.getInstitution();

        statsPanel.add(createStatCard("🏢", "Buildings", String.valueOf(inst.getTotalBuildings()), MainFrame.ACCENT));
        statsPanel.add(createStatCard("🏛", "Departments", String.valueOf(inst.getTotalDepartments()), MainFrame.ACCENT2));
        statsPanel.add(createStatCard("🚪", "Total Rooms", String.valueOf(inst.getTotalRooms()), MainFrame.SUCCESS));
        statsPanel.add(createStatCard("✅", "Available Rooms", String.valueOf(inst.getTotalAvailableRooms()), MainFrame.SUCCESS));
        statsPanel.add(createStatCard("📋", "Timetables", String.valueOf(inst.getTimetables().size()), MainFrame.WARNING));
        statsPanel.add(createStatCard("👨‍🏫", "Teachers", String.valueOf(inst.getTeachers().size()), MainFrame.DANGER));

        statsPanel.revalidate();
        statsPanel.repaint();
    }

    private JPanel createStatCard(String icon, String label, String value, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(MainFrame.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accentColor.darker(), 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel iconLabel = new JLabel(icon + "  " + label);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        iconLabel.setForeground(MainFrame.TEXT_SECONDARY);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        valueLabel.setForeground(accentColor);

        card.add(iconLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private JPanel createQuickActions() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panel.setBackground(MainFrame.BG_DARK);

        JLabel label = new JLabel("Quick Actions:  ");
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(MainFrame.TEXT_SECONDARY);
        panel.add(label);

        JButton addBuildingBtn = MainFrame.createStyledButton("➕ Add Building", MainFrame.ACCENT, MainFrame.BG_DARK);
        addBuildingBtn.addActionListener(e -> frame.showPanel("BUILDINGS"));
        panel.add(addBuildingBtn);

        JButton addDeptBtn = MainFrame.createStyledButton("➕ Add Department", MainFrame.ACCENT2, MainFrame.BG_DARK);
        addDeptBtn.addActionListener(e -> frame.showPanel("DEPARTMENTS"));
        panel.add(addDeptBtn);

        JButton timetableBtn = MainFrame.createStyledButton("📅 Manage Timetable", MainFrame.WARNING, MainFrame.BG_DARK);
        timetableBtn.addActionListener(e -> frame.showPanel("TIMETABLE"));
        panel.add(timetableBtn);

        return panel;
    }
}

package models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Department implements Serializable {
    private String departmentName;
    private String assignedBuilding;
    private int assignedFloor; // -1 means whole building
    private List<String> years; // e.g., ["1st Year", "2nd Year"]
    private List<String> subjects;

    public Department(String departmentName) {
        this.departmentName = departmentName;
        this.assignedBuilding = "";
        this.assignedFloor = -1;
        this.years = new ArrayList<>();
        this.subjects = new ArrayList<>();
    }

    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

    public String getAssignedBuilding() { return assignedBuilding; }
    public void setAssignedBuilding(String assignedBuilding) { this.assignedBuilding = assignedBuilding; }

    public int getAssignedFloor() { return assignedFloor; }
    public void setAssignedFloor(int assignedFloor) { this.assignedFloor = assignedFloor; }

    public List<String> getYears() { return years; }
    public void addYear(String year) { if (!years.contains(year)) years.add(year); }
    public void removeYear(String year) { years.remove(year); }

    public List<String> getSubjects() { return subjects; }
    public void addSubject(String subject) { if (!subjects.contains(subject)) subjects.add(subject); }
    public void removeSubject(String subject) { subjects.remove(subject); }

    @Override
    public String toString() {
        return departmentName + (assignedBuilding.isEmpty() ? "" : " -> " + assignedBuilding);
    }
}

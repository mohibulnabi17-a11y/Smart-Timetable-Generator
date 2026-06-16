package models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Institution implements Serializable {
    private String name;
    private List<Building> buildings;
    private List<Department> departments;
    private List<Timetable> timetables;
    private List<String> teachers;

    public Institution(String name) {
        this.name = name;
        this.buildings = new ArrayList<>();
        this.departments = new ArrayList<>();
        this.timetables = new ArrayList<>();
        this.teachers = new ArrayList<>();
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    // Buildings
    public List<Building> getBuildings() { return buildings; }
    public void addBuilding(Building building) { buildings.add(building); }
    public Building getBuilding(String name) {
        return buildings.stream().filter(b -> b.getBuildingName().equals(name)).findFirst().orElse(null);
    }
    public void removeBuilding(String name) {
        buildings.removeIf(b -> b.getBuildingName().equals(name));
    }

    // Departments
    public List<Department> getDepartments() { return departments; }
    public void addDepartment(Department dept) { departments.add(dept); }
    public Department getDepartment(String name) {
        return departments.stream().filter(d -> d.getDepartmentName().equals(name)).findFirst().orElse(null);
    }
    public void removeDepartment(String name) {
        departments.removeIf(d -> d.getDepartmentName().equals(name));
    }

    // Timetables
    public List<Timetable> getTimetables() { return timetables; }
    public void addTimetable(Timetable tt) { timetables.add(tt); }
    public Timetable getTimetable(String dept, String year, String section) {
        return timetables.stream()
                .filter(t -> t.getDepartment().equals(dept) && t.getYear().equals(year) && t.getSection().equals(section))
                .findFirst().orElse(null);
    }

    // Teachers
    public List<String> getTeachers() { return teachers; }
    public void addTeacher(String teacher) { if (!teachers.contains(teacher)) teachers.add(teacher); }
    public void removeTeacher(String teacher) { teachers.remove(teacher); }

    // Stats
    public int getTotalBuildings() { return buildings.size(); }
    public int getTotalDepartments() { return departments.size(); }
    public int getTotalRooms() { return buildings.stream().mapToInt(Building::getTotalRooms).sum(); }
    public long getTotalAvailableRooms() { return buildings.stream().mapToLong(Building::getAvailableRooms).sum(); }
}

package models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Building implements Serializable {

    private String buildingName;
    private int totalFloors;
    private List<Floor> floors;

    public Building(String buildingName, int totalFloors) {
        this.buildingName = buildingName;
        this.totalFloors = totalFloors;
        this.floors = new ArrayList<>();

        for (int i = 1; i <= totalFloors; i++) {
            floors.add(new Floor(i));
        }
    }

    public String getBuildingName() {
        return buildingName;
    }

    public void setBuildingName(String buildingName) {
        this.buildingName = buildingName;
    }

    public int getTotalFloors() {
        return totalFloors;
    }

    public List<Floor> getFloors() {
        return floors;
    }

    public Floor getFloor(int floorNumber) {
        return floors.stream()
                .filter(f -> f.getFloorNumber() == floorNumber)
                .findFirst()
                .orElse(null);
    }

    public void addFloor() {
        totalFloors++;
        floors.add(new Floor(totalFloors));
    }

    public int getTotalRooms() {
        return floors.stream()
                .mapToInt(Floor::getTotalRooms)
                .sum();
    }

    public long getAvailableRooms() {
        return floors.stream()
                .mapToLong(Floor::getAvailableRooms)
                .sum();
    }

    @Override
    public String toString() {
        return buildingName +
                " (" +
                totalFloors +
                " floors, " +
                getTotalRooms() +
                " rooms)";
    }
}
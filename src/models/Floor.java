package models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Floor implements Serializable {
    private int floorNumber;
    private List<Room> rooms;
    private String assignedDepartment;
    private String assignedYear;

    public Floor(int floorNumber) {
        this.floorNumber = floorNumber;
        this.rooms = new ArrayList<>();
        this.assignedDepartment = "";
        this.assignedYear = "";
    }

    public int getFloorNumber() { return floorNumber; }
    public void setFloorNumber(int floorNumber) { this.floorNumber = floorNumber; }

    public List<Room> getRooms() { return rooms; }
    public void addRoom(Room room) { rooms.add(room); }
    public void removeRoom(String roomNumber) {
        rooms.removeIf(r -> r.getRoomNumber().equals(roomNumber));
    }

    public Room getRoom(String roomNumber) {
        return rooms.stream().filter(r -> r.getRoomNumber().equals(roomNumber)).findFirst().orElse(null);
    }

    public String getAssignedDepartment() { return assignedDepartment; }
    public void setAssignedDepartment(String assignedDepartment) { this.assignedDepartment = assignedDepartment; }

    public String getAssignedYear() { return assignedYear; }
    public void setAssignedYear(String assignedYear) { this.assignedYear = assignedYear; }

    public int getTotalRooms() { return rooms.size(); }

    public long getAvailableRooms() {
        return rooms.stream().filter(r -> !r.isOccupied()).count();
    }

    @Override
    public String toString() {
        return "Floor " + floorNumber + " (" + rooms.size() + " rooms)";
    }
}

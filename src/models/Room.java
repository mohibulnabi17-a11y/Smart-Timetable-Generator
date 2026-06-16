package models;

import java.io.Serializable;

public class Room implements Serializable {
    private String roomNumber;
    private String roomType; // "CLASS" or "TEACHER"
    private String assignedYear; // e.g., "1st Year", "2nd Year"
    private String assignedSection;
    private boolean isOccupied;

    public Room(String roomNumber, String roomType) {
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.assignedYear = "";
        this.assignedSection = "";
        this.isOccupied = false;
    }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }

    public String getAssignedYear() { return assignedYear; }
    public void setAssignedYear(String assignedYear) { this.assignedYear = assignedYear; }

    public String getAssignedSection() { return assignedSection; }
    public void setAssignedSection(String assignedSection) { this.assignedSection = assignedSection; }

    public boolean isOccupied() { return isOccupied; }
    public void setOccupied(boolean occupied) { isOccupied = occupied; }

    @Override
    public String toString() {
        return roomNumber + " [" + roomType + "]" + (isOccupied ? " - " + assignedYear : " - Available");
    }
}

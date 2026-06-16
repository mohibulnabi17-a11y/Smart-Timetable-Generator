package models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Timetable implements Serializable {
    private String department;
    private String year;
    private String section;
    private List<TimetableEntry> entries;

    public Timetable(String department, String year, String section) {
        this.department = department;
        this.year = year;
        this.section = section;
        this.entries = new ArrayList<>();
    }

    public String getDepartment() { return department; }
    public String getYear() { return year; }
    public String getSection() { return section; }
    public List<TimetableEntry> getEntries() { return entries; }

    public void addEntry(TimetableEntry entry) { entries.add(entry); }
    public void removeEntry(TimetableEntry entry) { entries.remove(entry); }

    public boolean hasConflict(String day, String timeSlot) {
        return entries.stream().anyMatch(e -> e.getDay().equals(day) && e.getTimeSlot().equals(timeSlot));
    }

    @Override
    public String toString() {
        return department + " - " + year + " (" + section + ")";
    }

    // Inner class
    public static class TimetableEntry implements Serializable {
        private String day;
        private String timeSlot;
        private String subject;
        private String teacher;
        private String roomNumber;
        private String building;

        public TimetableEntry(String day, String timeSlot, String subject, String teacher, String roomNumber, String building) {
            this.day = day;
            this.timeSlot = timeSlot;
            this.subject = subject;
            this.teacher = teacher;
            this.roomNumber = roomNumber;
            this.building = building;
        }

        public String getDay() { return day; }
        public void setDay(String day) { this.day = day; }

        public String getTimeSlot() { return timeSlot; }
        public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }

        public String getSubject() { return subject; }
        public void setSubject(String subject) { this.subject = subject; }

        public String getTeacher() { return teacher; }
        public void setTeacher(String teacher) { this.teacher = teacher; }

        public String getRoomNumber() { return roomNumber; }
        public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

        public String getBuilding() { return building; }
        public void setBuilding(String building) { this.building = building; }

        @Override
        public String toString() {
            return day + " | " + timeSlot + " | " + subject + " | " + teacher + " | Room: " + roomNumber;
        }
    }
}

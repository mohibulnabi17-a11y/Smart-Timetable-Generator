package filehandling;

import models.*;

import java.io.*;
import java.nio.file.*;
import java.util.List;

public class CSVHandler {
    private static final String DATA_DIR = "data/";

    public static void exportTimetableToCSV(Timetable timetable) {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
            String filename = DATA_DIR + "timetable_" + timetable.getDepartment().replaceAll("\\s+", "_")
                    + "_" + timetable.getYear().replaceAll("\\s+", "_")
                    + "_" + timetable.getSection() + ".csv";

            StringBuilder sb = new StringBuilder();
            sb.append("Department,Year,Section,Day,Time Slot,Subject,Teacher,Room,Building\n");

            for (Timetable.TimetableEntry e : timetable.getEntries()) {
                sb.append(timetable.getDepartment()).append(",")
                  .append(timetable.getYear()).append(",")
                  .append(timetable.getSection()).append(",")
                  .append(e.getDay()).append(",")
                  .append(e.getTimeSlot()).append(",")
                  .append(e.getSubject()).append(",")
                  .append(e.getTeacher()).append(",")
                  .append(e.getRoomNumber()).append(",")
                  .append(e.getBuilding()).append("\n");
            }

            Files.write(Paths.get(filename), sb.toString().getBytes());
            System.out.println("CSV exported: " + filename);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void exportBuildingReport(Institution institution) {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
            String filename = DATA_DIR + "building_report.csv";
            StringBuilder sb = new StringBuilder();
            sb.append("Building,Floor,Room Number,Room Type,Assigned Year,Assigned Section,Status\n");

            for (Building b : institution.getBuildings()) {
                for (Floor f : b.getFloors()) {
                    for (Room r : f.getRooms()) {
                        sb.append(b.getBuildingName()).append(",")
                          .append("Floor " + f.getFloorNumber()).append(",")
                          .append(r.getRoomNumber()).append(",")
                          .append(r.getRoomType()).append(",")
                          .append(r.getAssignedYear()).append(",")
                          .append(r.getAssignedSection()).append(",")
                          .append(r.isOccupied() ? "Occupied" : "Available").append("\n");
                    }
                }
            }

            Files.write(Paths.get(filename), sb.toString().getBytes());
            System.out.println("Building report exported: " + filename);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void exportAllTimetables(Institution institution) {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
            String filename = DATA_DIR + "all_timetables.csv";
            StringBuilder sb = new StringBuilder();
            sb.append("Department,Year,Section,Day,Time Slot,Subject,Teacher,Room,Building\n");

            for (Timetable tt : institution.getTimetables()) {
                for (Timetable.TimetableEntry e : tt.getEntries()) {
                    sb.append(tt.getDepartment()).append(",")
                      .append(tt.getYear()).append(",")
                      .append(tt.getSection()).append(",")
                      .append(e.getDay()).append(",")
                      .append(e.getTimeSlot()).append(",")
                      .append(e.getSubject()).append(",")
                      .append(e.getTeacher()).append(",")
                      .append(e.getRoomNumber()).append(",")
                      .append(e.getBuilding()).append("\n");
                }
            }

            Files.write(Paths.get(filename), sb.toString().getBytes());
            System.out.println("All timetables exported: " + filename);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

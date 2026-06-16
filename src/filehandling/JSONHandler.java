package filehandling;

import models.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Custom JSON handler - no external library needed.
 * Uses manual JSON serialization/deserialization.
 */
public class JSONHandler {
    private static final String DATA_DIR = "data/";
    private static final String JSON_FILE = DATA_DIR + "institution.json";

    // ─── SAVE ────────────────────────────────────────────────────────────────

    public static void saveToJSON(Institution institution) {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
            StringBuilder sb = new StringBuilder();
            sb.append("{\n");
            sb.append("  \"name\": ").append(jsonStr(institution.getName())).append(",\n");

            // Teachers
            sb.append("  \"teachers\": ").append(jsonStrArray(institution.getTeachers())).append(",\n");

            // Buildings
            sb.append("  \"buildings\": [\n");
            List<Building> buildings = institution.getBuildings();
            for (int bi = 0; bi < buildings.size(); bi++) {
                Building b = buildings.get(bi);
                sb.append("    {\n");
                sb.append("      \"name\": ").append(jsonStr(b.getBuildingName())).append(",\n");
                sb.append("      \"totalFloors\": ").append(b.getTotalFloors()).append(",\n");
                sb.append("      \"floors\": [\n");
                List<Floor> floors = b.getFloors();
                for (int fi = 0; fi < floors.size(); fi++) {
                    Floor f = floors.get(fi);
                    sb.append("        {\n");
                    sb.append("          \"floorNumber\": ").append(f.getFloorNumber()).append(",\n");
                    sb.append("          \"assignedDepartment\": ").append(jsonStr(f.getAssignedDepartment())).append(",\n");
                    sb.append("          \"assignedYear\": ").append(jsonStr(f.getAssignedYear())).append(",\n");
                    sb.append("          \"rooms\": [\n");
                    List<Room> rooms = f.getRooms();
                    for (int ri = 0; ri < rooms.size(); ri++) {
                        Room r = rooms.get(ri);
                        sb.append("            {\n");
                        sb.append("              \"roomNumber\": ").append(jsonStr(r.getRoomNumber())).append(",\n");
                        sb.append("              \"roomType\": ").append(jsonStr(r.getRoomType())).append(",\n");
                        sb.append("              \"assignedYear\": ").append(jsonStr(r.getAssignedYear())).append(",\n");
                        sb.append("              \"assignedSection\": ").append(jsonStr(r.getAssignedSection())).append(",\n");
                        sb.append("              \"isOccupied\": ").append(r.isOccupied()).append("\n");
                        sb.append("            }").append(ri < rooms.size()-1 ? "," : "").append("\n");
                    }
                    sb.append("          ]\n");
                    sb.append("        }").append(fi < floors.size()-1 ? "," : "").append("\n");
                }
                sb.append("      ]\n");
                sb.append("    }").append(bi < buildings.size()-1 ? "," : "").append("\n");
            }
            sb.append("  ],\n");

            // Departments
            sb.append("  \"departments\": [\n");
            List<Department> depts = institution.getDepartments();
            for (int di = 0; di < depts.size(); di++) {
                Department d = depts.get(di);
                sb.append("    {\n");
                sb.append("      \"name\": ").append(jsonStr(d.getDepartmentName())).append(",\n");
                sb.append("      \"assignedBuilding\": ").append(jsonStr(d.getAssignedBuilding())).append(",\n");
                sb.append("      \"assignedFloor\": ").append(d.getAssignedFloor()).append(",\n");
                sb.append("      \"years\": ").append(jsonStrArray(d.getYears())).append(",\n");
                sb.append("      \"subjects\": ").append(jsonStrArray(d.getSubjects())).append("\n");
                sb.append("    }").append(di < depts.size()-1 ? "," : "").append("\n");
            }
            sb.append("  ],\n");

            // Timetables
            sb.append("  \"timetables\": [\n");
            List<Timetable> tts = institution.getTimetables();
            for (int ti = 0; ti < tts.size(); ti++) {
                Timetable tt = tts.get(ti);
                sb.append("    {\n");
                sb.append("      \"department\": ").append(jsonStr(tt.getDepartment())).append(",\n");
                sb.append("      \"year\": ").append(jsonStr(tt.getYear())).append(",\n");
                sb.append("      \"section\": ").append(jsonStr(tt.getSection())).append(",\n");
                sb.append("      \"entries\": [\n");
                List<Timetable.TimetableEntry> entries = tt.getEntries();
                for (int ei = 0; ei < entries.size(); ei++) {
                    Timetable.TimetableEntry e = entries.get(ei);
                    sb.append("        {\n");
                    sb.append("          \"day\": ").append(jsonStr(e.getDay())).append(",\n");
                    sb.append("          \"timeSlot\": ").append(jsonStr(e.getTimeSlot())).append(",\n");
                    sb.append("          \"subject\": ").append(jsonStr(e.getSubject())).append(",\n");
                    sb.append("          \"teacher\": ").append(jsonStr(e.getTeacher())).append(",\n");
                    sb.append("          \"roomNumber\": ").append(jsonStr(e.getRoomNumber())).append(",\n");
                    sb.append("          \"building\": ").append(jsonStr(e.getBuilding())).append("\n");
                    sb.append("        }").append(ei < entries.size()-1 ? "," : "").append("\n");
                }
                sb.append("      ]\n");
                sb.append("    }").append(ti < tts.size()-1 ? "," : "").append("\n");
            }
            sb.append("  ]\n");
            sb.append("}\n");

            Files.write(Paths.get(JSON_FILE), sb.toString().getBytes());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ─── LOAD ────────────────────────────────────────────────────────────────

    public static Institution loadFromJSON() {
        try {
            if (!Files.exists(Paths.get(JSON_FILE))) return null;
            String content = new String(Files.readAllBytes(Paths.get(JSON_FILE)));
            SimpleJSON json = new SimpleJSON(content);

            Institution institution = new Institution(json.getString("name"));

            // Teachers
            for (String t : json.getStringArray("teachers")) institution.addTeacher(t);

            // Buildings
            for (SimpleJSON bj : json.getObjectArray("buildings")) {
                Building b = new Building(bj.getString("name"), bj.getInt("totalFloors"));
                b.getFloors().clear();
                for (SimpleJSON fj : bj.getObjectArray("floors")) {
                    Floor f = new Floor(fj.getInt("floorNumber"));
                    f.setAssignedDepartment(fj.getString("assignedDepartment"));
                    f.setAssignedYear(fj.getString("assignedYear"));
                    for (SimpleJSON rj : fj.getObjectArray("rooms")) {
                        Room r = new Room(rj.getString("roomNumber"), rj.getString("roomType"));
                        r.setAssignedYear(rj.getString("assignedYear"));
                        r.setAssignedSection(rj.getString("assignedSection"));
                        r.setOccupied(rj.getBool("isOccupied"));
                        f.addRoom(r);
                    }
                    b.getFloors().add(f);
                }
                institution.addBuilding(b);
            }

            // Departments
            for (SimpleJSON dj : json.getObjectArray("departments")) {
                Department d = new Department(dj.getString("name"));
                d.setAssignedBuilding(dj.getString("assignedBuilding"));
                d.setAssignedFloor(dj.getInt("assignedFloor"));
                for (String y : dj.getStringArray("years")) d.addYear(y);
                for (String s : dj.getStringArray("subjects")) d.addSubject(s);
                institution.addDepartment(d);
            }

            // Timetables
            for (SimpleJSON tj : json.getObjectArray("timetables")) {
                Timetable tt = new Timetable(tj.getString("department"), tj.getString("year"), tj.getString("section"));
                for (SimpleJSON ej : tj.getObjectArray("entries")) {
                    tt.addEntry(new Timetable.TimetableEntry(
                        ej.getString("day"), ej.getString("timeSlot"),
                        ej.getString("subject"), ej.getString("teacher"),
                        ej.getString("roomNumber"), ej.getString("building")));
                }
                institution.addTimetable(tt);
            }

            return institution;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private static String jsonStr(String s) {
        if (s == null) return "\"\"";
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    private static String jsonStrArray(List<String> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            sb.append(jsonStr(list.get(i)));
            if (i < list.size()-1) sb.append(", ");
        }
        sb.append("]");
        return sb.toString();
    }

    // ─── Minimal JSON parser ─────────────────────────────────────────────────

    static class SimpleJSON {
        private String raw;
        SimpleJSON(String raw) { this.raw = raw.trim(); }

        String getString(String key) {
            String pat = "\"" + key + "\"";
            int idx = raw.indexOf(pat);
            if (idx < 0) return "";
            int colon = raw.indexOf(":", idx + pat.length());
            int q1 = raw.indexOf("\"", colon + 1);
            int q2 = raw.indexOf("\"", q1 + 1);
            while (q2 > 0 && raw.charAt(q2 - 1) == '\\') q2 = raw.indexOf("\"", q2 + 1);
            if (q1 < 0 || q2 < 0) return "";
            return raw.substring(q1 + 1, q2).replace("\\\"", "\"").replace("\\\\", "\\");
        }

        int getInt(String key) {
            String pat = "\"" + key + "\"";
            int idx = raw.indexOf(pat);
            if (idx < 0) return 0;
            int colon = raw.indexOf(":", idx + pat.length());
            int start = colon + 1;
            while (start < raw.length() && Character.isWhitespace(raw.charAt(start))) start++;
            int end = start;
            if (end < raw.length() && raw.charAt(end) == '-') end++;
            while (end < raw.length() && Character.isDigit(raw.charAt(end))) end++;
            try { return Integer.parseInt(raw.substring(start, end).trim()); } catch (Exception e) { return 0; }
        }

        boolean getBool(String key) {
            String pat = "\"" + key + "\"";
            int idx = raw.indexOf(pat);
            if (idx < 0) return false;
            int colon = raw.indexOf(":", idx + pat.length());
            String rest = raw.substring(colon + 1).trim();
            return rest.startsWith("true");
        }

        List<String> getStringArray(String key) {
            List<String> result = new ArrayList<>();
            String pat = "\"" + key + "\"";
            int idx = raw.indexOf(pat);
            if (idx < 0) return result;
            int bracket = raw.indexOf("[", idx);
            int endBracket = raw.indexOf("]", bracket);
            if (bracket < 0 || endBracket < 0) return result;
            String arr = raw.substring(bracket + 1, endBracket);
            int pos = 0;
            while (pos < arr.length()) {
                int q1 = arr.indexOf("\"", pos);
                if (q1 < 0) break;
                int q2 = arr.indexOf("\"", q1 + 1);
                while (q2 > 0 && arr.charAt(q2 - 1) == '\\') q2 = arr.indexOf("\"", q2 + 1);
                if (q2 < 0) break;
                result.add(arr.substring(q1 + 1, q2));
                pos = q2 + 1;
            }
            return result;
        }

        List<SimpleJSON> getObjectArray(String key) {
            List<SimpleJSON> result = new ArrayList<>();
            String pat = "\"" + key + "\"";
            int idx = raw.indexOf(pat);
            if (idx < 0) return result;
            int bracket = raw.indexOf("[", idx);
            if (bracket < 0) return result;
            // Find matching ]
            int depth = 0;
            int endBracket = bracket;
            for (int i = bracket; i < raw.length(); i++) {
                char c = raw.charAt(i);
                if (c == '[') depth++;
                else if (c == ']') { depth--; if (depth == 0) { endBracket = i; break; } }
            }
            String arr = raw.substring(bracket + 1, endBracket).trim();
            // Split by top-level {  }
            int d2 = 0;
            int start = -1;
            for (int i = 0; i < arr.length(); i++) {
                char c = arr.charAt(i);
                if (c == '{') { if (d2 == 0) start = i; d2++; }
                else if (c == '}') { d2--; if (d2 == 0 && start >= 0) { result.add(new SimpleJSON(arr.substring(start, i + 1))); start = -1; } }
            }
            return result;
        }
    }
}

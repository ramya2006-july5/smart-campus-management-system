package smartcampus.util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import smartcampus.model.Student;

/**
 * Handles file I/O operations: CSV export for students and local activity audit logs.
 * Demonstrates Java File Handling with try-with-resources.
 */
public final class FileExportUtil {
    private static final String LOG_FILE = "campus_activity.log";
    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private FileExportUtil() {
    }

    public static void logActivity(String actor, String action) {
        String line = String.format("[%s] %s - %s", LocalDateTime.now().format(TS_FMT), actor, action);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(LOG_FILE, true))) {
            writer.write(line);
            writer.newLine();
        } catch (IOException ignored) {
            // Non-blocking audit log
        }
    }

    public static List<String> readRecentLogs(int maxLines) throws CampusException {
        File file = new File(LOG_FILE);
        List<String> lines = new ArrayList<>();
        if (!file.exists()) {
            return lines;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            throw new CampusException("Unable to read activity log file.", e);
        }
        int start = Math.max(0, lines.size() - maxLines);
        return new ArrayList<>(lines.subList(start, lines.size()));
    }

    public static void exportStudentsToCsv(List<Student> students, File targetFile) throws CampusException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(targetFile))) {
            writer.write("Student ID,Name,Department,Year,Email,Phone Number");
            writer.newLine();
            for (Student s : students) {
                writer.write(String.join(",",
                        escapeCsv(s.getStudentId()),
                        escapeCsv(s.getName()),
                        escapeCsv(s.getDepartment()),
                        String.valueOf(s.getYear()),
                        escapeCsv(s.getEmail()),
                        escapeCsv(s.getPhoneNumber())
                ));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new CampusException("Failed to export students CSV: " + e.getMessage(), e);
        }
    }

    private static String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        String escaped = value.replace("\"", "\"\"");
        if (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n")) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }
}

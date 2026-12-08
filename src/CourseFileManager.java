import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

/**
 * Reads and writes course and assignment records as comma-separated text.
 * A bad line is skipped and counted, and loading carries on with the next line.
 */
public class CourseFileManager {

    public String saveCourses(CollegeCourseSystem system, String path) {
        try (BufferedWriter out = new BufferedWriter(new FileWriter(path))) {
            out.write("# Courses: type,code,title,department,hours,capacity");
            out.newLine();
            for (Course c : system.getCourses()) {
                out.write(c.getCourseType().toUpperCase() + "," + c.getCourseCode() + "," + c.getTitle()
                        + "," + c.getDepartment() + "," + c.getWeeklyHours() + "," + c.getCapacity());
                out.newLine();
            }
            return "Saved " + system.getCourses().size() + " course(s) to " + path;
        } catch (IOException e) {
            return "Could not save courses: " + e.getMessage();
        }
    }

    public String saveAssignments(CollegeCourseSystem system, String path) {
        try (BufferedWriter out = new BufferedWriter(new FileWriter(path))) {
            out.write("# Assignments: employeeId,courseCode,hours,semester");
            out.newLine();
            for (TeachingAssignment a : system.getAssignments()) {
                out.write(a.getFaculty().getEmployeeId() + "," + a.getCourse().getCourseCode() + ","
                        + a.getWeeklyHours() + "," + a.getSemester());
                out.newLine();
            }
            return "Saved " + system.getAssignments().size() + " assignment(s) to " + path;
        } catch (IOException e) {
            return "Could not save assignments: " + e.getMessage();
        }
    }

    /** Loads courses; duplicates and malformed lines are skipped. */
    public String loadCourses(CollegeCourseSystem system, String path) {
        int loaded = 0;
        int skipped = 0;
        try (Scanner in = new Scanner(new File(path))) {
            while (in.hasNextLine()) {
                String line = in.nextLine().trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] f = line.split(",");
                try {
                    // To add a column (like room), accept both lengths here so older files still load
                    if (f.length != 6) {
                        throw new InvalidCourseException("wrong number of fields");
                    }
                    system.addCourse(f[0], f[1], f[2], f[3], f[4], f[5]);
                    loaded++;
                } catch (InvalidCourseException e) {
                    skipped++;
                }
            }
        } catch (FileNotFoundException e) {
            return "Course file not found (" + path + "), starting with no courses.";
        }
        return "Courses: loaded " + loaded + ", skipped " + skipped + " bad line(s).";
    }

    /** Loads assignments. Call this after loadCourses. */
    public String loadAssignments(CollegeCourseSystem system, String path) {
        int loaded = 0;
        int skipped = 0;
        try (Scanner in = new Scanner(new File(path))) {
            while (in.hasNextLine()) {
                String line = in.nextLine().trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] f = line.split(",");
                try {
                    if (f.length != 4) {
                        throw new InvalidTeachingAssignmentException("wrong number of fields");
                    }
                    system.assignFaculty(f[0], f[1], f[2], f[3]);
                    loaded++;
                } catch (InvalidTeachingAssignmentException e) {
                    skipped++;
                }
            }
        } catch (FileNotFoundException e) {
            return "Assignment file not found (" + path + "), starting with no assignments.";
        }
        return "Assignments: loaded " + loaded + ", skipped " + skipped + " bad line(s).";
    }
}

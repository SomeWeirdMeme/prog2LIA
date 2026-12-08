import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Reads and saves courses and assignments in comma separated files.
 * A bad line is skipped and the reason is shown with its line number.
 * Blank lines, # lines, the header row and extra columns are ignored.
 */
public class CourseFileManager {
    private static final int MAX_REASONS_SHOWN = 8;

    /** Saves all the courses to a CSV file. */
    public String saveCourses(CollegeCourseSystem system, String path) {
        try (BufferedWriter out = new BufferedWriter(new FileWriter(path))) {
            out.write("type,code,title,department,hours,capacity");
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

    /** Saves all the assignments to a CSV file. Only the employee ID is saved, not the whole employee. */
    public String saveAssignments(CollegeCourseSystem system, String path) {
        try (BufferedWriter out = new BufferedWriter(new FileWriter(path))) {
            out.write("employeeId,courseCode,hours,semester");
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

    /** Loads courses. A course that is already there is counted, not treated as an error. */
    public String loadCourses(CollegeCourseSystem system, String path) {
        int loaded = 0;
        int already = 0;
        ArrayList<String> problems = new ArrayList<>();
        int lineNumber = 0;
        try (Scanner in = new Scanner(new File(path))) {
            while (in.hasNextLine()) {
                String line = in.nextLine().trim();
                lineNumber++;
                if (line.isEmpty() || line.startsWith("#") || line.toLowerCase().startsWith("type,")) {
                    continue;
                }
                String[] f = line.split(",");
                if (f.length < 6) {
                    problems.add("line " + lineNumber + ": expected 6 fields but found " + f.length);
                } else if (system.findCourse(f[1]) != null) {
                    already++;
                } else {
                    try {
                        system.addCourse(f[0], f[1], f[2], f[3], f[4], f[5]);
                        loaded++;
                    } catch (InvalidCourseException e) {
                        problems.add("line " + lineNumber + ": " + e.getMessage());
                    }
                }
            }
        } catch (FileNotFoundException e) {
            return "Course file not found (" + new File(path).getAbsolutePath() + "), starting with no courses.";
        }
        return summary("Courses", path, loaded, already, problems);
    }

    /** Loads assignments. Do this after loadCourses because each line needs a course. */
    public String loadAssignments(CollegeCourseSystem system, String path) {
        int loaded = 0;
        int already = 0;
        ArrayList<String> problems = new ArrayList<>();
        int lineNumber = 0;
        try (Scanner in = new Scanner(new File(path))) {
            while (in.hasNextLine()) {
                String line = in.nextLine().trim();
                lineNumber++;
                if (line.isEmpty() || line.startsWith("#") || line.toLowerCase().startsWith("employee")) {
                    continue;
                }
                String[] f = line.split(",");
                if (f.length < 4) {
                    problems.add("line " + lineNumber + ": expected 4 fields but found " + f.length);
                } else if (system.isAlreadyAssigned(f[0], f[1], f[3])) {
                    already++;
                } else {
                    try {
                        system.assignFaculty(f[0], f[1], f[2], f[3]);
                        loaded++;
                    } catch (InvalidTeachingAssignmentException e) {
                        problems.add("line " + lineNumber + ": " + e.getMessage());
                    }
                }
            }
        } catch (FileNotFoundException e) {
            return "Assignment file not found (" + new File(path).getAbsolutePath() + "), starting with no assignments.";
        }
        return summary("Assignments", path, loaded, already, problems);
    }

    /** Builds the message shown after a file is loaded. */
    private String summary(String label, String path, int loaded, int already, ArrayList<String> problems) {
        StringBuilder sb = new StringBuilder(label + " from " + path + ": loaded " + loaded
                + ", already there " + already + ", bad lines " + problems.size());
        for (int i = 0; i < problems.size() && i < MAX_REASONS_SHOWN; i++) {
            sb.append("\n    ").append(problems.get(i));
        }
        if (problems.size() > MAX_REASONS_SHOWN) {
            sb.append("\n    ...and ").append(problems.size() - MAX_REASONS_SHOWN).append(" more");
        }
        return sb.toString();
    }
}

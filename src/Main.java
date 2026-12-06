/** Console driver that walks through the main features without opening the GUI. */
public class Main {

    /** The Assignment 3 sample employees (E001 to E005). */
    public static CollegeEmployeeSystem createSampleEmployees() {
        CollegeEmployeeSystem employees = new CollegeEmployeeSystem();
        employees.addEmployee(new FullTimeFaculty("E001", "Alice", 50000, "Engineering", "PhD", 4000));
        employees.addEmployee(new PartTimeFaculty("E002", "John", 20000, "Marketing", "MBA", 12, 400));
        employees.addEmployee(new DepartmentManager("E003", "Bob", 70000, "Sales", 5, 5000));
        employees.addEmployee(new ProjectManager("E004", "Jane", 80000, "Marketing", 4, "Website Redesign"));
        employees.addEmployee(new FullTimeFaculty("E005", "Carol", 76000, "Engineering", "PhD", 5000));
        return employees;
    }

    private static void attempt(String label, Runnable action) {
        try {
            action.run();
            System.out.println("OK:       " + label);
        } catch (InvalidCourseException | InvalidTeachingAssignmentException e) {
            System.out.println("REJECTED: " + label + " -> " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        CollegeCourseSystem system = new CollegeCourseSystem(createSampleEmployees());
        CourseFileManager files = new CourseFileManager();

        System.out.println(files.loadCourses(system, "data/courses.txt"));
        System.out.println(files.loadAssignments(system, "data/assignments.txt"));
        System.out.println(files.loadCourses(system, "data/courses.txt") + "  (second load, duplicates skipped)");
        System.out.println(files.loadCourses(system, "data/missing.txt"));

        System.out.println("\n--- Course rules ---");
        attempt("add duplicate course", () -> system.addCourse("LAB", "420-PR2-RE", "Dup", "CST", "2", "20"));
        attempt("add course with 0 hours", () -> system.addCourse("LAB", "X-1", "Bad", "CST", "0", "20"));
        attempt("add course with text capacity", () -> system.addCourse("LAB", "X-2", "Bad", "CST", "2", "lots"));
        attempt("add valid lab", () -> system.addCourse("LAB", "420-DB3-RE", "Database Lab", "CST", "4", "20"));
        attempt("remove assigned course", () -> system.removeCourse("420-SN1-RE"));

        System.out.println("\n--- Assignment rules (Fall 2026) ---");
        attempt("Alice -> 420-PR2-RE 2h", () -> system.assignFaculty("E001", "420-PR2-RE", "2", "Fall 2026"));
        attempt("Alice -> 420-PR2-RE again", () -> system.assignFaculty("E001", "420-PR2-RE", "1", "Fall 2026"));
        attempt("Alice -> 420-PR2-RE in Winter 2027", () -> system.assignFaculty("E001", "420-PR2-RE", "2", "Winter 2027"));
        attempt("Alice 5h on a 4h course", () -> system.assignFaculty("E001", "201-NYA-05", "5", "Fall 2026"));
        attempt("Bob (not faculty)", () -> system.assignFaculty("E003", "420-DB3-RE", "2", "Fall 2026"));
        attempt("John exceeds 9h limit", () -> {
            system.assignFaculty("E002", "201-NYA-05", "4", "Fall 2026");
            system.assignFaculty("E002", "420-DB3-RE", "4", "Fall 2026");
        });

        System.out.println("\n--- Recursive display ---");
        System.out.print(system.displayCourses());
        System.out.println("\n" + system.generateFacultyWorkloadReport());
        System.out.println(system.generateCourseAssignmentReport());
        System.out.println(system.generateDepartmentSummary());
        System.out.println(system.displayCoursesForFaculty("E001"));
        System.out.println(system.displayFacultyForCourse("420-PR2-RE"));
    }
}

/** Runs the main features in the console, without the window. */
public class Main {

    /** The sample employees from Assignment 3 (E101 to E104). */
    public static CollegeEmployeeSystem createSampleEmployees() {
        CollegeEmployeeSystem employees = new CollegeEmployeeSystem();
        employees.addEmployee(new FullTimeFaculty("E101", "Alice", 50000, "Engineering", "PhD", 4000));
        employees.addEmployee(new PartTimeFaculty("E102", "John", 20000, "Marketing", "MBA", 12, 400));
        employees.addEmployee(new DepartmentManager("E103", "Bob", 70000, "Sales", 5, 5000));
        employees.addEmployee(new ProjectManager("E104", "Jane", 80000, "Marketing", 4, "Website Redesign"));
        return employees;
    }

    /** Shows that the Assignment 3 employee features still work. */
    private static void showEmployeeFeatures() {
        CollegeEmployeeSystem employees = createSampleEmployees();
        System.out.println("Payroll total (recursive): " + employees.calculateTotalPayrollRecursive());
        employees.sortByPay();
        System.out.print("Highest pay first:");
        for (Employee e : employees.getEmployees()) {
            System.out.print(" " + e.getName() + " (" + e.calculatePay() + ")");
        }
        employees.sortNatural();
        System.out.print("\nSorted by ID:      ");
        for (Employee e : employees.getEmployees()) {
            System.out.print(" " + e.getEmployeeId());
        }
        System.out.println("\nLookup E102: " + employees.getEmployeeById("E102").getName());
        System.out.println("Add a second E101: " + employees.addEmployee(
                new FullTimeFaculty("E101", "Copy", 1, "X", "None", 0)) + " (duplicates are refused)");
        System.out.println("People who can get a bonus: " + employees.getBonusEligible().size());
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

        System.out.println(files.loadCourses(system, "courses.csv"));
        System.out.println(files.loadAssignments(system, "assignments.csv"));
        System.out.println(files.loadCourses(system, "courses.csv") + "  (second load, nothing new)");
        System.out.println(files.loadCourses(system, "missing.csv"));

        System.out.println("\n--- Assignment 3 features still work ---");
        showEmployeeFeatures();

        System.out.println("\n--- Course rules ---");
        attempt("add duplicate course", () -> system.addCourse("LAB", "420-PR2-RE", "Dup", "CST", "2", "20"));
        attempt("add course with 0 hours", () -> system.addCourse("LAB", "X-1", "Bad", "CST", "0", "20"));
        attempt("add course with text capacity", () -> system.addCourse("LAB", "X-2", "Bad", "CST", "2", "lots"));
        attempt("add valid lab", () -> system.addCourse("LAB", "420-DB3-RE", "Database Lab", "CST", "4", "20"));
        attempt("remove assigned course", () -> system.removeCourse("420-SN1-RE"));

        System.out.println("\n--- Assignment rules (Fall 2026) ---");
        attempt("Alice -> 420-PR2-RE 2h", () -> system.assignFaculty("E101", "420-PR2-RE", "2", "Fall 2026"));
        attempt("Alice -> 420-PR2-RE again", () -> system.assignFaculty("E101", "420-PR2-RE", "1", "Fall 2026"));
        attempt("Alice -> 420-PR2-RE in Winter 2027", () -> system.assignFaculty("E101", "420-PR2-RE", "2", "Winter 2027"));
        attempt("Alice 5h on a 4h course", () -> system.assignFaculty("E101", "201-NYA-05", "5", "Fall 2026"));
        attempt("Bob (not faculty)", () -> system.assignFaculty("E103", "420-DB3-RE", "2", "Fall 2026"));
        attempt("John exceeds 9h limit", () -> {
            system.assignFaculty("E102", "201-NYA-05", "4", "Fall 2026");
            system.assignFaculty("E102", "420-DB3-RE", "4", "Fall 2026");
        });

        System.out.println("\n--- Recursive display ---");
        System.out.print(system.displayCourses());
        System.out.println("\n" + system.generateFacultyWorkloadReport());
        System.out.println(system.generateCourseAssignmentReport());
        System.out.println(system.generateDepartmentSummary());
        System.out.println(system.displayCoursesForFaculty("E101"));
        System.out.println(system.displayFacultyForCourse("420-PR2-RE"));
    }
}

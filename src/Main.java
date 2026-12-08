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

    /** Tries to add a course and prints whether it worked or why it was refused. */
    private static void tryAddCourse(CollegeCourseSystem system, String label, String type, String code,
                                     String title, String department, String hours, String capacity) {
        try {
            system.addCourse(type, code, title, department, hours, capacity);
            System.out.println("OK:       " + label);
        } catch (InvalidCourseException e) {
            System.out.println("REJECTED: " + label + " -> " + e.getMessage());
        }
    }

    /** Tries to remove a course and prints whether it worked or why it was refused. */
    private static void tryRemoveCourse(CollegeCourseSystem system, String label, String code) {
        try {
            system.removeCourse(code);
            System.out.println("OK:       " + label);
        } catch (InvalidCourseException e) {
            System.out.println("REJECTED: " + label + " -> " + e.getMessage());
        }
    }

    /** Tries to assign a teacher and prints whether it worked or why it was refused. */
    private static void tryAssign(CollegeCourseSystem system, String label, String employeeId, String code,
                                  String hours, String semester) {
        try {
            system.assignFaculty(employeeId, code, hours, semester);
            System.out.println("OK:       " + label);
        } catch (InvalidTeachingAssignmentException e) {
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
        tryAddCourse(system, "add duplicate course", "LAB", "420-PR2-RE", "Dup", "CST", "2", "20");
        tryAddCourse(system, "add course with 0 hours", "LAB", "X-1", "Bad", "CST", "0", "20");
        tryAddCourse(system, "add course with text capacity", "LAB", "X-2", "Bad", "CST", "2", "lots");
        tryAddCourse(system, "add valid lab", "LAB", "420-DB3-RE", "Database Lab", "CST", "4", "20");
        tryRemoveCourse(system, "remove assigned course", "420-SN1-RE");

        System.out.println("\n--- Assignment rules (Fall 2026) ---");
        tryAssign(system, "Alice -> 420-PR2-RE 2h", "E101", "420-PR2-RE", "2", "Fall 2026");
        tryAssign(system, "Alice -> 420-PR2-RE again", "E101", "420-PR2-RE", "1", "Fall 2026");
        tryAssign(system, "Alice -> 420-PR2-RE in Winter 2027", "E101", "420-PR2-RE", "2", "Winter 2027");
        tryAssign(system, "Alice 5h on a 4h course", "E101", "201-NYA-05", "5", "Fall 2026");
        tryAssign(system, "Bob (not faculty)", "E103", "420-DB3-RE", "2", "Fall 2026");
        tryAssign(system, "John 4h on Calculus", "E102", "201-NYA-05", "4", "Fall 2026");
        tryAssign(system, "John 4h more (goes over his 9h limit)", "E102", "420-DB3-RE", "4", "Fall 2026");

        System.out.println("\n--- Recursive display ---");
        System.out.print(system.displayCourses());
        System.out.println("\n" + system.generateFacultyWorkloadReport());
        System.out.println(system.generateCourseAssignmentReport());
        System.out.println(system.generateDepartmentSummary());
        System.out.println(system.displayCoursesForFaculty("E101"));
        System.out.println(system.displayFacultyForCourse("420-PR2-RE"));
    }
}

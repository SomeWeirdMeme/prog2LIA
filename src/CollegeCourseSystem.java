import java.util.ArrayList;
import java.util.Collections;

/**
 * All the rules for courses, assignments and reports.
 * There is no window code here, so Main, the tests or the window can all use it.
 */
public class CollegeCourseSystem {
    private final CollegeEmployeeSystem employeeSystem;
    private final ArrayList<Course> courses = new ArrayList<>();
    private final ArrayList<TeachingAssignment> assignments = new ArrayList<>();

    /** Creates the system. It needs the employee list so it can find teachers by ID. */
    public CollegeCourseSystem(CollegeEmployeeSystem employeeSystem) {
        this.employeeSystem = employeeSystem;
    }

    // ---------- courses ----------

    /** Adds a course. Gives an error if the code is already used. */
    public boolean addCourse(Course course) {
        if (course == null) {
            throw new InvalidCourseException("Course is required.");
        }
        if (findCourse(course.getCourseCode()) != null) {
            throw new InvalidCourseException("Course code " + course.getCourseCode() + " already exists.");
        }
        return courses.add(course);
    }

    /** Same method, but takes plain text from the window or a file and checks it here. */
    public boolean addCourse(String type, String code, String title, String department,
                             String hoursText, String capacityText) {
        int hours = parsePositive(hoursText, "Weekly hours");
        int capacity = parsePositive(capacityText, "Capacity");
        Course course;
        if ("LECTURE".equalsIgnoreCase(type == null ? "" : type.trim())) {
            course = new LectureCourse(code, title, department, hours, capacity);
        } else if ("LAB".equalsIgnoreCase(type == null ? "" : type.trim())) {
            course = new LabCourse(code, title, department, hours, capacity);
        } else {
            throw new InvalidCourseException("Course type must be Lecture or Lab.");
        }
        return addCourse(course);
    }

    /** Finds a course by its code. Capital letters do not matter. Returns null if there is none. */
    public Course findCourse(String code) {
        if (code == null) {
            return null;
        }
        for (Course c : courses) {
            if (c.getCourseCode().equalsIgnoreCase(code.trim())) {
                return c;
            }
        }
        return null;
    }

    /** Removes a course. Returns false if it is not found. Gives an error if it still has a teacher. */
    public boolean removeCourse(String code) {
        Course course = findCourse(code);
        if (course == null) {
            return false;
        }
        for (TeachingAssignment a : assignments) {
            if (a.getCourse() == course) {
                throw new InvalidCourseException("Cannot remove " + course.getCourseCode()
                        + ": it still has a teaching assignment.");
            }
        }
        return courses.remove(course);
    }

    /** Gives back a copy of the course list. */
    public ArrayList<Course> getCourses() {
        return new ArrayList<>(courses);
    }

    /** Lists the courses using recursion. The private method below moves along the list by index. */
    public String displayCourses() {
        if (courses.isEmpty()) {
            return "No courses.\n";
        }
        return displayCourses(0);
    }

    /** Helper for the recursive list. It adds one course, then calls itself for the next one. */
    private String displayCourses(int index) {
        if (index >= courses.size()) {
            return "";
        }
        return courses.get(index) + "\n" + displayCourses(index + 1);
    }

    // ---------- assignments ----------

    // Places to look if there is a bug here or in getAssignedHours:
    // - the limit check should use > and not >=, and the course hours check should use > too
    // - the semester must be part of the hours total and the duplicate check
    // - every check must come before the last line that adds the assignment

    /** Gives a teacher a course. All the checks happen before anything is added. */
    public boolean assignFaculty(FacultyMember faculty, Course course, int hours, String semester) {
        if (faculty == null || course == null) {
            throw new InvalidTeachingAssignmentException("Faculty member and course are required.");
        }
        if (semester == null || semester.trim().isEmpty()) {
            throw new InvalidTeachingAssignmentException("Semester is required.");
        }
        if (!courses.contains(course)) {
            throw new InvalidTeachingAssignmentException("Course " + course.getCourseCode() + " does not exist.");
        }
        if (hours <= 0) {
            throw new InvalidTeachingAssignmentException("Assigned hours must be positive.");
        }
        if (hours > course.getWeeklyHours()) {
            throw new InvalidTeachingAssignmentException("Hours cannot exceed the course's "
                    + course.getWeeklyHours() + " weekly hours.");
        }
        if (findAssignment(faculty, course, semester) != null) {
            throw new InvalidTeachingAssignmentException(faculty.getName() + " is already assigned to "
                    + course.getCourseCode() + " in " + semester.trim() + ".");
        }
        // Extra rules could go here, before anything is added:
        // - at most 3 courses a semester: count this teacher's assignments and give an error at 3
        // - same department only: compare faculty.getDepartment() with course.getDepartment()
        // - course hour limit: add up the hours for this course and semester and give an error if over its weekly hours
        TeachingEligible eligible = faculty;
        int currentHours = getAssignedHours(faculty, semester);
        if (currentHours + hours > eligible.getMaximumTeachingHours()) {
            throw new InvalidTeachingAssignmentException("Faculty workload limit exceeded: "
                    + faculty.getName() + " has " + currentHours + " of "
                    + eligible.getMaximumTeachingHours() + " hours.");
        }
        return assignments.add(new TeachingAssignment(faculty, course, hours, semester));
    }

    /** Same method, but takes plain text and finds the teacher and course by ID and code. */
    public boolean assignFaculty(String employeeId, String courseCode, String hoursText, String semester) {
        FacultyMember faculty = findFaculty(employeeId);
        Course course = findCourse(courseCode);
        if (course == null) {
            throw new InvalidTeachingAssignmentException("No course with code " + courseCode + ".");
        }
        int hours;
        try {
            hours = parsePositive(hoursText, "Hours");
        } catch (InvalidCourseException e) {
            throw new InvalidTeachingAssignmentException(e.getMessage());
        }
        return assignFaculty(faculty, course, hours, semester);
    }

    /** Removes one assignment. Gives an error if there is no matching one. */
    public boolean removeAssignment(String employeeId, String courseCode, String semester) {
        FacultyMember faculty = findFaculty(employeeId);
        Course course = findCourse(courseCode);
        if (course != null && semester != null) {
            TeachingAssignment found = findAssignment(faculty, course, semester);
            if (found != null) {
                return assignments.remove(found);
            }
        }
        throw new InvalidTeachingAssignmentException("No matching assignment to remove.");
    }

    /** Adds up the hours a teacher already has in one semester. */
    public int getAssignedHours(FacultyMember faculty, String semester) {
        int total = 0;
        for (TeachingAssignment assignment : assignments) {
            if (assignment.getFaculty().equals(faculty)
                    && assignment.getSemester().equalsIgnoreCase(semester.trim())) {
                total += assignment.getWeeklyHours();
            }
        }
        return total;
    }

    /** Gives back a copy of the assignment list. */
    public ArrayList<TeachingAssignment> getAssignments() {
        return new ArrayList<>(assignments);
    }

    /** True if this teacher already has this course in this semester. Never gives an error. */
    public boolean isAlreadyAssigned(String employeeId, String courseCode, String semester) {
        Employee employee = employeeSystem.getEmployeeById(employeeId == null ? "" : employeeId.trim());
        Course course = findCourse(courseCode);
        return employee instanceof FacultyMember && course != null && semester != null
                && findAssignment((FacultyMember) employee, course, semester) != null;
    }

    /** Finds an employee by ID and checks they are a teacher. */
    private FacultyMember findFaculty(String employeeId) {
        Employee employee = employeeSystem.getEmployeeById(employeeId == null ? "" : employeeId.trim());
        if (employee == null) {
            throw new InvalidTeachingAssignmentException("No employee with ID " + employeeId + ".");
        }
        if (!(employee instanceof FacultyMember)) {
            throw new InvalidTeachingAssignmentException(employee.getName() + " is not a faculty member.");
        }
        return (FacultyMember) employee;
    }

    /** Looks for an assignment with this teacher, course and semester. Returns null if there is none. */
    private TeachingAssignment findAssignment(FacultyMember faculty, Course course, String semester) {
        for (TeachingAssignment a : assignments) {
            if (a.getFaculty().equals(faculty) && a.getCourse() == course
                    && a.getSemester().equalsIgnoreCase(semester.trim())) {
                return a;
            }
        }
        return null;
    }

    /** Lists every teacher with the ID to type in the assignment box. */
    public String displayFaculty() {
        StringBuilder sb = new StringBuilder("Faculty you can assign (type the ID):\n");
        for (Employee e : employeeSystem.getEmployees()) {
            if (e instanceof FacultyMember) {
                sb.append("  ").append(e.getEmployeeId()).append("  ").append(e.getName())
                        .append("  (max ").append(((FacultyMember) e).getMaximumTeachingHours())
                        .append(" h/week)\n");
            }
        }
        return sb.toString();
    }

    /** Lists the courses one teacher is assigned to. */
    public String displayCoursesForFaculty(String employeeId) {
        FacultyMember faculty = findFaculty(employeeId);
        StringBuilder sb = new StringBuilder("Courses for " + faculty.getName() + ":\n");
        boolean any = false;
        for (TeachingAssignment a : assignments) {
            if (a.getFaculty().equals(faculty)) {
                sb.append("  ").append(a.getCourse().getCourseCode()).append(" - ")
                        .append(a.getCourse().getTitle()).append(", ").append(a.getWeeklyHours())
                        .append(" h, ").append(a.getSemester()).append("\n");
                any = true;
            }
        }
        return any ? sb.toString() : sb + "  (none)\n";
    }

    /** Lists the teachers assigned to one course. */
    public String displayFacultyForCourse(String courseCode) {
        Course course = findCourse(courseCode);
        if (course == null) {
            throw new InvalidTeachingAssignmentException("No course with code " + courseCode + ".");
        }
        StringBuilder sb = new StringBuilder("Faculty for " + course.getCourseCode() + ":\n");
        boolean any = false;
        for (TeachingAssignment a : assignments) {
            if (a.getCourse() == course) {
                sb.append("  ").append(a.getFaculty().getName()).append(" (")
                        .append(a.getFaculty().getEmployeeId()).append("), ").append(a.getWeeklyHours())
                        .append(" h, ").append(a.getSemester()).append("\n");
                any = true;
            }
        }
        return any ? sb.toString() : sb + "  (none)\n";
    }

    // ---------- reports ----------

    /** Workload report for every semester that has at least one assignment. */
    public String generateFacultyWorkloadReport() {
        ArrayList<String> semesters = new ArrayList<>();
        for (TeachingAssignment a : assignments) {
            boolean known = false;
            for (String s : semesters) {
                if (s.equalsIgnoreCase(a.getSemester())) {
                    known = true;
                }
            }
            if (!known) {
                semesters.add(a.getSemester());
            }
        }
        Collections.sort(semesters);
        if (semesters.isEmpty()) {
            return generateFacultyWorkloadReport("(no semester yet)");
        }
        StringBuilder sb = new StringBuilder();
        for (String s : semesters) {
            sb.append(generateFacultyWorkloadReport(s)).append("\n");
        }
        return sb.toString();
    }

    /** Workload report for one semester: courses, hours used, the maximum and hours left for each teacher. */
    public String generateFacultyWorkloadReport(String semester) {
        StringBuilder sb = new StringBuilder("=== FACULTY WORKLOAD REPORT - " + semester + " ===\n");
        ArrayList<Employee> sorted = new ArrayList<>(employeeSystem.getEmployees());
        Collections.sort(sorted);
        for (Employee e : sorted) {
            if (!(e instanceof FacultyMember)) {
                continue;
            }
            FacultyMember f = (FacultyMember) e;
            int assigned = getAssignedHours(f, semester);
            int max = f.getMaximumTeachingHours();
            String list = "";
            for (TeachingAssignment a : assignments) {
                if (a.getFaculty().equals(f) && a.getSemester().equalsIgnoreCase(semester)) {
                    list += (list.isEmpty() ? "" : ", ") + a.getCourse().getCourseCode();
                }
            }
            sb.append(f.getName()).append(" (").append(f.getEmployeeId()).append(")\n");
            sb.append("  Courses:   ").append(list.isEmpty() ? "none" : list).append("\n");
            sb.append("  Assigned:  ").append(assigned).append(" h   Maximum: ").append(max)
                    .append(" h   Remaining: ").append(max - assigned).append(" h\n");
        }
        return sb.toString();
    }

    /** Shows each course and the teachers assigned to it. */
    public String generateCourseAssignmentReport() {
        StringBuilder sb = new StringBuilder("=== COURSE ASSIGNMENT REPORT ===\n");
        for (Course c : courses) {
            String list = "";
            for (TeachingAssignment a : assignments) {
                if (a.getCourse() == c) {
                    list += (list.isEmpty() ? "" : ", ") + a.getFaculty().getName()
                            + " (" + a.getSemester() + ")";
                }
            }
            sb.append(c.getCourseCode()).append(" | ").append(c.getTitle()).append(" | ")
                    .append(c.getCourseType()).append("\n  Faculty: ")
                    .append(list.isEmpty() ? "none" : list).append("\n");
        }
        return sb.toString();
    }

    /** Shows how many courses each department has and how many teaching hours are assigned. */
    public String generateDepartmentSummary() {
        ArrayList<String> departments = new ArrayList<>();
        for (Course c : courses) {
            if (!departments.contains(c.getDepartment())) {
                departments.add(c.getDepartment());
            }
        }
        Collections.sort(departments);
        StringBuilder sb = new StringBuilder("=== DEPARTMENT SUMMARY ===\n");
        for (String dept : departments) {
            int courseCount = 0;
            int hours = 0;
            for (Course c : courses) {
                if (c.getDepartment().equals(dept)) {
                    courseCount++;
                }
            }
            for (TeachingAssignment a : assignments) {
                if (a.getCourse().getDepartment().equals(dept)) {
                    hours += a.getWeeklyHours();
                }
            }
            sb.append(dept).append(": ").append(courseCount).append(" course(s), ")
                    .append(hours).append(" assigned teaching hour(s)\n");
        }
        return sb.toString();
    }

    /** Turns text into a whole number and checks it is more than 0. */
    private int parsePositive(String text, String label) {
        int value;
        try {
            value = Integer.parseInt(text == null ? "" : text.trim());
        } catch (NumberFormatException e) {
            throw new InvalidCourseException(label + " must be a whole number.");
        }
        if (value <= 0) {
            throw new InvalidCourseException(label + " must be positive.");
        }
        return value;
    }

    // Other ideas for this class:
    // - addFaculty(id, name, type, department): check the ID is new, then make a full or part time teacher
    // - updateAssignmentHours: remove the old one, assign again, and put the old one back if it fails
    // - removeFaculty: do not allow it while the teacher still has assignments, then use removeEmployee
    // - removeAssignmentsForSemester: loop from the end so no items get skipped
    // - report of courses with no teacher, courses by department, teachers sorted by free hours
    // - suggestFaculty(courseCode, semester): teachers with enough free hours (limit minus getAssignedHours)
    //   who are not already on the course
    // - recursive totalCapacity(index), built the same way as displayCourses
    // - history: add a line to an ArrayList<String> after each add or remove
}

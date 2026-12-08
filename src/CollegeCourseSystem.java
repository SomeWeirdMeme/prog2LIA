import java.util.ArrayList;
import java.util.Collections;

/**
 * Business logic for courses, teaching assignments and reports.
 * Nothing in here touches Swing, so it can be tested or called from any class.
 */
public class CollegeCourseSystem {
    private final CollegeEmployeeSystem employeeSystem;
    private final ArrayList<Course> courses = new ArrayList<>();
    private final ArrayList<TeachingAssignment> assignments = new ArrayList<>();

    public CollegeCourseSystem(CollegeEmployeeSystem employeeSystem) {
        this.employeeSystem = employeeSystem;
    }

    // ---------- courses ----------

    /** Adds a course. Throws if the code is already used. */
    public boolean addCourse(Course course) {
        if (course == null) {
            throw new InvalidCourseException("Course is required.");
        }
        if (findCourse(course.getCourseCode()) != null) {
            throw new InvalidCourseException("Course code " + course.getCourseCode() + " already exists.");
        }
        return courses.add(course);
    }

    /** Overload for the GUI and file loader: takes raw text, then parses and validates it here. */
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

    /** Removes a course. False if it does not exist; throws if it still has assignments. */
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

    public ArrayList<Course> getCourses() {
        return new ArrayList<>(courses);
    }

    /** Recursive course listing; the private helper walks the list by index. */
    public String displayCourses() {
        if (courses.isEmpty()) {
            return "No courses.\n";
        }
        return displayCourses(0);
    }

    private String displayCourses(int index) {
        if (index >= courses.size()) {
            return "";
        }
        return courses.get(index) + "\n" + displayCourses(index + 1);
    }

    // ---------- assignments ----------

    // Common spots for a hidden bug in this method and getAssignedHours:
    // - the limit check must use > (not >=), and the course hours check must also use >
    // - the semester must be part of the hour total and of the duplicate check
    // - every check has to come before the final assignments.add, never after

    /** Assigns a faculty member to a course. Every check runs before the list is changed. */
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
        // Possible extra rules would go here, before the list is changed:
        // - limit of 3 courses a semester: count this teacher's assignments, throw if already 3
        // - same department only: compare faculty.getDepartment() with course.getDepartment()
        // - course hour cap: add up hours for this course and semester, throw if over its weekly hours
        TeachingEligible eligible = faculty;
        int currentHours = getAssignedHours(faculty, semester);
        if (currentHours + hours > eligible.getMaximumTeachingHours()) {
            throw new InvalidTeachingAssignmentException("Faculty workload limit exceeded: "
                    + faculty.getName() + " has " + currentHours + " of "
                    + eligible.getMaximumTeachingHours() + " hours.");
        }
        return assignments.add(new TeachingAssignment(faculty, course, hours, semester));
    }

    /** Overload for the GUI and file loader: finds the employee and course from text. */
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

    public ArrayList<TeachingAssignment> getAssignments() {
        return new ArrayList<>(assignments);
    }

    /** True if this exact teacher, course and semester is already assigned. Never throws. */
    public boolean isAlreadyAssigned(String employeeId, String courseCode, String semester) {
        Employee employee = employeeSystem.getEmployeeById(employeeId == null ? "" : employeeId.trim());
        Course course = findCourse(courseCode);
        return employee instanceof FacultyMember && course != null && semester != null
                && findAssignment((FacultyMember) employee, course, semester) != null;
    }

    /** Looks an employee up by ID and makes sure it is faculty. */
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

    private TeachingAssignment findAssignment(FacultyMember faculty, Course course, String semester) {
        for (TeachingAssignment a : assignments) {
            if (a.getFaculty().equals(faculty) && a.getCourse() == course
                    && a.getSemester().equalsIgnoreCase(semester.trim())) {
                return a;
            }
        }
        return null;
    }

    /** Lists every faculty member with the ID to type in the assignment box. */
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

    /** Workload report for every semester that has an assignment. */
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

    // Other ideas that fit in this class:
    // - addFaculty(id, name, type, department): check the ID is new, build a Full or Part time object
    // - updateAssignmentHours: remove the old one, call assignFaculty again, put the old one back if it fails
    // - removeFaculty: refuse while the teacher has assignments, then use removeEmployee
    // - removeAssignmentsForSemester: loop backwards so removing does not skip items
    // - unassigned courses report, courses by department, faculty sorted by free hours
    // - suggestFaculty(courseCode, semester): list teachers whose free hours (limit minus getAssignedHours)
    //   cover the course hours and who are not already on it
    // - recursive totalCapacity(index) with the same shape as displayCourses
    // - history: add a line to an ArrayList<String> after each successful add or remove
}

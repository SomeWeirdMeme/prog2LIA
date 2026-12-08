/** Connects one teacher to one course for one semester. */
public class TeachingAssignment {
    private final FacultyMember faculty;
    private final Course course;
    private final int weeklyHours;
    private final String semester;

    /** Checks the teacher, course, hours and semester, then creates the assignment. */
    public TeachingAssignment(FacultyMember faculty, Course course, int weeklyHours, String semester) {
        if (faculty == null || course == null) {
            throw new InvalidTeachingAssignmentException("Faculty member and course are required.");
        }
        if (weeklyHours <= 0) {
            throw new InvalidTeachingAssignmentException("Assigned hours must be positive.");
        }
        if (semester == null || semester.trim().isEmpty()) {
            throw new InvalidTeachingAssignmentException("Semester is required.");
        }
        this.faculty = faculty;
        this.course = course;
        this.weeklyHours = weeklyHours;
        this.semester = semester.trim();
    }

    public FacultyMember getFaculty() {
        return faculty;
    }

    public Course getCourse() {
        return course;
    }

    public int getWeeklyHours() {
        return weeklyHours;
    }

    public String getSemester() {
        return semester;
    }

    @Override
    public String toString() {
        return faculty.getName() + " -> " + course.getCourseCode() + " (" + weeklyHours + " h, " + semester + ")";
    }
}

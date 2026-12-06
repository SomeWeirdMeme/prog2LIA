/** A course offered by a department. Always a lecture or a lab, never a plain Course. */
public abstract class Course {
    private final String courseCode;
    private final String title;
    private final String department;
    private final int weeklyHours;
    private final int capacity;

    public Course(String courseCode, String title, String department, int weeklyHours, int capacity) {
        if (isBlank(courseCode) || isBlank(title) || isBlank(department)) {
            throw new InvalidCourseException("Course code, title and department are required.");
        }
        if (weeklyHours <= 0) {
            throw new InvalidCourseException("Weekly hours must be positive.");
        }
        if (capacity <= 0) {
            throw new InvalidCourseException("Capacity must be positive.");
        }
        this.courseCode = courseCode.trim();
        this.title = title.trim();
        this.department = department.trim();
        this.weeklyHours = weeklyHours;
        this.capacity = capacity;
    }

    private static boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }

    public abstract String getCourseType();

    public String getCourseCode() {
        return courseCode;
    }

    public String getTitle() {
        return title;
    }

    public String getDepartment() {
        return department;
    }

    public int getWeeklyHours() {
        return weeklyHours;
    }

    public int getCapacity() {
        return capacity;
    }

    @Override
    public String toString() {
        return courseCode + " | " + title + " | " + getCourseType() + " | " + department
                + " | " + weeklyHours + " h/week | capacity " + capacity;
    }
}

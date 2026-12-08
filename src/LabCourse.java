/** A hands-on lab course. */
public class LabCourse extends Course {

    public LabCourse(String code, String title, String department, int hours, int capacity) {
        super(code, title, department, hours, capacity);
        // A lab size limit would go here, for example throw InvalidCourseException if capacity > 30
    }

    @Override
    public String getCourseType() {
        return "Lab";
    }
}

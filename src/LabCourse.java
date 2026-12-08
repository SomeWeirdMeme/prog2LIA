/** A lab course. */
public class LabCourse extends Course {

    public LabCourse(String code, String title, String department, int hours, int capacity) {
        super(code, title, department, hours, capacity);
        // A lab size limit could go here. For example, give an error if capacity is more than 30.
    }

    @Override
    public String getCourseType() {
        return "Lab";
    }
}

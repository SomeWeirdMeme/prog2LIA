/** A hands-on lab course. */
public class LabCourse extends Course {

    public LabCourse(String code, String title, String department, int hours, int capacity) {
        super(code, title, department, hours, capacity);
    }

    @Override
    public String getCourseType() {
        return "Lab";
    }
}

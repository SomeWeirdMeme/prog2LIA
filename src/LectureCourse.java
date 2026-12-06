/** A classroom lecture course. */
public class LectureCourse extends Course {

    public LectureCourse(String code, String title, String department, int hours, int capacity) {
        super(code, title, department, hours, capacity);
    }

    @Override
    public String getCourseType() {
        return "Lecture";
    }
}

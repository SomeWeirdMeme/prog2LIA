import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CollegeCourseSystemTest {
    private CollegeCourseSystem system;
    private CollegeEmployeeSystem employees;

    @BeforeEach
    void setUp() {
        employees = Main.createSampleEmployees();
        system = new CollegeCourseSystem(employees);
        system.addCourse(new LectureCourse("C-1", "Intro", "CST", 3, 30));
        system.addCourse(new LabCourse("C-2", "Lab", "CST", 4, 20));
        system.addCourse(new LectureCourse("C-3", "Math", "MATH", 5, 30));
    }

    @Test
    void courseTypesAreOverridden() {
        assertEquals("Lecture", system.findCourse("C-1").getCourseType());
        assertEquals("Lab", system.findCourse("C-2").getCourseType());
    }

    @Test
    void duplicateAndInvalidCoursesAreRejected() {
        assertThrows(InvalidCourseException.class, () -> system.addCourse(new LabCourse("C-1", "Dup", "CST", 2, 10)));
        assertThrows(InvalidCourseException.class, () -> new LabCourse("", "T", "CST", 2, 10));
        assertThrows(InvalidCourseException.class, () -> new LabCourse("X", "T", "CST", 0, 10));
        assertThrows(InvalidCourseException.class, () -> new LabCourse("X", "T", "CST", 2, -1));
    }

    @Test
    void maximumHoursComeFromTheInterface() {
        TeachingEligible full = (TeachingEligible) employees.getEmployeeById("E101");
        TeachingEligible part = (TeachingEligible) employees.getEmployeeById("E102");
        assertEquals(18, full.getMaximumTeachingHours());
        assertEquals(9, part.getMaximumTeachingHours());
    }

    @Test
    void validAssignmentIsStored() {
        assertTrue(system.assignFaculty("E101", "C-1", "3", "Fall 2026"));
        assertEquals(1, system.getAssignments().size());
    }

    @Test
    void duplicateAssignmentRejectedButOtherSemesterAllowed() {
        system.assignFaculty("E101", "C-1", "3", "Fall 2026");
        assertThrows(InvalidTeachingAssignmentException.class, () -> system.assignFaculty("E101", "C-1", "1", "Fall 2026"));
        assertTrue(system.assignFaculty("E101", "C-1", "3", "Winter 2027"));
        assertEquals(2, system.getAssignments().size());
    }

    @Test
    void hoursMustBePositiveAndNotAboveCourseHours() {
        assertThrows(InvalidTeachingAssignmentException.class, () -> system.assignFaculty("E101", "C-1", "0", "Fall 2026"));
        assertThrows(InvalidTeachingAssignmentException.class, () -> system.assignFaculty("E101", "C-1", "4", "Fall 2026"));
        assertEquals(0, system.getAssignments().size());
    }

    @Test
    void partTimeLimitIsEnforcedPerSemesterWithoutPartialUpdate() {
        system.assignFaculty("E102", "C-3", "5", "Fall 2026");
        system.assignFaculty("E102", "C-2", "4", "Fall 2026");
        assertThrows(InvalidTeachingAssignmentException.class, () -> system.assignFaculty("E102", "C-1", "1", "Fall 2026"));
        assertEquals(2, system.getAssignments().size());
        assertTrue(system.assignFaculty("E102", "C-1", "1", "Winter 2027"));
    }

    @Test
    void nonFacultyCannotBeAssigned() {
        assertThrows(InvalidTeachingAssignmentException.class, () -> system.assignFaculty("E103", "C-1", "2", "Fall 2026"));
        assertThrows(InvalidTeachingAssignmentException.class, () -> system.assignFaculty("E999", "C-1", "2", "Fall 2026"));
    }

    @Test
    void courseWithAssignmentCannotBeRemovedUntilUnassigned() {
        system.assignFaculty("E101", "C-1", "3", "Fall 2026");
        assertThrows(InvalidCourseException.class, () -> system.removeCourse("C-1"));
        system.removeAssignment("E101", "C-1", "Fall 2026");
        assertTrue(system.removeCourse("C-1"));
        assertNull(system.findCourse("C-1"));
    }

    @Test
    void reportsShowRemainingHoursAndDepartmentTotals() {
        system.assignFaculty("E101", "C-1", "3", "Fall 2026");
        system.assignFaculty("E101", "C-3", "5", "Fall 2026");
        assertTrue(system.generateFacultyWorkloadReport("Fall 2026").contains("Assigned:  8 h   Maximum: 18 h   Remaining: 10 h"));
        assertTrue(system.generateDepartmentSummary().contains("CST: 2 course(s), 3 assigned"));
        assertTrue(system.generateDepartmentSummary().contains("MATH: 1 course(s), 5 assigned"));
        assertTrue(system.generateCourseAssignmentReport().contains("Alice"));
    }

    @Test
    void recursiveDisplayListsEveryCourse() {
        String text = system.displayCourses();
        assertTrue(text.contains("C-1") && text.contains("C-2") && text.contains("C-3"));
        assertEquals(3, text.split("\n").length);
    }

    @Test
    void fileRoundTripSkipsBadLinesDuplicatesAndMissingFiles(@TempDir Path dir) throws IOException {
        system.assignFaculty("E101", "C-1", "3", "Fall 2026");
        CourseFileManager files = new CourseFileManager();
        String courseFile = dir.resolve("c.txt").toString();
        String assignFile = dir.resolve("a.txt").toString();
        files.saveCourses(system, courseFile);
        files.saveAssignments(system, assignFile);

        Files.write(dir.resolve("c.txt"), List.of("LAB,C-9,Extra,CST,2,10", "garbage", "LAB,C-8,Bad,CST,x,10"),
                java.nio.file.StandardOpenOption.APPEND);
        Files.write(dir.resolve("a.txt"), List.of("E003,C-1,2,Fall 2026", "oops"),
                java.nio.file.StandardOpenOption.APPEND);

        CollegeCourseSystem fresh = new CollegeCourseSystem(Main.createSampleEmployees());
        assertTrue(files.loadCourses(fresh, courseFile).contains("loaded 4, already there 0, bad lines 2"));
        assertTrue(files.loadAssignments(fresh, assignFile).contains("loaded 1, already there 0, bad lines 2"));
        assertTrue(files.loadCourses(fresh, courseFile).contains("loaded 0, already there 4"));
        assertTrue(files.loadCourses(fresh, dir.resolve("nope.txt").toString()).contains("not found"));
    }
}

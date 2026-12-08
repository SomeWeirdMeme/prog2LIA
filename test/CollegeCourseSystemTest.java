import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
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

    @Test
    void searchIgnoresCapitalLetters() {
        assertNotNull(system.findCourse("c-1"));
        assertNull(system.findCourse("NOPE"));
        assertNull(system.findCourse(null));
    }

    @Test
    void removingAMissingCourseReturnsFalse() {
        assertFalse(system.removeCourse("NOPE"));
    }

    @Test
    void textVersionOfAddCourseChecksEverything() {
        assertTrue(system.addCourse("Lab", "C-9", "New", "CST", "2", "10"));
        assertThrows(InvalidCourseException.class, () -> system.addCourse("Seminar", "C-8", "New", "CST", "2", "10"));
        assertThrows(InvalidCourseException.class, () -> system.addCourse("Lab", "C-8", "New", "CST", "abc", "10"));
        assertThrows(InvalidCourseException.class, () -> system.addCourse("Lab", "C-8", "  ", "CST", "2", "10"));
        assertEquals(4, system.getCourses().size());
    }

    @Test
    void removingAnAssignmentThatDoesNotExistGivesAnError() {
        assertThrows(InvalidTeachingAssignmentException.class, () -> system.removeAssignment("E101", "C-1", "Fall 2026"));
    }

    @Test
    void badAssignmentRequestsAreRefused() {
        FacultyMember alice = (FacultyMember) employees.getEmployeeById("E101");
        Course outsider = new LectureCourse("Z-1", "Not added", "CST", 2, 10);
        assertThrows(InvalidTeachingAssignmentException.class, () -> system.assignFaculty(alice, outsider, 2, "Fall 2026"));
        assertThrows(InvalidTeachingAssignmentException.class, () -> system.assignFaculty(alice, system.findCourse("C-1"), 2, "  "));
        assertThrows(InvalidTeachingAssignmentException.class, () -> system.assignFaculty(null, system.findCourse("C-1"), 2, "Fall 2026"));
        assertThrows(InvalidTeachingAssignmentException.class, () -> system.assignFaculty("E101", "NOPE", "2", "Fall 2026"));
        assertThrows(InvalidTeachingAssignmentException.class, () -> system.assignFaculty("E101", "C-1", "two", "Fall 2026"));
        assertEquals(0, system.getAssignments().size());
    }

    @Test
    void semesterNamesIgnoreCapitalLetters() {
        system.assignFaculty("E101", "C-1", "3", "Fall 2026");
        assertThrows(InvalidTeachingAssignmentException.class, () -> system.assignFaculty("E101", "C-1", "1", "fall 2026"));
        assertTrue(system.isAlreadyAssigned("E101", "c-1", "FALL 2026"));
        assertFalse(system.isAlreadyAssigned("E101", "C-1", "Winter 2027"));
        assertFalse(system.isAlreadyAssigned("E999", "C-1", "Fall 2026"));
    }

    @Test
    void facultyAndCourseListsShowTheAssignment() {
        system.assignFaculty("E101", "C-1", "3", "Fall 2026");
        assertTrue(system.displayCoursesForFaculty("E101").contains("C-1"));
        assertTrue(system.displayFacultyForCourse("C-1").contains("Alice"));
        assertTrue(system.displayCoursesForFaculty("E102").contains("(none)"));
        assertThrows(InvalidTeachingAssignmentException.class, () -> system.displayCoursesForFaculty("E103"));
        assertThrows(InvalidTeachingAssignmentException.class, () -> system.displayFacultyForCourse("NOPE"));
    }

    @Test
    void workloadReportStillListsTeachersWithNoCourses() {
        String report = system.generateFacultyWorkloadReport("Fall 2026");
        assertTrue(report.contains("John (E102)"));
        assertTrue(report.contains("Assigned:  0 h   Maximum: 9 h   Remaining: 9 h"));
        assertFalse(report.contains("Bob"));
    }

    @Test
    void assignedHoursOnlyCountTheRequestedSemester() {
        system.assignFaculty("E101", "C-1", "3", "Fall 2026");
        system.assignFaculty("E101", "C-3", "5", "Winter 2027");
        FacultyMember alice = (FacultyMember) employees.getEmployeeById("E101");
        assertEquals(3, system.getAssignedHours(alice, "Fall 2026"));
        assertEquals(5, system.getAssignedHours(alice, "Winter 2027"));
    }

    @Test
    void employeeNaturalOrderIsByIdAndPayComparatorIsHighestFirst() {
        ArrayList<Employee> list = new ArrayList<>(employees.getEmployees());
        Collections.sort(list, new PayComparator());
        assertEquals("E104", list.get(0).getEmployeeId());
        assertEquals("E102", list.get(list.size() - 1).getEmployeeId());
        Collections.sort(list);
        assertEquals("E101", list.get(0).getEmployeeId());
    }

    @Test
    void employeesAreEqualWhenTheIdIsTheSame() {
        Employee a = employees.getEmployeeById("E101");
        Employee copy = new PartTimeFaculty("E101", "Other", 1, "X", "None", 0, 0);
        assertEquals(a, copy);
        assertEquals(a.hashCode(), copy.hashCode());
        assertFalse(employees.addEmployee(copy));
        assertNull(employees.getEmployeeById("E999"));
    }

    @Test
    void bonusEligibleStillWorksForTheOldEmployeeTypes() {
        assertEquals(3, employees.getBonusEligible().size());
        assertEquals(54000.0, employees.getEmployeeById("E101").calculatePay(), 0.001);
    }

    @Test
    void loaderIgnoresHeaderRowAndExtraColumns(@TempDir Path dir) throws IOException {
        Path courses = dir.resolve("c.csv");
        Files.write(courses, List.of("type,code,title,department,hours,capacity,days",
                "LECTURE,N-1,One,CST,3,30,Monday", "LAB,N-2,Two,CST,2,20,,"));
        CollegeCourseSystem fresh = new CollegeCourseSystem(Main.createSampleEmployees());
        String message = new CourseFileManager().loadCourses(fresh, courses.toString());
        assertTrue(message.contains("loaded 2, already there 0, bad lines 0"));
        assertEquals(2, fresh.getCourses().size());
    }

    @Test
    void savedFilesHaveAHeaderRowAndLoadBackTheSame(@TempDir Path dir) throws IOException {
        system.assignFaculty("E102", "C-2", "2", "Fall 2026");
        CourseFileManager files = new CourseFileManager();
        Path assignFile = dir.resolve("a.csv");
        files.saveAssignments(system, assignFile.toString());
        assertEquals("employeeId,courseCode,hours,semester", Files.readAllLines(assignFile).get(0));
        assertTrue(files.loadAssignments(system, assignFile.toString()).contains("already there 1"));
    }

    @Test
    void badLinesAreReportedWithTheirLineNumberAndReason(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("a.csv");
        Files.write(file, List.of("employeeId,courseCode,hours,semester", "E999,C-1,2,Fall 2026", "E101,C-1"));
        String message = new CourseFileManager().loadAssignments(system, file.toString());
        assertTrue(message.contains("bad lines 2"));
        assertTrue(message.contains("line 2: No employee with ID E999"));
        assertTrue(message.contains("line 3: expected 4 fields"));
    }
}

# prog2LIA - College Course & Workload Management System

Extension of the Assignment 2/3 employee system (Employee, FacultyMember, etc.)
with courses, teaching assignments, workload reports, text-file storage and a Swing GUI.

## Open in IntelliJ
1. File > Open > select the `prog2LIA` folder.
2. Mark `src` as Sources Root and `test` as Test Sources Root (right-click > Mark Directory as).
3. Add JUnit 5 to the module if IntelliJ offers it (Alt+Enter on `@Test`).
4. Run `Main` for the console driver, or run `CollegeGUI` for the window.

## Command line
    javac -d out src/*.java
    java -cp out Main          (driver)
    java -cp out CollegeGUI    (GUI)

Data files are read from and written to the `data` folder, so run from the project root.

## File formats
    # Courses: type,code,title,department,hours,capacity
    LECTURE,420-SN1-RE,Programming in Science,CST,3,30
    # Assignments: employeeId,courseCode,hours,semester
    E101,420-SN1-RE,3,Fall 2026

## How a bad line is handled
Lines that are blank or start with `#` are ignored. Any other line that has the wrong
number of fields, a non-numeric number, an unknown type, an unknown employee, a
non-faculty employee, a missing course, a duplicate, or breaks a business rule is
skipped. It is counted and reported in the load message, and loading continues
with the next line. A missing file is reported and treated as empty.
Courses are loaded before assignments.

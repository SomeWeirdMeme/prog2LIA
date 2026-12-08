import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/** The window. The buttons only read the boxes, call CollegeCourseSystem, and show the result. */
public class CollegeGUI extends JFrame {
    private static final String COURSE_FILE = "courses.csv";
    private static final String ASSIGNMENT_FILE = "assignments.csv";

    private final CollegeCourseSystem system;
    private final CourseFileManager files = new CourseFileManager();

    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{"Lecture", "Lab"});
    private final JTextField codeField = new JTextField(8);
    private final JTextField titleField = new JTextField(12);
    private final JTextField deptField = new JTextField(6);
    private final JTextField hoursField = new JTextField(3);
    private final JTextField capacityField = new JTextField(3);

    private final JTextField empIdField = new JTextField(6);
    private final JTextField asgCodeField = new JTextField(8);
    private final JTextField asgHoursField = new JTextField(3);
    private final JTextField semesterField = new JTextField("Fall 2026", 8);

    private final JTextArea output = new JTextArea(18, 60);
    private final JLabel status = new JLabel("Ready.");

    /** Sets up the window. */
    public CollegeGUI(CollegeCourseSystem system) {
        super("College Course & Workload Management");
        this.system = system;
        buildLayout();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    /** Builds the panels, boxes and buttons and connects each button to an action. */
    private void buildLayout() {
        JPanel coursePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        coursePanel.add(new JLabel("Type"));
        coursePanel.add(typeBox);
        coursePanel.add(new JLabel("Code"));
        coursePanel.add(codeField);
        coursePanel.add(new JLabel("Title"));
        coursePanel.add(titleField);
        coursePanel.add(new JLabel("Dept"));
        coursePanel.add(deptField);
        coursePanel.add(new JLabel("Hours"));
        coursePanel.add(hoursField);
        coursePanel.add(new JLabel("Capacity"));
        coursePanel.add(capacityField);
        JButton addCourse = new JButton("Add Course");
        JButton removeCourse = new JButton("Remove Course");
        JButton searchCourse = new JButton("Search Code");
        JButton listCourses = new JButton("List Courses");
        coursePanel.add(addCourse);
        coursePanel.add(removeCourse);
        coursePanel.add(searchCourse);
        coursePanel.add(listCourses);

        JPanel assignPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        assignPanel.add(new JLabel("Faculty ID (like E101)"));
        assignPanel.add(empIdField);
        assignPanel.add(new JLabel("Course code"));
        assignPanel.add(asgCodeField);
        assignPanel.add(new JLabel("Hours"));
        assignPanel.add(asgHoursField);
        assignPanel.add(new JLabel("Semester"));
        assignPanel.add(semesterField);
        JButton assign = new JButton("Assign");
        JButton unassign = new JButton("Remove Assignment");
        JButton facultyCourses = new JButton("Courses of Faculty");
        JButton courseFaculty = new JButton("Faculty of Course");
        assignPanel.add(assign);
        assignPanel.add(unassign);
        assignPanel.add(facultyCourses);
        assignPanel.add(courseFaculty);

        coursePanel.setBorder(BorderFactory.createTitledBorder("Courses"));
        assignPanel.setBorder(BorderFactory.createTitledBorder("Teaching assignments"));
        JPanel reportPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        reportPanel.setBorder(BorderFactory.createTitledBorder("Reports and files"));
        JButton listFaculty = new JButton("List Faculty");
        JButton workload = new JButton("Workload Report");
        JButton courseReport = new JButton("Course Report");
        JButton deptSummary = new JButton("Department Summary");
        JButton recursive = new JButton("Recursive Course Display");
        JButton save = new JButton("Save Data");
        JButton load = new JButton("Load Data");
        reportPanel.add(listFaculty);
        reportPanel.add(workload);
        reportPanel.add(courseReport);
        reportPanel.add(deptSummary);
        reportPanel.add(recursive);
        reportPanel.add(save);
        reportPanel.add(load);

        JPanel top = new JPanel(new GridLayout(3, 1));
        top.add(coursePanel);
        top.add(assignPanel);
        top.add(reportPanel);

        output.setEditable(false);
        output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(output), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);

        addCourse.addActionListener(e -> addCourseClicked());
        removeCourse.addActionListener(e -> removeCourseClicked());
        searchCourse.addActionListener(e -> searchCourseClicked());
        listCourses.addActionListener(e -> listCoursesClicked());
        assign.addActionListener(e -> assignClicked());
        unassign.addActionListener(e -> unassignClicked());
        facultyCourses.addActionListener(e -> facultyCoursesClicked());
        courseFaculty.addActionListener(e -> courseFacultyClicked());
        listFaculty.addActionListener(e -> listFacultyClicked());
        workload.addActionListener(e -> workloadClicked());
        courseReport.addActionListener(e -> courseReportClicked());
        deptSummary.addActionListener(e -> deptSummaryClicked());
        recursive.addActionListener(e -> listCoursesClicked());
        save.addActionListener(e -> saveClicked());
        load.addActionListener(e -> loadClicked());
    }

    // ---------- button actions ----------
    // Each one reads the boxes, calls CollegeCourseSystem, and shows the answer or the error.

    private void addCourseClicked() {
        try {
            system.addCourse((String) typeBox.getSelectedItem(), codeField.getText(), titleField.getText(),
                    deptField.getText(), hoursField.getText(), capacityField.getText());
            status.setText("Course " + codeField.getText().trim() + " added.");
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void removeCourseClicked() {
        try {
            if (system.removeCourse(codeField.getText())) {
                status.setText("Course removed.");
            } else {
                status.setText("No such course.");
            }
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void searchCourseClicked() {
        Course c = system.findCourse(codeField.getText());
        if (c == null) {
            status.setText("No such course.");
        } else {
            output.setText(c + "\n");
            status.setText("Course found.");
        }
    }

    private void listCoursesClicked() {
        output.setText(system.displayCourses());
        status.setText("Course list shown.");
    }

    private void assignClicked() {
        try {
            system.assignFaculty(empIdField.getText(), asgCodeField.getText(),
                    asgHoursField.getText(), semesterField.getText());
            status.setText("Assigned " + empIdField.getText().trim() + " to " + asgCodeField.getText().trim() + ".");
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void unassignClicked() {
        try {
            system.removeAssignment(empIdField.getText(), asgCodeField.getText(), semesterField.getText());
            status.setText("Assignment removed.");
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void facultyCoursesClicked() {
        try {
            output.setText(system.displayCoursesForFaculty(empIdField.getText()));
            status.setText("Courses shown.");
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void courseFacultyClicked() {
        try {
            output.setText(system.displayFacultyForCourse(asgCodeField.getText()));
            status.setText("Faculty shown.");
        } catch (RuntimeException ex) {
            showError(ex);
        }
    }

    private void listFacultyClicked() {
        output.setText(system.displayFaculty());
        status.setText("Faculty list shown.");
    }

    private void workloadClicked() {
        output.setText(system.generateFacultyWorkloadReport());
        status.setText("Workload report shown.");
    }

    private void courseReportClicked() {
        output.setText(system.generateCourseAssignmentReport());
        status.setText("Course report shown.");
    }

    private void deptSummaryClicked() {
        output.setText(system.generateDepartmentSummary());
        status.setText("Department summary shown.");
    }

    private void saveClicked() {
        String courseMessage = files.saveCourses(system, COURSE_FILE);
        String assignmentMessage = files.saveAssignments(system, ASSIGNMENT_FILE);
        output.setText(courseMessage + "\n" + assignmentMessage + "\n");
        status.setText("Save finished.");
    }

    private void loadClicked() {
        output.setText(loadAll());
        status.setText("Load finished. Details are in the text area.");
    }

    /** Shows the message from a broken rule in the status line. */
    private void showError(RuntimeException ex) {
        status.setText("Error: " + ex.getMessage());
    }

    // Ideas: an Add Faculty row (ID, name, Full or Part, department) that calls a method in the system,
    // or a button that shows the workload report for the semester typed in.

    /** Loads courses first and then assignments, because assignments need the courses. */
    private String loadAll() {
        return files.loadCourses(system, COURSE_FILE) + "\n" + files.loadAssignments(system, ASSIGNMENT_FILE) + "\n";
    }

    /** Starts the program: loads the files, then opens the window. */
    public static void main(String[] args) {
        CollegeCourseSystem system = new CollegeCourseSystem(Main.createSampleEmployees());
        CollegeGUI gui = new CollegeGUI(system);
        String loaded = gui.loadAll();
        gui.status.setText("Started. Load details are in the text area.");
        gui.output.setText(loaded + "\n" + system.displayFaculty());
        gui.setVisible(true);
    }
}

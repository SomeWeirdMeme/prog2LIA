# College Course and Workload Management System

By Jordan Jay, Megh Patel, Alexandra Di Lorio and Anthony O'Sullivan, Programming 2

## What this is

This is the next step after our Assignment 3 college employee project. The college wanted a way to keep track of its courses, decide which teachers cover which courses, and see how busy each teacher is. So we kept the whole employee system from before and built the course side on top of it. It runs as a small Java Swing window, and everything it knows can be saved to plain text files and loaded back the next time it opens.

In the window you can add and remove courses, look one up by its code, and give a teacher some weekly hours in a course for a given term. The program checks every request before it changes anything. A course can't be added twice, a teacher can't be put on the same course twice in the same term, the hours have to make sense for the course, and nobody can be given more than they're allowed to teach. Full-time faculty top out at 18 hours a week and part-time faculty at 9. If something is wrong, you get a message that says what, and nothing gets half saved. Only faculty can teach, so managers from the employee list are turned away.

There are also three reports. One shows each teacher's courses, hours, limit and hours left. One shows each course and who is teaching it. One shows each department's number of courses and total teaching hours.

## Before you start

You need a recent Java JDK and IntelliJ IDEA. For the tests you also need JUnit 5.

The project expects to be run from its main folder.

The employee classes are the ones from Assignment 3 and we didn't redo them. The only change is that faculty members now say how many hours they can teach. The window itself holds no rules. It only reads what you typed and passes it to a separate class that does the checking, which is also what the tests and the console demo use.

## Opening it in IntelliJ

Choose Open, pick the prog2LIA folder, and let it load. Right click the src folder and mark it as Sources Root, then do the same for the test folder as Test Sources Root. If IntelliJ underlines the test code in red, click on the problem and choose the option to add JUnit 5 to the project.

## Trying it out in the Swing window

Run the file called CollegeGUI. A window opens, and the big text area shows what happened when it loaded the saved files, followed by the list of faculty. With the sample data it should say three courses and two assignments came in.

The top of the window has three rows of controls. The first row is for courses. Pick Lecture or Lab, fill in the code, title, department, weekly hours and capacity, and press Add Course. The big text area in the middle shows results and the line at the bottom shows a short message, either a confirmation or the reason something was refused. The same row has buttons to remove a course, search by code and list all courses.

The second row is for teaching. Type an employee ID such as E101 for Alice, a course code, the hours and the term, then press Assign. Remove Assignment undoes it. The other two buttons show every course for the employee in the box, or every teacher for the course in the box.

The third row has the three reports, the course list shown again, and the Save and Load buttons.

A good way to see it all working is to try the things that should fail. Add a course whose code already exists. Add one with zero hours. Assign E102, who is part-time, enough hours to go over nine and watch it get refused. Try assigning E103, who is a manager, and see that it isn't allowed. Try removing a course that has a teacher on it. Then remove the teacher and try again. Then open the workload report and check that the numbers match what you did.

To check saving, press Save, close the window, run it again, and see that your changes are still there.

## Running the tests

Right click the test file and choose Run. There are 27 tests covering the course rules, the assignment rules and limits, the reports, the recursive course list, the old Assignment 3 employee features (sorting, equals, bonus), and saving and loading, including broken lines, extra columns and a missing file. All of them should pass.

There is also a file called Main that runs a short console demo without opening the window. It shows the Assignment 3 employee features still working, then the course rules, the assignment rules, the recursive list and the three reports. It prints what was accepted and what was turned down and why.

## About the saved files

Courses and assignments are saved in two simple CSV files, courses.csv and assignments.csv, which sit in the main project folder next to the src folder. Each record is one line with the parts separated by commas. The first line is a header row. A header row, blank lines, lines starting with a hash mark, and any extra columns after the ones the program needs are all ignored. Assignments only store the employee's ID, and the program finds the real teacher in the employee list when it loads. That is why courses are always loaded first.

If a line is broken, it gets skipped and loading carries on with the rest. That covers a wrong number of parts, hours that aren't a number, an unknown course or employee, an employee who isn't faculty, a duplicate, or anything that breaks a rule. The loading message tells you how many lines were loaded, how many were already there, and how many were bad, and it gives the line number and the reason for each bad one. Pressing Load Data a second time will say everything is already there, which is normal. If a file is missing, the program says so and starts empty instead of crashing.

## What's in the folder

The src folder has the code, test has the unit tests, and the two sample CSV files are in the main folder. The design folder has the class diagram, our Assignment 3 diagram for comparison, and the pseudocode for assigning a teacher and loading assignments. The contribution statement is in its own file.

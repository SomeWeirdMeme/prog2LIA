# Pseudocode

## assignFaculty(faculty, course, hours, semester)
    if faculty or course is null: give an error
    if semester is blank: give an error
    if the course is not in the course list: give an error
    if hours <= 0 or hours > course weekly hours: give an error
    if this teacher already has this course in this semester: give an error
    current = getAssignedHours(faculty, semester)
    eligible = faculty                     (a TeachingEligible)
    if current + hours > eligible.getMaximumTeachingHours(): give an error
    add a new TeachingAssignment to the list   (only reached if every check passed)
    return true

## loadAssignments(file, system)
    if the file does not exist: return a "file not found" message
    open a Scanner in a try-with-resources block
    lineNumber = 0
    loop while there is another line:
        lineNumber = lineNumber + 1
        skip blank lines, lines starting with #, and the header row
        split the line on commas
        if there are fewer than 4 fields: remember "line N: wrong number of fields", continue
        if this teacher, course and semester are already assigned: already = already + 1, continue
        try system.assignFaculty(employeeId, courseCode, hours, semester)
            loaded = loaded + 1
        catch the error: remember "line N: <the error message>"
    return a message with loaded, already there, bad lines, and the reason for each bad line

## displayCourses(index)   (recursive)
    if index is past the end of the list: return an empty string
    return this course + the result of displayCourses(index + 1)

# Pseudocode

## assignFaculty(faculty, course, hours, semester)
    if faculty is null or course is null: throw InvalidTeachingAssignmentException
    if semester is blank: throw
    if course is not in the course list: throw
    if hours <= 0 or hours > course.weeklyHours: throw
    if an assignment with same faculty, course, semester exists: throw
    current = getAssignedHours(faculty, semester)
    eligible = faculty                      (TeachingEligible)
    if current + hours > eligible.getMaximumTeachingHours(): throw
    add new TeachingAssignment to the list  (only reached when every check passed)
    return true

## loadAssignments(file, system)
    if file does not exist: report "missing file", return
    open Scanner in try-with-resources
    while scanner has next line:
        skip blank lines and lines starting with '#'
        split on comma; if not 4 fields: count bad line, continue
        parse hours; if not a number: count bad line, continue
        employee = employeeSystem.getEmployeeById(id)
        if employee is null or not a FacultyMember: count bad line, continue
        course = system.findCourse(code); if null: count bad line, continue
        try system.assignFaculty(...)
        catch InvalidTeachingAssignmentException: count bad line (covers duplicates)
    return summary of loaded and skipped lines

public class PartTimeFaculty extends FacultyMember {
    private int sessionsTaught;
    private double sessionAllowance;

    public PartTimeFaculty() {
        super();
        this.sessionsTaught = 0;
        this.sessionAllowance = 0.0;
    }

    public PartTimeFaculty(String employeeId, String name, double baseSalary, String department,
                           String qualification, int sessionsTaught, double sessionAllowance) {
        super(employeeId, name, baseSalary, department, qualification);
        this.sessionsTaught = sessionsTaught;
        this.sessionAllowance = sessionAllowance;
    }

    public PartTimeFaculty(PartTimeFaculty other) {
        super(other);
        this.sessionsTaught = other.sessionsTaught;
        this.sessionAllowance = other.sessionAllowance;
    }

    public int getSessionsTaught() { 
        return sessionsTaught; 
    }

    public double getSessionAllowance() { 
        return sessionAllowance; 
    }

    public void setSessionsTaught(int sessionsTaught) { 
        this.sessionsTaught = sessionsTaught; 
    }

    public void setSessionAllowance(double sessionAllowance) { 
        this.sessionAllowance = sessionAllowance; 
    }

    @Override
    public double calculatePay() {
        return getBaseSalary() + sessionsTaught * sessionAllowance;
    }

    @Override
    public int getMaximumTeachingHours() {
        // Change this number to change the limit.
        return 9;
    }

    @Override
    public String toString() {
        return "PartTimeFaculty{" + super.toString() + ", sessionsTaught=" + sessionsTaught
                + ", sessionAllowance=" + sessionAllowance + "}";
    }
}

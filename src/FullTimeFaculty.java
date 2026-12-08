public class FullTimeFaculty extends FacultyMember implements BonusEligible {
    private double teachingAllowance;

    public FullTimeFaculty() {
        super();
        this.teachingAllowance = 0.0;
    }

    public FullTimeFaculty(String employeeId, String name, double baseSalary, String department, String qualification, double teachingAllowance) {
        super(employeeId, name, baseSalary, department, qualification);
        this.teachingAllowance = teachingAllowance;
    }

    public FullTimeFaculty(FullTimeFaculty other) {
        super(other);
        this.teachingAllowance = other.teachingAllowance;
    }

    public double getTeachingAllowance() { 
        return teachingAllowance; 
    }

    public void setTeachingAllowance(double teachingAllowance) {
        this.teachingAllowance = teachingAllowance;
    }

    @Override
    public double calculatePay() {
        return getBaseSalary() + teachingAllowance;
    }

    @Override
    public int getMaximumTeachingHours() {
        // Change this number to change the limit. A new type of teacher just returns its own number.
        return 18;
    }

    @Override
    public double calculateBonus() {
        return getBaseSalary() * 0.03;
    }

    @Override
    public String toString() {
        return "FullTimeFaculty{" + super.toString() + ", teachingAllowance=" + teachingAllowance + "}";
    }
}

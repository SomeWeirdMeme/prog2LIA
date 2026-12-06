/** Teaching staff. Every faculty type must say how many hours it may teach per week. */
public abstract class FacultyMember extends Employee implements TeachingEligible {
    private String qualification;

    public FacultyMember() {
        super();
        this.qualification = "None";
    }

    public FacultyMember(String employeeId, String name, double baseSalary, String department, String qualification) {
        super(employeeId, name, baseSalary, department);
        this.qualification = qualification;
    }

    public FacultyMember(FacultyMember other) {
        super(other);
        this.qualification = other.qualification;
    }

    @Override
    public abstract int getMaximumTeachingHours();

    public String getQualification() { 
        return qualification; 
    }

    public void setQualification(String qualification) { 
        this.qualification = qualification; 
    }

    @Override
    public String toString() {
        return super.toString() + ", qualification='" + qualification + "'";
    }
}

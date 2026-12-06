public class ProjectManager extends Manager implements BonusEligible {
    private String projectName;

    public ProjectManager() {
        super();
        this.projectName = "None";
    }

    public ProjectManager(String employeeId, String name, double baseSalary, String department,
                          int teamSize, String projectName) {
        super(employeeId, name, baseSalary, department, teamSize);
        this.projectName = projectName;
    }

    public ProjectManager(ProjectManager other) {
        super(other);
        this.projectName = other.projectName;
    }

    public String getProjectName() { 
        return projectName; 
    }
    public void setProjectName(String projectName) { 
        this.projectName = projectName; 
    }

    @Override
    public double calculatePay() {
        return getBaseSalary() + 250 * getTeamSize();
    }

    @Override
    public double calculateBonus() {
        return getBaseSalary() * 0.10;
    }

    @Override
    public String toString() {
        return "ProjectManager{" + super.toString() + ", projectName='" + projectName + "'}";
    }
}

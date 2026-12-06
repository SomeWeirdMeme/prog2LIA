public class DepartmentManager extends Manager implements BonusEligible {
    private double departmentAllowance;

    public DepartmentManager() {
        super();
        this.departmentAllowance = 0.0;
    }

    public DepartmentManager(String employeeId, String name, double baseSalary, String department, int teamSize, double departmentAllowance) {
        super(employeeId, name, baseSalary, department, teamSize);
        this.departmentAllowance = departmentAllowance;
    }

    public DepartmentManager(DepartmentManager other) {
        super(other);
        this.departmentAllowance = other.departmentAllowance;
    }

    public double getDepartmentAllowance() { 
        return departmentAllowance; 
    }
    
    public void setDepartmentAllowance(double departmentAllowance) {
        this.departmentAllowance = departmentAllowance;
    }

    @Override
    public double calculatePay() {
        return getBaseSalary() + departmentAllowance + 200 * getTeamSize();
    }

    @Override
    public double calculateBonus() {
        return getBaseSalary() * 0.05;
    }

    @Override
    public String toString() {
        return "DepartmentManager{" + super.toString() + ", departmentAllowance=" + departmentAllowance + "}";
    }
}

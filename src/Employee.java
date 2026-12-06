import java.util.Objects;

public abstract class Employee implements Comparable<Employee> {
    private String employeeId;
    private String name;
    private double baseSalary;
    protected String department;

    public Employee() {
        this("UNKNOWN", "Unknown", 0.0, "Unassigned");
    }

    public Employee(String employeeId, String name, double baseSalary, String department) {
        this.employeeId = employeeId;
        this.name = name;
        this.baseSalary = baseSalary;
        this.department = department;
    }

    public Employee(Employee other) {
        this(other.employeeId, other.name, other.baseSalary, other.department);
    }

    public abstract double calculatePay();

    public String getEmployeeId() {
        return employeeId;
    }

    public String getName() {
        return name;
    }

    public double getBaseSalary() {
        return baseSalary;
    }

    public String getDepartment() {
        return department;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setBaseSalary(double baseSalary) {
        this.baseSalary = baseSalary;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public void giveRaise(double amount) {
        baseSalary += amount;
    }

    public void changeDepartment(String department) {
        setDepartment(department);
    }

    @Override
    public int compareTo(Employee other) {
        return this.employeeId.compareTo(other.employeeId);
    }

    // Part 1
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Employee)) {
            return false;
        }
        Employee other = (Employee) obj;
        return Objects.equals(employeeId, other.employeeId);
    }

    // Part 1
    @Override
    public int hashCode() {
        return Objects.hash(employeeId);
    }

    @Override
    public String toString() {
        return "id='" + employeeId + "', name='" + name + "', baseSalary=" + baseSalary
                + ", department='" + department + "'";
    }
}

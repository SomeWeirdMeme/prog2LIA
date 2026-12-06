public abstract class Manager extends Employee {
    private int teamSize;

    public Manager() {
        super();
        this.teamSize = 0;
    }

    public Manager(String employeeId, String name, double baseSalary, String department, int teamSize) {
        super(employeeId, name, baseSalary, department);
        this.teamSize = teamSize;
    }

    public Manager(Manager other) {
        super(other);
        this.teamSize = other.teamSize;
    }

    public int getTeamSize() { return teamSize; }
    public void setTeamSize(int teamSize) { this.teamSize = teamSize; }

    @Override
    public String toString() {
        return super.toString() + ", teamSize=" + teamSize;
    }
}

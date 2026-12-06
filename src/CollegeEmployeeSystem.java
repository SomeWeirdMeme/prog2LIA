import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;

public class CollegeEmployeeSystem {
    private ArrayList<Employee> employees;
    // Part 2
    private HashSet<Employee> uniqueEmployees;
    // Part 3
    private HashMap<String, Employee> employeesById;

    public CollegeEmployeeSystem() {
        employees = new ArrayList<>();
        uniqueEmployees = new HashSet<>();
        employeesById = new HashMap<>();
    }

    // Part 2, Part 4, Part 7A
    public boolean addEmployee(Employee employee) {
        if (employee == null) {
            throw new InvalidEmployeeException("Employee cannot be null.");
        }
        if (employee.getEmployeeId() == null) {
            throw new InvalidEmployeeException("Employee ID cannot be null.");
        }
        if (employee.getEmployeeId().isBlank()) {
            throw new InvalidEmployeeException("Employee ID cannot be blank.");
        }
        if (uniqueEmployees.contains(employee)) {
            return false;
        }
        uniqueEmployees.add(employee);
        employees.add(employee);
        employeesById.put(employee.getEmployeeId(), employee);
        return true;
    }

    // Part 3
    public Employee getEmployeeById(String employeeId) {
        return employeesById.get(employeeId);
    }

    // Part 4
    public boolean removeEmployee(String employeeId) {
        Employee employee = employeesById.get(employeeId);
        if (employee == null) {
            return false;
        }
        employeesById.remove(employeeId);
        uniqueEmployees.remove(employee);
        employees.remove(employee);
        return true;
    }

    public boolean listContains(Employee employee) {
        return employees.contains(employee);
    }

    public boolean setContains(Employee employee) {
        return uniqueEmployees.contains(employee);
    }

    public boolean mapContains(String employeeId) {
        return employeesById.containsKey(employeeId);
    }

    public ArrayList<Employee> getEmployees() {
        return employees;
    }

    public void displayAll() {
        for (Employee e : employees) {
            System.out.println(e + " -> pay=" + e.calculatePay());
        }
    }

    public double calculateTotalPayroll() {
        double total = 0;
        for (Employee e : employees) {
            total += e.calculatePay();
        }
        return total;
    }

    // Part 5A
    public void displayEmployeesRecursive() {
        displayEmployeesRecursive(0);
    }

    private void displayEmployeesRecursive(int index) {
        if (index >= employees.size()) {
            return;
        }
        System.out.println(employees.get(index) + " -> pay=" + employees.get(index).calculatePay());
        displayEmployeesRecursive(index + 1);
    }

    // Part 5B
    public double calculateTotalPayrollRecursive() {
        return calculateTotalPayrollRecursive(0);
    }

    private double calculateTotalPayrollRecursive(int index) {
        if (index >= employees.size()) {
            return 0.0;
        }
        return employees.get(index).calculatePay() + calculateTotalPayrollRecursive(index + 1);
    }

    // Part 6
    public Employee findEmployeeRecursive(Employee target) {
        return findEmployeeRecursive(target, 0);
    }

    private Employee findEmployeeRecursive(Employee target, int index) {
        if (target == null) {
            return null;
        }
        if (index >= employees.size()) {
            return null;
        }
        if (employees.get(index).equals(target)) {
            return employees.get(index);
        }
        return findEmployeeRecursive(target, index + 1);
    }

    public ArrayList<BonusEligible> getBonusEligible() {
        ArrayList<BonusEligible> eligible = new ArrayList<>();
        for (Employee e : employees) {
            if (e instanceof BonusEligible) {
                eligible.add((BonusEligible) e);
            }
        }
        return eligible;
    }

    public void sortNatural() {
        Collections.sort(employees);
    }

    public void sortByPay() {
        Collections.sort(employees, new PayComparator());
    }
}

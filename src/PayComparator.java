import java.util.Comparator;

public class PayComparator implements Comparator<Employee> {
    @Override
    public int compare(Employee a, Employee b) {
        int byPay = Double.compare(b.calculatePay(), a.calculatePay());
        if (byPay != 0) return byPay;
        return a.getName().compareTo(b.getName());
    }
}

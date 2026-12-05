package kelas;


import java.util.List;

/**
 *
 * @author ACER
 */
public class Accountant extends Employee implements PaidLeavable {

    protected String accountingPeriod;
    protected double budgetLimit;
    protected int leaveQuota;

    public Accountant(String emp_id, String name, String department, double salary,
                      String accountingPeriod, double budgetLimit, int leaveQuota) {
        super(emp_id, name, department, salary);
        this.accountingPeriod = accountingPeriod;
        this.budgetLimit = budgetLimit;
        this.leaveQuota = leaveQuota;
    }

    public double calculatePayroll(Employee emp) {
        if (emp instanceof Freelancer) {
            // Type casting agar bisa mengakses method khusus Freelancer
            Freelancer freelancer = (Freelancer) emp;
            return freelancer.calculateContractPayment();
        } else {
            return emp.getSalary();
        }
    }

    public void generateFinancialReport(List<Employee> daftarKaryawan) {
        System.out.println("==========================================");
        System.out.println("LAPORAN KEUANGAN & PAYROLL (" + accountingPeriod + ")");
        System.out.println("Batas Anggaran: Rp " + String.format("%,.2f", budgetLimit));
        System.out.println("==========================================");

        double totalPengeluaranGaji = 0;

        for (Employee emp : daftarKaryawan) {
            emp.displayInfo();
            double totalBayar = calculatePayroll(emp);
            System.out.println("Total Dibayar: Rp " + String.format("%,.2f", totalBayar));
            System.out.println("------------------------------------------");

            totalPengeluaranGaji += totalBayar;
        }

        System.out.println("Total Pengeluaran Gaji : Rp " + String.format("%,.2f", totalPengeluaranGaji));

        if (totalPengeluaranGaji <= budgetLimit) {
            System.out.println("Status Anggaran        : AMAN (Di bawah limit)");
        } else {
            System.out.println("Status Anggaran        : OVERBUDGET (Melebihi limit!)");
        }
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("Periode Akuntan : " + accountingPeriod);
        System.out.println("Batas Anggaran  : Rp " + String.format("%,.2f", budgetLimit));
        System.out.println("Kuota Cuti      : " + leaveQuota);
    }

    @Override
    public void performDailyTask() {
        System.out.println("Akuntan " + name + " sedang memverifikasi catatan keuangan dan buku besar.");
    }

    @Override
    public String applyLeave() {
        if (this.leaveQuota > 0) {
            this.leaveQuota--;
            return "Usulan cuti berbayar " + this.name + " disetujui";
        } else {
            return "Kuota cuti berbayar " + this.name + " tidak mencukupi";
        }
    }
}
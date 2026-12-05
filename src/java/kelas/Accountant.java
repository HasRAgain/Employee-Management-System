package kelas;


import java.util.List;

/**
 *
 * @author ACER
 */
public class Accountant extends Employee implements PaidLeavable {
<<<<<<< HEAD:src/java/kelas/Accountant.java

    protected String accountingPeriod;
    protected double budgetLimit;
    protected int leaveQuota;

    public Accountant(String emp_id, String name, String department, double salary,
                      String accountingPeriod, double budgetLimit, int leaveQuota) {
=======
     
    protected String accountingPeriod;
    protected double budgetLimit;
    protected int leaveQuota;
    
    public Accountant(String emp_id, String name, String department, double salary, String accountingPeriod, double budgetLimit) {
>>>>>>> b989d6464e2457266a5e5e890b53646b9e1e3548:EmployeeManagementSystem/src/main/java/com/mycompany/employeemanagementsystem/Accountant.java
        super(emp_id, name, department, salary);
        this.accountingPeriod = accountingPeriod;
        this.budgetLimit = budgetLimit;
        this.leaveQuota = leaveQuota;
    }
<<<<<<< HEAD:src/java/kelas/Accountant.java

    public double calculatePayroll(Employee emp) {
        if (emp instanceof Freelancer) {
            // Type casting agar bisa mengakses method khusus Freelancer
            Freelancer freelancer = (Freelancer) emp;
            return freelancer.calculateContractPayment();
        } else {
            return emp.getSalary();
        }
=======
    
    public double calculatePayroll(Employee emp) {
    if (emp instanceof Freelancer) {
        // Lakukan Type Casting agar bisa mengakses method khusus Freelancer
        Freelancer freelancer = (Freelancer) emp;
        return freelancer.calculateContractPayment();
    } else {
        return emp.getSalary(); 
>>>>>>> b989d6464e2457266a5e5e890b53646b9e1e3548:EmployeeManagementSystem/src/main/java/com/mycompany/employeemanagementsystem/Accountant.java
    }

    public void generateFinancialReport(List<Employee> daftarKaryawan) {
        System.out.println("==========================================");
        System.out.println("LAPORAN KEUANGAN & PAYROLL (" + accountingPeriod + ")");
        System.out.println("Batas Anggaran: Rp " + String.format("%,.2f", budgetLimit));
        System.out.println("==========================================");

        double totalPengeluaranGaji = 0;
<<<<<<< HEAD:src/java/kelas/Accountant.java

=======
        
>>>>>>> b989d6464e2457266a5e5e890b53646b9e1e3548:EmployeeManagementSystem/src/main/java/com/mycompany/employeemanagementsystem/Accountant.java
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
<<<<<<< HEAD:src/java/kelas/Accountant.java
        super.displayInfo();
        System.out.println("Periode Akuntan : " + accountingPeriod);
        System.out.println("Batas Anggaran  : Rp " + String.format("%,.2f", budgetLimit));
        System.out.println("Kuota Cuti      : " + leaveQuota);
=======
        // Menampilkan informasi detail akuntan
        System.out.println("Nama Akuntan: " + getName());
        System.out.println("Periode Akuntan: " + accountingPeriod);
>>>>>>> b989d6464e2457266a5e5e890b53646b9e1e3548:EmployeeManagementSystem/src/main/java/com/mycompany/employeemanagementsystem/Accountant.java
    }

    @Override
    public void performDailyTask() {
<<<<<<< HEAD:src/java/kelas/Accountant.java
        System.out.println("Akuntan " + name + " sedang memverifikasi catatan keuangan dan buku besar.");
=======
        // Tugas harian seorang akuntan
        System.out.println("Akuntan sedang memverifikasi catatan keuangan dan buku besar.");
>>>>>>> b989d6464e2457266a5e5e890b53646b9e1e3548:EmployeeManagementSystem/src/main/java/com/mycompany/employeemanagementsystem/Accountant.java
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
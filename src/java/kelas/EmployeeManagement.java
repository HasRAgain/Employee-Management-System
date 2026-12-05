package kelas;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EmployeeManagement {

    public static void main(String[] args) {

        // ===== 1. Membuat objek =====
        Developer dev = new Developer("E01", "Budi", "IT", 8000000, "Java", 1);
        ProjectManager pm = new ProjectManager("E02", "Rina", "Manajemen", 12000000,
                "Aplikasi Kasir", LocalDate.of(2027, 1, 31), 12);
        Accountant acc = new Accountant("E03", "Sari", "Keuangan", 7000000,
                "Desember 2026", 100000000, 12);
        Accountant accHemat = new Accountant("E04", "Doni", "Keuangan", 7000000,
                "Desember 2026", 10000000, 12);

        FreelanceDeveloper fd = new FreelanceDeveloper("Python", "github.com/andi",
                "F01", "Andi", "IT", 5000000, 60, LocalDate.of(2027, 3, 1));
        FreelanceProjectManager fpm = new FreelanceProjectManager("F02", "Maya", "Manajemen",
                6000000, 90, LocalDate.of(2026, 6, 1), "Website Toko", "PT Maju Jaya");

        // ===== 2. Method dasar Employee (clockIn, clockOut) =====
        header("CLOCK IN / CLOCK OUT");
        dev.clockIn();
        pm.clockIn();
        dev.clockOut();
        pm.clockOut();

        // ===== 3. displayInfo & performDailyTask (polymorphism) =====
        List<Employee> semua = new ArrayList<>();
        semua.add(dev);
        semua.add(pm);
        semua.add(acc);
        semua.add(fd);
        semua.add(fpm);

        header("DISPLAY INFO SEMUA KARYAWAN");
        for (Employee e : semua) {
            e.displayInfo();
            System.out.println("------------------------------");
        }

        header("TUGAS HARIAN SEMUA KARYAWAN");
        for (Employee e : semua) {
            e.performDailyTask();
        }

        // ===== 4. PaidLeavable / applyLeave =====
        header("CUTI BERBAYAR");
        List<PaidLeavable> daftarCuti = new ArrayList<>();
        daftarCuti.add(dev);
        daftarCuti.add(pm);
        daftarCuti.add(acc);
        for (PaidLeavable p : daftarCuti) {
            System.out.println(p.applyLeave());
        }
        // Kuota Developer cuma 1, jadi pengajuan kedua ditolak
        System.out.println(dev.applyLeave());

        // ===== 5. ProjectManager =====
        header("PROJECT MANAGER");
        pm.assignProject(dev);
        pm.submitProgressionReport();

        // ===== 6. FreelanceProjectManager =====
        header("FREELANCE PROJECT MANAGER");
        fpm.assignProject(fd);
        fpm.submitProgressionReport();

        // ===== 7. FreelanceDeveloper =====
        header("FREELANCE DEVELOPER");
        fd.writeCode();
        fd.testCode();
        fd.submitDeliverable(pm);

        // ===== 8. Freelancer: kontrak =====
        header("KONTRAK FREELANCER");
        System.out.println(fd.getName() + "  : " + fd.checkContractStatus());
        System.out.println(fpm.getName() + " : " + fpm.checkContractStatus());
        System.out.println("Pembayaran kontrak " + fd.getName() + "  : Rp "
                + String.format("%,.2f", fd.calculateContractPayment()));
        System.out.println("Pembayaran kontrak " + fpm.getName() + " : Rp "
                + String.format("%,.2f", fpm.calculateContractPayment()));

        // ===== 9. Accountant: payroll & laporan keuangan =====
        header("CALCULATE PAYROLL");
        System.out.println("Payroll Budi (karyawan tetap) : Rp "
                + String.format("%,.2f", acc.calculatePayroll(dev)));
        System.out.println("Payroll Andi (freelancer)     : Rp "
                + String.format("%,.2f", acc.calculatePayroll(fd)));

        header("LAPORAN KEUANGAN (AMAN)");
        acc.generateFinancialReport(semua);

        header("LAPORAN KEUANGAN (OVERBUDGET)");
        accHemat.generateFinancialReport(semua);
    }

    // Helper kecil untuk judul bagian
    private static void header(String judul) {
        System.out.println();
        System.out.println("===== " + judul + " =====");
    }
}
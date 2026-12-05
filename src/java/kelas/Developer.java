/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package kelas;

/**
 *
 * @author ACER
 */
public class Developer extends Employee implements PaidLeavable {
    private String programmingLanguage;
    private int leaveQuota;

    public Developer(String emp_id, String name, String department, double salary,
                     String programmingLanguage, int leaveQuota) {
        super(emp_id, name, department, salary);
        this.programmingLanguage = programmingLanguage;
        this.leaveQuota = leaveQuota;
    }

    @Override
    public void performDailyTask() {
        System.out.println("Developer " + name + " sedang menulis program aplikasi");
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
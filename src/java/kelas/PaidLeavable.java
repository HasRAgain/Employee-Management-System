/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package kelas;

import java.time.LocalDate;

/**
 *
 * @author ACER
 */
<<<<<<< HEAD:src/java/kelas/PaidLeavable.java
public interface PaidLeavable {
    String applyLeave();
}
=======
public class FreelanceDeveloper extends Freelancer{
    private String programmingLanguage;
    private String portofolio;

    public FreelanceDeveloper(String programmingLanguage, String portofolio, 
            String emp_id, String name, String department, 
            double salary, int contractDuration, LocalDate contractEndDate) {
        super(emp_id, name, department, salary, contractDuration, contractEndDate);
        this.programmingLanguage = programmingLanguage;
        this.portofolio = portofolio;
    }
    
    public void writeCode() {
        System.out.println("Developer " + name
                + " telah menulis kode baru ke dalam repository");
    }

    public void testCode() {
        System.out.println("Developer " + name
                + " telah mengirimkan kode kepada tim Quality Assurance untuk melakukan tes");
    }

    public void submitDeliverable(ProjectManager PM) {
        System.out.println("Developer " + name
                + " telah mengirimkan program yang sudah di tes kepada Project Manager "
                + PM.getName());
    }

    @Override
    public void displayInfo() {
        super.displayInfo();

        System.out.println("Durasi Kontrak       : " + contractDuration + " bulan");
        System.out.println("Akhir Kontrak        : " + contractEndDate);
        System.out.println("Bahasa Pemrograman   : " + programmingLanguage);
        System.out.println("Portfolio            : " + portofolio);
    }

    @Override
    public void performDailyTask() {
        System.out.println("Developer " + name
                + " sedang menulis program aplikasi");
    }
   
}
>>>>>>> b989d6464e2457266a5e5e890b53646b9e1e3548:EmployeeManagementSystem/src/main/java/com/mycompany/employeemanagementsystem/FreelanceDeveloper.java

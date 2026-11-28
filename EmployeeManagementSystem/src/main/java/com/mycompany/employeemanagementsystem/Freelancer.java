/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.employeemanagementsystem;

/**
 *
 * @author ACER
 */

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public abstract class Freelancer extends Employee{
    protected int contractDuration;
    protected LocalDate contractEndDate;

    public Freelancer(String emp_id, String name, 
            String department, double salary,
            int contractDuration, LocalDate contractEndDate) {
        
        super(emp_id, name, department, salary);
        this.contractDuration = contractDuration;
        this.contractEndDate = contractEndDate;
    }

    public double calculateContractPayment() {
        double bulanDurasi = this.contractDuration/30.0;
        int roundedBulanDurasi = (int) Math.ceil(bulanDurasi);
        return this.salary * roundedBulanDurasi;
    }

    public String checkContractStatus() {
        if (!LocalDate.now().isAfter(contractEndDate)) {

            Locale indonesia = new Locale("id", "ID");

            DateTimeFormatter formatter =
                    DateTimeFormatter.ofPattern(
                            "EEEE, dd MMMM yyyy", indonesia);

            String tanggal = contractEndDate.format(formatter);

            return "Kontrak aktif hingga " + tanggal;

        } else {
            return "Kontrak tidak aktif";
        }
    }

    @Override
    public abstract void performDailyTask();
}

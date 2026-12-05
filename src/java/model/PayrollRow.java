package model;

import java.math.BigDecimal;

/** Satu baris payroll (dari view v_payroll). */
public class PayrollRow {

    private String empId;
    private String name;
    private String department;
    private String role;
    private BigDecimal salary;
    private BigDecimal totalPayment;
    private String contractStatus;   // null untuk karyawan tetap

    public String getEmpId() { return empId; }
    public void setEmpId(String empId) { this.empId = empId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public BigDecimal getSalary() { return salary; }
    public void setSalary(BigDecimal salary) { this.salary = salary; }
    public BigDecimal getTotalPayment() { return totalPayment; }
    public void setTotalPayment(BigDecimal totalPayment) { this.totalPayment = totalPayment; }
    public String getContractStatus() { return contractStatus; }
    public void setContractStatus(String contractStatus) { this.contractStatus = contractStatus; }

    public boolean isFreelance() {
        return role != null && role.startsWith("FREELANCE");
    }

    public boolean isContractExpired() {
        return contractStatus != null && contractStatus.contains("berakhir");
    }
}

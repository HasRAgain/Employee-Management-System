package model;

import java.math.BigDecimal;

/** Rincian pembayaran per karyawan dalam satu laporan. */
public class FinancialReportDetail {

    private String empId;
    private String name;
    private String role;
    private BigDecimal amountPaid;

    public String getEmpId() { return empId; }
    public void setEmpId(String empId) { this.empId = empId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public BigDecimal getAmountPaid() { return amountPaid; }
    public void setAmountPaid(BigDecimal amountPaid) { this.amountPaid = amountPaid; }
}

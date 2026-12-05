package model;

import java.math.BigDecimal;

/** Data akuntan untuk dropdown di form generate laporan. */
public class AccountantInfo {

    private String empId;
    private String name;
    private String accountingPeriod;
    private BigDecimal budgetLimit;

    public String getEmpId() { return empId; }
    public void setEmpId(String empId) { this.empId = empId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAccountingPeriod() { return accountingPeriod; }
    public void setAccountingPeriod(String accountingPeriod) { this.accountingPeriod = accountingPeriod; }
    public BigDecimal getBudgetLimit() { return budgetLimit; }
    public void setBudgetLimit(BigDecimal budgetLimit) { this.budgetLimit = budgetLimit; }
}

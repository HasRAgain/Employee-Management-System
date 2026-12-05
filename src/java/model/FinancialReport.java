package model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/** Header laporan keuangan (tabel financial_reports). */
public class FinancialReport {

    public static final String AMAN = "AMAN";
    public static final String OVERBUDGET = "OVERBUDGET";

    private long reportId;
    private String accountantId;
    private String accountantName;
    private String accountingPeriod;
    private BigDecimal budgetLimit;
    private BigDecimal totalExpense;
    private String budgetStatus;
    private Timestamp generatedAt;

    public long getReportId() { return reportId; }
    public void setReportId(long reportId) { this.reportId = reportId; }
    public String getAccountantId() { return accountantId; }
    public void setAccountantId(String accountantId) { this.accountantId = accountantId; }
    public String getAccountantName() { return accountantName; }
    public void setAccountantName(String accountantName) { this.accountantName = accountantName; }
    public String getAccountingPeriod() { return accountingPeriod; }
    public void setAccountingPeriod(String accountingPeriod) { this.accountingPeriod = accountingPeriod; }
    public BigDecimal getBudgetLimit() { return budgetLimit; }
    public void setBudgetLimit(BigDecimal budgetLimit) { this.budgetLimit = budgetLimit; }
    public BigDecimal getTotalExpense() { return totalExpense; }
    public void setTotalExpense(BigDecimal totalExpense) { this.totalExpense = totalExpense; }
    public String getBudgetStatus() { return budgetStatus; }
    public void setBudgetStatus(String budgetStatus) { this.budgetStatus = budgetStatus; }
    public Timestamp getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(Timestamp generatedAt) { this.generatedAt = generatedAt; }

    public boolean isOverbudget() {
        return OVERBUDGET.equals(budgetStatus);
    }

    /** Selisih anggaran: positif = sisa, negatif = kelebihan. */
    public BigDecimal getDifference() {
        return budgetLimit.subtract(totalExpense);
    }
}

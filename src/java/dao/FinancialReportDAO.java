package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import kelas.JDBC;
import model.AccountantInfo;
import model.FinancialReport;
import model.FinancialReportDetail;

/** Akses data laporan keuangan (padanan Accountant.generateFinancialReport()). */
public class FinancialReportDAO {

    public List<AccountantInfo> findAccountants() throws SQLException {
        String sql = "SELECT a.emp_id, e.name, a.accounting_period, a.budget_limit "
                   + "FROM accountants a JOIN employees e ON e.emp_id = a.emp_id "
                   + "ORDER BY a.emp_id";
        List<AccountantInfo> list = new ArrayList<>();
        try (Connection con = new JDBC().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                AccountantInfo a = new AccountantInfo();
                a.setEmpId(rs.getString("emp_id"));
                a.setName(rs.getString("name"));
                a.setAccountingPeriod(rs.getString("accounting_period"));
                a.setBudgetLimit(rs.getBigDecimal("budget_limit"));
                list.add(a);
            }
        }
        return list;
    }

    public List<FinancialReport> findAllReports() throws SQLException {
        String sql = REPORT_SELECT + " ORDER BY r.generated_at DESC, r.report_id DESC";
        List<FinancialReport> list = new ArrayList<>();
        try (Connection con = new JDBC().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapReport(rs));
            }
        }
        return list;
    }

    /** @return laporan, atau null jika id tidak ada. */
    public FinancialReport findReport(long reportId) throws SQLException {
        String sql = REPORT_SELECT + " WHERE r.report_id = ?";
        try (Connection con = new JDBC().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, reportId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapReport(rs) : null;
            }
        }
    }

    public List<FinancialReportDetail> findDetails(long reportId) throws SQLException {
        String sql = "SELECT d.emp_id, e.name, e.role, d.amount_paid "
                   + "FROM financial_report_details d JOIN employees e ON e.emp_id = d.emp_id "
                   + "WHERE d.report_id = ? ORDER BY d.emp_id";
        List<FinancialReportDetail> list = new ArrayList<>();
        try (Connection con = new JDBC().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, reportId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    FinancialReportDetail d = new FinancialReportDetail();
                    d.setEmpId(rs.getString("emp_id"));
                    d.setName(rs.getString("name"));
                    d.setRole(rs.getString("role"));
                    d.setAmountPaid(rs.getBigDecimal("amount_paid"));
                    list.add(d);
                }
            }
        }
        return list;
    }

    /**
     * Membuat laporan baru. Header + semua rincian disimpan dalam SATU transaksi:
     * jika salah satu insert gagal, semuanya dibatalkan (rollback).
     *
     * @return report_id yang baru dibuat
     * @throws IllegalArgumentException jika akuntan tidak ditemukan
     */
    public long generate(String accountantId) throws SQLException {
        try (Connection con = new JDBC().getConnection()) {
            con.setAutoCommit(false);
            try {
                // 1. Periode & batas anggaran milik akuntan
                String period;
                BigDecimal budget;
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT accounting_period, budget_limit FROM accountants WHERE emp_id = ?")) {
                    ps.setString(1, accountantId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("Akuntan tidak ditemukan: " + accountantId);
                        }
                        period = rs.getString("accounting_period");
                        budget = rs.getBigDecimal("budget_limit");
                    }
                }

                // 2. Hitung payroll semua karyawan
                List<String> ids = new ArrayList<>();
                List<BigDecimal> amounts = new ArrayList<>();
                BigDecimal total = BigDecimal.ZERO;
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT emp_id, total_payment FROM v_payroll ORDER BY emp_id");
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        BigDecimal amount = rs.getBigDecimal("total_payment");
                        ids.add(rs.getString("emp_id"));
                        amounts.add(amount);
                        total = total.add(amount);
                    }
                }

                // 3. Status anggaran: AMAN jika total <= batas (sama dengan kode Java)
                String status = total.compareTo(budget) <= 0
                        ? FinancialReport.AMAN : FinancialReport.OVERBUDGET;

                // 4. Simpan header
                long reportId;
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO financial_reports "
                      + "(accountant_id, accounting_period, budget_limit, total_expense, budget_status) "
                      + "VALUES (?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, accountantId);
                    ps.setString(2, period);
                    ps.setBigDecimal(3, budget);
                    ps.setBigDecimal(4, total);
                    ps.setString(5, status);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Gagal mengambil report_id");
                        }
                        reportId = keys.getLong(1);
                    }
                }

                // 5. Simpan rincian per karyawan
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO financial_report_details (report_id, emp_id, amount_paid) "
                      + "VALUES (?, ?, ?)")) {
                    for (int i = 0; i < ids.size(); i++) {
                        ps.setLong(1, reportId);
                        ps.setString(2, ids.get(i));
                        ps.setBigDecimal(3, amounts.get(i));
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                con.commit();
                return reportId;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // ---- helper ----
    private static final String REPORT_SELECT =
            "SELECT r.report_id, r.accountant_id, e.name AS accountant_name, r.accounting_period, "
          + "r.budget_limit, r.total_expense, r.budget_status, r.generated_at "
          + "FROM financial_reports r JOIN employees e ON e.emp_id = r.accountant_id";

    private static FinancialReport mapReport(ResultSet rs) throws SQLException {
        FinancialReport r = new FinancialReport();
        r.setReportId(rs.getLong("report_id"));
        r.setAccountantId(rs.getString("accountant_id"));
        r.setAccountantName(rs.getString("accountant_name"));
        r.setAccountingPeriod(rs.getString("accounting_period"));
        r.setBudgetLimit(rs.getBigDecimal("budget_limit"));
        r.setTotalExpense(rs.getBigDecimal("total_expense"));
        r.setBudgetStatus(rs.getString("budget_status"));
        r.setGeneratedAt(rs.getTimestamp("generated_at"));
        return r;
    }
}

package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import kelas.JDBC;
import model.PayrollRow;

/**
 * Payroll = padanan Accountant.calculatePayroll():
 *  - karyawan tetap  -> salary
 *  - freelancer      -> salary x CEIL(durasi kontrak / 30)
 * Perhitungan dilakukan di view v_payroll (lihat sql/employee_management_system.sql).
 */
public class PayrollDAO {

    /** @param type "TETAP", "FREELANCE", atau lainnya/null untuk semua. */
    public List<PayrollRow> findAll(String type) throws SQLException {
        String sql = "SELECT emp_id, name, department, role, salary, total_payment, contract_status "
                   + "FROM v_payroll";
        if ("FREELANCE".equals(type)) {
            sql += " WHERE role LIKE 'FREELANCE%'";
        } else if ("TETAP".equals(type)) {
            sql += " WHERE role NOT LIKE 'FREELANCE%'";
        }
        sql += " ORDER BY emp_id";

        List<PayrollRow> list = new ArrayList<>();
        try (Connection con = new JDBC().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                PayrollRow r = new PayrollRow();
                r.setEmpId(rs.getString("emp_id"));
                r.setName(rs.getString("name"));
                r.setDepartment(rs.getString("department"));
                r.setRole(rs.getString("role"));
                r.setSalary(rs.getBigDecimal("salary"));
                r.setTotalPayment(rs.getBigDecimal("total_payment"));
                r.setContractStatus(rs.getString("contract_status"));
                list.add(r);
            }
        }
        return list;
    }
}

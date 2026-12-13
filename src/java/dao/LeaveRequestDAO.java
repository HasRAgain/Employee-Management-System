
package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Date;

public class LeaveRequestDAO {

    private static final String URL = "jdbc:mysql://localhost:3306/employee_management_system";

    private static final String USER = "root";
    private static final String PASSWORD = "";

    public boolean submitLeave(
            String empId,
            Date startDate,
            Date endDate,
            String reason,
            int totalDays) throws SQLException {

        if (totalDays <= 0) {
            throw new IllegalArgumentException(
                    "Jumlah hari cuti harus lebih dari 0");
        }

        String updateQuota = "UPDATE employees " +
                "SET leave_quota = leave_quota - ? " +
                "WHERE emp_id = ? AND leave_quota >= ?";

        String insertRequest = "INSERT INTO leave_requests " +
                "(emp_id, start_date, end_date, reason, total_days, status) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL Driver tidak ditemukan", e);
        }

        try (Connection conn = DriverManager.getConnection(
                URL, USER, PASSWORD)) {

            conn.setAutoCommit(false);

            try {
                // mengurangi kuota cuti
                try (PreparedStatement ps = conn.prepareStatement(updateQuota)) {

                    ps.setInt(1, totalDays);
                    ps.setString(2, empId);
                    ps.setInt(3, totalDays);

                    int affectedRows = ps.executeUpdate();

                    if (affectedRows != 1) {
                        throw new SQLException(
                                "Karyawan tidak ditemukan atau kuota cuti tidak mencukupi");
                    }
                }

                // Insert pengajuan cuti
                try (PreparedStatement ps = conn.prepareStatement(insertRequest)) {

                    ps.setString(1, empId);
                    ps.setDate(2, startDate);
                    ps.setDate(3, endDate);
                    ps.setString(4, reason);
                    ps.setInt(5, totalDays);
                    ps.setString(6, "PENDING");

                    int affectedRows = ps.executeUpdate();

                    if (affectedRows != 1) {
                        throw new SQLException(
                                "Gagal menyimpan pengajuan cuti");
                    }
                }

                conn.commit();

                return true;

            } catch (SQLException e) {

                // Jika salah satu proses gagal,
                // batalkan seluruh perubahan
                try {
                    conn.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                throw e;
            }
        }
    }
}

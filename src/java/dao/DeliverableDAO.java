/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import fitur.Db;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.Deliverable;


/**
 *
 * @author Lenovo
 */
public class DeliverableDAO {

    /** Ambil riwayat deliverable yang dikirim oleh freelance developer tertentu. */
    public List<Deliverable> findByDeveloper(String developerEmpId) throws SQLException {
        List<Deliverable> list = new ArrayList<>();
        String sql = "SELECT d.deliverable_id, d.project_id, p.name AS project_name, "
                   + "d.submitted_by, dev.name AS developer_name, "
                   + "d.submitted_to, pm.name AS pm_name, "
                   + "d.submitted_at, d.description "
                   + "FROM deliverables d "
                   + "LEFT JOIN projects p ON p.project_id = d.project_id "
                   + "JOIN employees dev ON dev.emp_id = d.submitted_by "
                   + "JOIN employees pm ON pm.emp_id = d.submitted_to "
                   + "WHERE d.submitted_by = ? "
                   + "ORDER BY d.submitted_at DESC";

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, developerEmpId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Deliverable d = new Deliverable();
                    d.setDeliverableId(rs.getLong("deliverable_id"));
                    int pid = rs.getInt("project_id");
                    d.setProjectId(rs.wasNull() ? null : pid);
                    d.setProjectName(rs.getString("project_name"));
                    d.setSubmittedBy(rs.getString("submitted_by"));
                    d.setDeveloperName(rs.getString("developer_name"));
                    d.setSubmittedTo(rs.getString("submitted_to"));
                    d.setPmName(rs.getString("pm_name"));
                    d.setSubmittedAt(rs.getTimestamp("submitted_at"));
                    d.setDescription(rs.getString("description"));
                    list.add(d);
                }
            }
        }
        return list;
    }

    /** Simpan kiriman deliverable baru dari freelance developer ke PM. */
    public void insert(Deliverable d) throws SQLException {
        String sql = "INSERT INTO deliverables (project_id, submitted_by, submitted_to, description) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (d.getProjectId() != null) {
                ps.setInt(1, d.getProjectId());
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            ps.setString(2, d.getSubmittedBy());
            ps.setString(3, d.getSubmittedTo());
            ps.setString(4, d.getDescription());
            ps.executeUpdate();
        }
    }

    /** Cocokkan akun session login ke emp_id di tabel freelance_developers. */
    public String resolveFreelanceDeveloperId(String username, String fullName) throws SQLException {
        String sql = "SELECT fd.emp_id "
                   + "FROM freelance_developers fd "
                   + "JOIN employees e ON e.emp_id = fd.emp_id "
                   + "WHERE LOWER(e.emp_id) = LOWER(?) "
                   + "   OR LOWER(e.name) = LOWER(?) "
                   + "   OR LOWER(e.name) = LOWER(?) "
                   + "LIMIT 1";

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username != null ? username.trim() : "");
            ps.setString(2, username != null ? username.trim() : "");
            ps.setString(3, fullName != null ? fullName.trim() : "");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("emp_id");
                }
            }
        }
        return null;
    }

    /** Daftar Project Manager untuk pilihan tujuan di form deliverable. */
    public List<String[]> findProjectManagers() throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT pm.emp_id, e.name "
                   + "FROM project_managers pm "
                   + "JOIN employees e ON e.emp_id = pm.emp_id "
                   + "ORDER BY e.name";

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new String[]{rs.getString("emp_id"), rs.getString("name")});
            }
        }
        return list;
    }

    /** Daftar Project untuk pilihan project di form deliverable. */
    public List<String[]> findProjects() throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT project_id, name FROM projects ORDER BY name";

        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new String[]{String.valueOf(rs.getInt("project_id")), rs.getString("name")});
            }
        }
        return list;
    }
}
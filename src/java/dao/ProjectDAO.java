package dao;

import fitur.Db;
import model.Project;
import model.ProjectAssignment;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProjectDAO {

    // 1. Ambil semua proyek beserta jumlah karyawan yang di-assign
    public List<Project> findAll() throws SQLException {
        String sql = "SELECT p.*, COUNT(pa.assignment_id) AS member_count " +
                     "FROM projects p " +
                     "LEFT JOIN project_assignments pa ON p.project_id = pa.project_id " +
                     "GROUP BY p.project_id " +
                     "ORDER BY p.project_id DESC";
        List<Project> list = new ArrayList<>();
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Project p = mapProject(rs);
                p.setMemberCount(rs.getInt("member_count"));
                list.add(p);
            }
        }
        return list;
    }

    // 2. Cari satu proyek berdasarkan ID
    public Project findById(int projectId) throws SQLException {
        String sql = "SELECT * FROM projects WHERE project_id = ?";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapProject(rs);
                }
            }
        }
        return null;
    }

    // 3. Tambah proyek baru (Create)
    public boolean insert(Project p) throws SQLException {
        String sql = "INSERT INTO projects (project_name, description, start_date, end_date, budget, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getProjectName());
            ps.setString(2, p.getDescription());
            ps.setDate(3, p.getStartDate());
            ps.setDate(4, p.getEndDate());
            ps.setBigDecimal(5, p.getBudget());
            ps.setString(6, p.getStatus());
            return ps.executeUpdate() > 0;
        }
    }

    // 4. Update data proyek (Update)
    public boolean update(Project p) throws SQLException {
        String sql = "UPDATE projects SET project_name = ?, description = ?, start_date = ?, " +
                     "end_date = ?, budget = ?, status = ? WHERE project_id = ?";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getProjectName());
            ps.setString(2, p.getDescription());
            ps.setDate(3, p.getStartDate());
            ps.setDate(4, p.getEndDate());
            ps.setBigDecimal(5, p.getBudget());
            ps.setString(6, p.getStatus());
            ps.setInt(7, p.getProjectId());
            return ps.executeUpdate() > 0;
        }
    }

    // 5. Hapus proyek (Delete)
    public boolean delete(int projectId) throws SQLException {
        String sql = "DELETE FROM projects WHERE project_id = ?";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            return ps.executeUpdate() > 0;
        }
    }

    // 6. Ambil daftar karyawan yang sudah di-assign ke suatu proyek
    public List<ProjectAssignment> findAssignmentsByProject(int projectId) throws SQLException {
        String sql = "SELECT pa.assignment_id, pa.project_id, pa.emp_id, e.name AS emp_name, " +
                     "e.role AS emp_role, pa.assigned_role, pa.assigned_date " +
                     "FROM project_assignments pa " +
                     "JOIN employees e ON pa.emp_id = e.emp_id " +
                     "WHERE pa.project_id = ? " +
                     "ORDER BY pa.assigned_date DESC, e.name ASC";
        List<ProjectAssignment> list = new ArrayList<>();
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ProjectAssignment pa = new ProjectAssignment();
                    pa.setAssignmentId(rs.getInt("assignment_id"));
                    pa.setProjectId(rs.getInt("project_id"));
                    pa.setEmpId(rs.getString("emp_id"));
                    pa.setEmpName(rs.getString("emp_name"));
                    pa.setEmpDepartment(rs.getString("emp_role"));
                    pa.setAssignedRole(rs.getString("assigned_role"));
                    pa.setAssignedDate(rs.getDate("assigned_date"));
                    list.add(pa);
                }
            }
        }
        return list;
    }

    // 7. Ambil daftar karyawan yang BELUM di-assign ke proyek tersebut (untuk dropdown)
    public List<Map<String, String>> findAvailableEmployees(int projectId) throws SQLException {
        String sql = "SELECT emp_id, name, role FROM employees " +
                     "WHERE emp_id NOT IN (SELECT emp_id FROM project_assignments WHERE project_id = ?) " +
                     "ORDER BY name ASC";
        List<Map<String, String>> list = new ArrayList<>();
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, String> emp = new HashMap<>();
                    emp.put("empId", rs.getString("emp_id"));
                    emp.put("name", rs.getString("name"));
                    emp.put("role", rs.getString("role"));
                    list.add(emp);
                }
            }
        }
        return list;
    }

    // 8. Assign karyawan ke proyek
    public boolean assignEmployee(int projectId, String empId, String assignedRole) throws SQLException {
        String sql = "INSERT INTO project_assignments (project_id, emp_id, assigned_role) VALUES (?, ?, ?)";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            ps.setString(2, empId);
            ps.setString(3, assignedRole);
            return ps.executeUpdate() > 0;
        }
    }

    // 9. Hapus/unassign karyawan dari proyek
    public boolean removeAssignment(int assignmentId) throws SQLException {
        String sql = "DELETE FROM project_assignments WHERE assignment_id = ?";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, assignmentId);
            return ps.executeUpdate() > 0;
        }
    }

    private Project mapProject(ResultSet rs) throws SQLException {
        Project p = new Project();
        p.setProjectId(rs.getInt("project_id"));
        p.setProjectName(rs.getString("project_name"));
        p.setDescription(rs.getString("description"));
        p.setStartDate(rs.getDate("start_date"));
        p.setEndDate(rs.getDate("end_date"));
        p.setBudget(rs.getBigDecimal("budget"));
        p.setStatus(rs.getString("status"));
        return p;
    }
}

package fitur;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import kelas.Accountant;
import kelas.Developer;
import kelas.Employee;
import kelas.FreelanceDeveloper;
import kelas.FreelanceProjectManager;
import kelas.Freelancer;
import kelas.ProjectManager;

public class EmployeeDAO {

    public static final String ROLE_ACCOUNTANT = "ACCOUNTANT";
    public static final String ROLE_PM         = "PROJECT_MANAGER";
    public static final String ROLE_DEVELOPER  = "DEVELOPER";
    public static final String ROLE_FL_DEV     = "FREELANCE_DEVELOPER";
    public static final String ROLE_FL_PM      = "FREELANCE_PROJECT_MANAGER";

    private static final String URL =
            "jdbc:mysql://localhost:3306/employee_management_system"
            + "?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASS = "";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new ExceptionInInitializerError(ex);
        }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public List<Employee> getAll() {
        List<Employee> list = new ArrayList<>();
        String sql = "SELECT * FROM v_employee_overview ORDER BY emp_id";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Gagal mengambil data karyawan: " + ex.getMessage(), ex);
        }
        return list;
    }

    public Employee getById(String empId) {
        String sql = "SELECT * FROM v_employee_overview WHERE emp_id = ?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, empId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Gagal mengambil data karyawan: " + ex.getMessage(), ex);
        }
        return null;
    }

    private Employee mapRow(ResultSet rs) throws SQLException {
        String role   = rs.getString("role");
        String id     = rs.getString("emp_id");
        String name   = rs.getString("name");
        String dept   = rs.getString("department");
        double salary = rs.getDouble("salary");

        switch (role) {
            case ROLE_ACCOUNTANT:
                return new Accountant(id, name, dept, salary,
                        rs.getString("accounting_period"),
                        rs.getDouble("budget_limit"),
                        rs.getInt("leave_quota"));

            case ROLE_PM:
                return new ProjectManager(id, name, dept, salary,
                        rs.getString("managed_project"),
                        rs.getObject("project_deadline", LocalDate.class),
                        rs.getInt("leave_quota"));

            case ROLE_DEVELOPER:
                return new Developer(id, name, dept, salary,
                        rs.getString("programming_language"),
                        rs.getInt("leave_quota"));

            case ROLE_FL_DEV:
                return new FreelanceDeveloper(
                        rs.getString("programming_language"),
                        rs.getString("portfolio"),
                        id, name, dept, salary,
                        rs.getInt("contract_duration_days"),
                        rs.getObject("contract_end_date", LocalDate.class));

            case ROLE_FL_PM:
                return new FreelanceProjectManager(id, name, dept, salary,
                        rs.getInt("contract_duration_days"),
                        rs.getObject("contract_end_date", LocalDate.class),
                        rs.getString("managed_project"),
                        rs.getString("client_name"));

            default:
                throw new SQLException("Role tidak dikenal di database: " + role);
        }
    }

    public void insert(Employee emp) {
        Connection con = null;
        try {
            con = getConnection();
            con.setAutoCommit(false);

            int deptId = findDepartmentId(con, emp.getDepartment());

            String sql = "INSERT INTO employees (emp_id, name, department_id, salary, role) "
                       + "VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, emp.getEmpId());
                ps.setString(2, emp.getName());
                ps.setInt(3, deptId);
                ps.setDouble(4, emp.getSalary());
                ps.setString(5, roleOf(emp));
                ps.executeUpdate();
            }

            insertSubtype(con, emp);
            con.commit();

        } catch (SQLException ex) {
            rollback(con);
            if (ex.getErrorCode() == 1062) { // duplicate entry
                throw new IllegalArgumentException("ID '" + emp.getEmpId() + "' sudah dipakai");
            }
            throw new RuntimeException("Gagal menyimpan karyawan: " + ex.getMessage(), ex);
        } catch (RuntimeException ex) {
            rollback(con);
            throw ex;
        } finally {
            close(con);
        }
    }

    private void insertSubtype(Connection con, Employee emp) throws SQLException {
        if (emp instanceof Accountant) {
            Accountant a = (Accountant) emp;
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO accountants (emp_id, accounting_period, budget_limit, leave_quota) "
                    + "VALUES (?, ?, ?, ?)")) {
                ps.setString(1, a.getEmpId());
                ps.setString(2, a.getAccountingPeriod());
                ps.setDouble(3, a.getBudgetLimit());
                ps.setInt(4, a.getLeaveQuota());
                ps.executeUpdate();
            }

        } else if (emp instanceof ProjectManager) {
            ProjectManager p = (ProjectManager) emp;
            Integer projectId = findOrCreateProject(con, p.getManagedProject(), p.getProjectDeadline());
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO project_managers (emp_id, project_id, leave_quota) VALUES (?, ?, ?)")) {
                ps.setString(1, p.getEmpId());
                setInt(ps, 2, projectId);
                ps.setInt(3, p.getLeaveQuota());
                ps.executeUpdate();
            }

        } else if (emp instanceof Developer) {
            Developer d = (Developer) emp;
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO developers (emp_id, programming_language, leave_quota) VALUES (?, ?, ?)")) {
                ps.setString(1, d.getEmpId());
                ps.setString(2, d.getProgrammingLanguage());
                ps.setInt(3, d.getLeaveQuota());
                ps.executeUpdate();
            }

        } else if (emp instanceof FreelanceDeveloper) {
            FreelanceDeveloper fd = (FreelanceDeveloper) emp;
            insertFreelancer(con, fd);
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO freelance_developers (emp_id, programming_language, portfolio) "
                    + "VALUES (?, ?, ?)")) {
                ps.setString(1, fd.getEmpId());
                ps.setString(2, fd.getProgrammingLanguage());
                ps.setString(3, fd.getPortofolio());
                ps.executeUpdate();
            }

        } else if (emp instanceof FreelanceProjectManager) {
            FreelanceProjectManager fpm = (FreelanceProjectManager) emp;
            insertFreelancer(con, fpm);
            Integer projectId = findOrCreateProject(con, fpm.getManagedProject(), null);
            Integer clientId  = findOrCreateClient(con, fpm.getClientName());
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO freelance_project_managers (emp_id, project_id, client_id) "
                    + "VALUES (?, ?, ?)")) {
                ps.setString(1, fpm.getEmpId());
                setInt(ps, 2, projectId);
                setInt(ps, 3, clientId);
                ps.executeUpdate();
            }

        } else {
            throw new IllegalArgumentException("Jenis karyawan tidak dikenal");
        }
    }

    private void insertFreelancer(Connection con, Freelancer f) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO freelancers (emp_id, contract_duration_days, contract_end_date) "
                + "VALUES (?, ?, ?)")) {
            ps.setString(1, f.getEmpId());
            ps.setInt(2, f.getContractDuration());
            setDate(ps, 3, f.getContractEndDate());
            ps.executeUpdate();
        }
    }

    public void update(Employee emp) {
        Connection con = null;
        try {
            con = getConnection();
            con.setAutoCommit(false);

            int deptId = findDepartmentId(con, emp.getDepartment());

            int rows;
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE employees SET name = ?, department_id = ?, salary = ? WHERE emp_id = ?")) {
                ps.setString(1, emp.getName());
                ps.setInt(2, deptId);
                ps.setDouble(3, emp.getSalary());
                ps.setString(4, emp.getEmpId());
                rows = ps.executeUpdate();
            }
            if (rows == 0) {
                throw new IllegalArgumentException("Karyawan dengan ID '" + emp.getEmpId() + "' tidak ditemukan");
            }

            updateSubtype(con, emp);
            con.commit();

        } catch (SQLException ex) {
            rollback(con);
            throw new RuntimeException("Gagal mengubah karyawan: " + ex.getMessage(), ex);
        } catch (RuntimeException ex) {
            rollback(con);
            throw ex;
        } finally {
            close(con);
        }
    }

    private void updateSubtype(Connection con, Employee emp) throws SQLException {
        if (emp instanceof Accountant) {
            Accountant a = (Accountant) emp;
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE accountants SET accounting_period = ?, budget_limit = ?, leave_quota = ? "
                    + "WHERE emp_id = ?")) {
                ps.setString(1, a.getAccountingPeriod());
                ps.setDouble(2, a.getBudgetLimit());
                ps.setInt(3, a.getLeaveQuota());
                ps.setString(4, a.getEmpId());
                ps.executeUpdate();
            }

        } else if (emp instanceof ProjectManager) {
            ProjectManager p = (ProjectManager) emp;
            Integer projectId = findOrCreateProject(con, p.getManagedProject(), p.getProjectDeadline());
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE project_managers SET project_id = ?, leave_quota = ? WHERE emp_id = ?")) {
                setInt(ps, 1, projectId);
                ps.setInt(2, p.getLeaveQuota());
                ps.setString(3, p.getEmpId());
                ps.executeUpdate();
            }

        } else if (emp instanceof Developer) {
            Developer d = (Developer) emp;
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE developers SET programming_language = ?, leave_quota = ? WHERE emp_id = ?")) {
                ps.setString(1, d.getProgrammingLanguage());
                ps.setInt(2, d.getLeaveQuota());
                ps.setString(3, d.getEmpId());
                ps.executeUpdate();
            }

        } else if (emp instanceof FreelanceDeveloper) {
            FreelanceDeveloper fd = (FreelanceDeveloper) emp;
            updateFreelancer(con, fd);
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE freelance_developers SET programming_language = ?, portfolio = ? "
                    + "WHERE emp_id = ?")) {
                ps.setString(1, fd.getProgrammingLanguage());
                ps.setString(2, fd.getPortofolio());
                ps.setString(3, fd.getEmpId());
                ps.executeUpdate();
            }

        } else if (emp instanceof FreelanceProjectManager) {
            FreelanceProjectManager fpm = (FreelanceProjectManager) emp;
            updateFreelancer(con, fpm);
            Integer projectId = findOrCreateProject(con, fpm.getManagedProject(), null);
            Integer clientId  = findOrCreateClient(con, fpm.getClientName());
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE freelance_project_managers SET project_id = ?, client_id = ? "
                    + "WHERE emp_id = ?")) {
                setInt(ps, 1, projectId);
                setInt(ps, 2, clientId);
                ps.setString(3, fpm.getEmpId());
                ps.executeUpdate();
            }

        } else {
            throw new IllegalArgumentException("Jenis karyawan tidak dikenal");
        }
    }

    private void updateFreelancer(Connection con, Freelancer f) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "UPDATE freelancers SET contract_duration_days = ?, contract_end_date = ? "
                + "WHERE emp_id = ?")) {
            ps.setInt(1, f.getContractDuration());
            setDate(ps, 2, f.getContractEndDate());
            ps.setString(3, f.getEmpId());
            ps.executeUpdate();
        }
    }

    public void delete(String empId) {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM employees WHERE emp_id = ?")) {
            ps.setString(1, empId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Gagal menghapus karyawan: " + ex.getMessage(), ex);
        }
    }

    private int findDepartmentId(Connection con, String name) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT department_id FROM departments WHERE name = ?")) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new IllegalArgumentException("Departemen '" + name + "' tidak ada di data master");
    }

    private Integer findOrCreateProject(Connection con, String name, LocalDate deadline)
            throws SQLException {
        if (name == null || name.trim().isEmpty()) {
            return null;
        }
        Integer id = null;
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT project_id FROM projects WHERE name = ?")) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    id = rs.getInt(1);
                }
            }
        }
        if (id == null) {
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO projects (name, deadline) VALUES (?, ?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, name);
                setDate(ps, 2, deadline);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        id = keys.getInt(1);
                    }
                }
            }
        } else if (deadline != null) {
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE projects SET deadline = ? WHERE project_id = ?")) {
                setDate(ps, 1, deadline);
                ps.setInt(2, id);
                ps.executeUpdate();
            }
        }
        return id;
    }

    private Integer findOrCreateClient(Connection con, String name) throws SQLException {
        if (name == null || name.trim().isEmpty()) {
            return null;
        }
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT client_id FROM clients WHERE name = ?")) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO clients (name) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return null;
    }

    private static String roleOf(Employee emp) {
        if (emp instanceof Accountant)              return ROLE_ACCOUNTANT;
        if (emp instanceof ProjectManager)          return ROLE_PM;
        if (emp instanceof Developer)               return ROLE_DEVELOPER;
        if (emp instanceof FreelanceDeveloper)      return ROLE_FL_DEV;
        if (emp instanceof FreelanceProjectManager) return ROLE_FL_PM;
        throw new IllegalArgumentException("Jenis karyawan tidak dikenal");
    }

    private static void setInt(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.INTEGER);
        } else {
            ps.setInt(index, value);
        }
    }

    private static void setDate(PreparedStatement ps, int index, LocalDate value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.DATE);
        } else {
            ps.setDate(index, Date.valueOf(value));
        }
    }

    private static void rollback(Connection con) {
        if (con != null) {
            try {
                con.rollback();
            } catch (SQLException ignored) {
            }
        }
    }

    private static void close(Connection con) {
        if (con != null) {
            try {
                con.close();
            } catch (SQLException ignored) {
            }
        }
    }
}
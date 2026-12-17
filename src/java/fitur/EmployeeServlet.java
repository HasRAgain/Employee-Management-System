package fitur;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import kelas.Accountant;
import kelas.Developer;
import kelas.Employee;
import dao.EmployeeDAO;
import kelas.FreelanceDeveloper;
import kelas.FreelanceProjectManager;
import kelas.ProjectManager;

import dao.EmployeeDAO;

@WebServlet("/employee")
public class EmployeeServlet extends HttpServlet {

    private static final String VIEW_LIST   = "/WEB-INF/views/karyawan/employee-list.jsp";
    private static final String VIEW_DETAIL = "/WEB-INF/views/karyawan/employee-detail.jsp";
    private static final String VIEW_FORM   = "/WEB-INF/views/karyawan/employee-form.jsp";

    public static final String ROLE_ACCOUNTANT = "ACCOUNTANT";
    public static final String ROLE_PM         = "PROJECT_MANAGER";
    public static final String ROLE_DEVELOPER  = "DEVELOPER";
    public static final String ROLE_FL_DEV     = "FREELANCE_DEVELOPER";
    public static final String ROLE_FL_PM      = "FREELANCE_PROJECT_MANAGER";

    private final EmployeeDAO dao = new EmployeeDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        if (action == null) action = "list";

        if ("detail".equals(action)) {
            showDetail(request, response);
        } else if ("new".equals(action)) {
            showNewForm(request, response);
        } else if ("edit".equals(action)) {
            showEditForm(request, response);
        } else {
            showList(request, response);
        }
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Employee> employees = dao.getAll();
        request.setAttribute("employees", employees);
        request.getRequestDispatcher(VIEW_LIST).forward(request, response);
    }

    private void showDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Employee emp = dao.getById(request.getParameter("id"));
        if (emp == null) {
            response.sendRedirect(request.getContextPath() + "/employee");
            return;
        }
        request.setAttribute("employee", emp);
        request.setAttribute("role", roleOf(emp));
        request.getRequestDispatcher(VIEW_DETAIL).forward(request, response);
    }

    private void showNewForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Form kosong; role default Accountant
        request.setAttribute("role", ROLE_ACCOUNTANT);
        request.getRequestDispatcher(VIEW_FORM).forward(request, response);
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Employee emp = dao.getById(request.getParameter("id"));
        if (emp == null) {
            response.sendRedirect(request.getContextPath() + "/employee");
            return;
        }
        request.setAttribute("employee", emp);
        request.setAttribute("role", roleOf(emp));
        request.setAttribute("editMode", true);
        request.getRequestDispatcher(VIEW_FORM).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");

        if ("delete".equals(action)) {
            dao.delete(request.getParameter("id"));
            response.sendRedirect(request.getContextPath() + "/employee");
        } else if ("save".equals(action)) {
            save(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/employee");
        }
    }

    private void save(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        boolean editMode = "true".equals(request.getParameter("editMode"));
        String role = request.getParameter("role");

        try {
            Employee emp = buildEmployee(request, role);

            if (editMode) {
                dao.update(emp);
            } else {
                dao.insert(emp);
            }
            response.sendRedirect(request.getContextPath() + "/employee");

        } catch (IllegalArgumentException | DateTimeParseException e) {
            // Input salah: kembali ke form, pertahankan isian
            request.setAttribute("error", "Data tidak valid: " + e.getMessage());
            request.setAttribute("role", role);
            request.setAttribute("editMode", editMode);
            request.setAttribute("param", request.getParameterMap());
            request.getRequestDispatcher(VIEW_FORM).forward(request, response);
        }
    }

    private Employee buildEmployee(HttpServletRequest req, String role) {
        if (role == null) throw new IllegalArgumentException("Role belum dipilih");

        // Field umum Employee
        String id         = required(req, "empId", "ID");
        String name       = required(req, "name", "Nama");
        String department = required(req, "department", "Departemen");
        double salary     = Double.parseDouble(required(req, "salary", "Gaji"));
        if (salary < 0) throw new IllegalArgumentException("Gaji tidak boleh negatif");

        switch (role) {
            case ROLE_ACCOUNTANT:
                return new Accountant(id, name, department, salary,
                        required(req, "accountingPeriod", "Periode akuntansi"),
                        Double.parseDouble(required(req, "budgetLimit", "Batas anggaran")),
                        Integer.parseInt(required(req, "leaveQuota", "Kuota cuti")));

            case ROLE_PM:
                return new ProjectManager(id, name, department, salary,
                        required(req, "managedProject", "Proyek"),
                        LocalDate.parse(required(req, "projectDeadline", "Deadline proyek")),
                        Integer.parseInt(required(req, "leaveQuota", "Kuota cuti")));

            case ROLE_DEVELOPER:
                return new Developer(id, name, department, salary,
                        required(req, "programmingLanguage", "Bahasa pemrograman"),
                        Integer.parseInt(required(req, "leaveQuota", "Kuota cuti")));

            case ROLE_FL_DEV:
                return new FreelanceDeveloper(
                        required(req, "programmingLanguage", "Bahasa pemrograman"),
                        required(req, "portofolio", "Portofolio"),
                        id, name, department, salary,
                        Integer.parseInt(required(req, "contractDuration", "Durasi kontrak")),
                        LocalDate.parse(required(req, "contractEndDate", "Akhir kontrak")));

            case ROLE_FL_PM:
                return new FreelanceProjectManager(id, name, department, salary,
                        Integer.parseInt(required(req, "contractDuration", "Durasi kontrak")),
                        LocalDate.parse(required(req, "contractEndDate", "Akhir kontrak")),
                        required(req, "managedProject", "Proyek"),
                        required(req, "clientName", "Nama klien"));

            default:
                throw new IllegalArgumentException("Role tidak dikenal: " + role);
        }
    }

    private String required(HttpServletRequest req, String param, String label) {
        String v = req.getParameter(param);
        if (v == null || v.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " wajib diisi");
        }
        return v.trim();
    }

    private String roleOf(Employee emp) {
        if (emp instanceof Accountant)              return ROLE_ACCOUNTANT;
        if (emp instanceof ProjectManager)          return ROLE_PM;
        if (emp instanceof Developer)               return ROLE_DEVELOPER;
        if (emp instanceof FreelanceDeveloper)      return ROLE_FL_DEV;
        if (emp instanceof FreelanceProjectManager) return ROLE_FL_PM;
        return "";
    }
}

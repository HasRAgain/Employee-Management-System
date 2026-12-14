/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package fitur;

import dao.DeliverableDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import model.Deliverable;

/**
 *
 * @author Lenovo
/**
 * GET  /deliverables -> form kirim deliverable + riwayat kiriman
 * POST /deliverables -> simpan deliverable ke PM, lalu redirect
 */
@WebServlet("/deliverables")
public class DeliverableServlet extends HttpServlet {

    private final DeliverableDAO dao = new DeliverableDAO();

    /** Batasi akses hanya untuk role FREELANCE_DEVELOPER. */
    private boolean isFreelanceDeveloper(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) return false;
        Object roleObj = session.getAttribute(LoginServlet.ATTR_ROLE);
        return roleObj != null && "FREELANCE_DEVELOPER".equalsIgnoreCase(roleObj.toString().trim());
    }

    /** Ambil emp_id milik freelance developer yang sedang login. */
    private String resolveDeveloperEmpId(HttpServletRequest req) throws SQLException {
        HttpSession session = req.getSession(false);
        if (session == null) return null;
        String username = (String) session.getAttribute(LoginServlet.ATTR_USERNAME);
        String fullName = (String) session.getAttribute(LoginServlet.ATTR_FULL_NAME);
        return dao.resolveFreelanceDeveloperId(username, fullName);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!isFreelanceDeveloper(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Akses ditolak: hanya Freelance Developer yang dapat mengakses halaman ini.");
            return;
        }
        try {
            showList(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Gagal mengakses database", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!isFreelanceDeveloper(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Akses ditolak.");
            return;
        }

        req.setCharacterEncoding("UTF-8");
        String projectIdStr = req.getParameter("projectId");
        String submittedTo = req.getParameter("submittedTo");
        String description = req.getParameter("description");

        try {
            String developerEmpId = resolveDeveloperEmpId(req);
            if (developerEmpId == null) {
                req.setAttribute("error", "Akun login tidak terhubung dengan data Freelance Developer di database.");
                showList(req, resp);
                return;
            }

            if (submittedTo == null || submittedTo.trim().isEmpty()) {
                req.setAttribute("error", "Pilih Project Manager tujuan terlebih dahulu.");
                showList(req, resp);
                return;
            }

            if (description == null || description.trim().isEmpty()) {
                req.setAttribute("error", "Deskripsi deliverable wajib diisi.");
                showList(req, resp);
                return;
            }

            Integer projectId = null;
            if (projectIdStr != null && !projectIdStr.trim().isEmpty()) {
                projectId = Integer.parseInt(projectIdStr.trim());
            }

            Deliverable d = new Deliverable();
            d.setProjectId(projectId);
            d.setSubmittedBy(developerEmpId);
            d.setSubmittedTo(submittedTo.trim());
            d.setDescription(description.trim());

            dao.insert(d);
            resp.sendRedirect(req.getContextPath() + "/deliverables");
        } catch (NumberFormatException e) {
            req.setAttribute("error", "Project tidak valid.");
            forwardListSafe(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Gagal menyimpan deliverable", e);
        }
    }

    private void showList(HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, ServletException, IOException {
        String developerEmpId = resolveDeveloperEmpId(req);
        req.setAttribute("developerEmpId", developerEmpId);
        req.setAttribute("projects", dao.findProjects());
        req.setAttribute("projectManagers", dao.findProjectManagers());
        if (developerEmpId != null) {
            req.setAttribute("deliverables", dao.findByDeveloper(developerEmpId));
        }
        req.getRequestDispatcher("/WEB-INF/views/deliverable/deliverable.jsp")
           .forward(req, resp);
    }

    private void forwardListSafe(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            showList(req, resp);
        } catch (SQLException ex) {
            throw new ServletException("Gagal mengakses database", ex);
        }
    }
}
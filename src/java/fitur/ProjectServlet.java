package fitur;

import dao.ProjectDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Project;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet(name = "ProjectServlet", urlPatterns = {"/projects"})
public class ProjectServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(ProjectServlet.class.getName());
    private final ProjectDAO projectDAO = new ProjectDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) action = "list";

        try {
            switch (action) {
                case "new":
                    request.getRequestDispatcher("/WEB-INF/views/Projectform.jsp").forward(request, response);
                    break;

                case "edit": {
                    int id = Integer.parseInt(request.getParameter("id"));
                    Project project = projectDAO.findById(id);
                    request.setAttribute("project", project);
                    request.getRequestDispatcher("/WEB-INF/views/Projectform.jsp").forward(request, response);
                    break;
                }

                case "delete": {
                    int id = Integer.parseInt(request.getParameter("id"));
                    projectDAO.delete(id);
                    response.sendRedirect(request.getContextPath() + "/projects?msg=deleted");
                    break;
                }

                case "assign": {
                    int id = Integer.parseInt(request.getParameter("id"));
                    Project project = projectDAO.findById(id);
                    request.setAttribute("project", project);
                    request.setAttribute("assignments", projectDAO.findAssignmentsByProject(id));
                    request.setAttribute("availableEmployees", projectDAO.findAvailableEmployees(id));
                    request.getRequestDispatcher("/WEB-INF/views/ProjectAssign.jsp").forward(request, response);
                    break;
                }

                case "unassign": {
                    int assignmentId = Integer.parseInt(request.getParameter("assignmentId"));
                    int projectId = Integer.parseInt(request.getParameter("projectId"));
                    projectDAO.removeAssignment(assignmentId);
                    response.sendRedirect(request.getContextPath() + "/projects?action=assign&id=" + projectId + "&msg=removed");
                    break;
                }

                default: {
                    request.setAttribute("projects", projectDAO.findAll());
                    request.getRequestDispatcher("/WEB-INF/views/Projectlist.jsp").forward(request, response);
                    break;
                }
            }
        } catch (SQLException | NumberFormatException e) {
            LOG.log(Level.SEVERE, "Error on ProjectServlet GET", e);
            throw new ServletException("Gagal memproses permintaan proyek: " + e.getMessage(), e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");

        try {
            if ("save".equals(action)) {
                String idParam = request.getParameter("projectId");
                Project p = new Project();
                p.setProjectName(request.getParameter("projectName"));
                p.setDescription(request.getParameter("description"));

                String startStr = request.getParameter("startDate");
                String endStr = request.getParameter("endDate");
                p.setStartDate((startStr != null && !startStr.isEmpty()) ? Date.valueOf(startStr) : null);
                p.setEndDate((endStr != null && !endStr.isEmpty()) ? Date.valueOf(endStr) : null);

                String budgetStr = request.getParameter("budget");
                p.setBudget((budgetStr != null && !budgetStr.isEmpty()) ? new BigDecimal(budgetStr) : BigDecimal.ZERO);
                p.setStatus(request.getParameter("status"));

                if (idParam == null || idParam.isEmpty()) {
                    projectDAO.insert(p);
                    response.sendRedirect(request.getContextPath() + "/projects?msg=created");
                } else {
                    p.setProjectId(Integer.parseInt(idParam));
                    projectDAO.update(p);
                    response.sendRedirect(request.getContextPath() + "/projects?msg=updated");
                }

            } else if ("assignMember".equals(action)) {
                int projectId = Integer.parseInt(request.getParameter("projectId"));
                String empId = request.getParameter("empId");
                String assignedRole = request.getParameter("assignedRole");

                projectDAO.assignEmployee(projectId, empId, assignedRole);
                response.sendRedirect(request.getContextPath() + "/projects?action=assign&id=" + projectId + "&msg=assigned");
            }
        } catch (SQLException | IllegalArgumentException e) {
            LOG.log(Level.SEVERE, "Error on ProjectServlet POST", e);
            throw new ServletException("Gagal menyimpan data proyek: " + e.getMessage(), e);
        }
    }
}
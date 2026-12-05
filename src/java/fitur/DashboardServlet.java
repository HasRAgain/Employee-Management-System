package fitur;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Landing page after login. Access is enforced by AuthFilter. */
@WebServlet(name = "DashboardServlet", urlPatterns = {"/dashboard"})
public class DashboardServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(DashboardServlet.class.getName());
    private static final String VIEW = "/WEB-INF/views/dashboard.jsp";

    private static final String STATS_SQL
            = "SELECT COUNT(*) AS total, COUNT(DISTINCT department_id) AS departments, "
            + "COALESCE(SUM(salary), 0) AS payroll FROM employees";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try (Connection con = Db.getConnection();
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery(STATS_SQL)) {
            if (rs.next()) {
                NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
                rupiah.setMaximumFractionDigits(0);
                request.setAttribute("totalEmployees", rs.getInt("total"));
                request.setAttribute("totalDepartments", rs.getInt("departments"));
                request.setAttribute("totalPayroll", rupiah.format(rs.getDouble("payroll")));
            }
        } catch (SQLException e) {
            // The dashboard still renders; it just shows a warning instead of the numbers.
            LOG.log(Level.WARNING, "Could not load dashboard statistics", e);
            request.setAttribute("statsError", Boolean.TRUE);
        }

        HttpSession session = request.getSession(false);
        request.setAttribute("sessionMinutes", session == null ? 0 : session.getMaxInactiveInterval() / 60);
        request.setAttribute("today",
                DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH).format(LocalDate.now()));

        request.getRequestDispatcher(VIEW).forward(request, response);
    }
}

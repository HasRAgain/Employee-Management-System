package servlet;

import dao.PayrollDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import model.PayrollRow;

/**
 * GET /payroll[?type=ALL|TETAP|FREELANCE]
 * Menampilkan payroll semua karyawan beserta status kontrak freelancer.
 */
@WebServlet("/payroll")
public class PayrollServlet extends HttpServlet {

    private final PayrollDAO dao = new PayrollDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String type = req.getParameter("type");
        if (!"TETAP".equals(type) && !"FREELANCE".equals(type)) {
            type = "ALL";
        }
        try {
            List<PayrollRow> rows = dao.findAll(type);
            BigDecimal total = BigDecimal.ZERO;
            for (PayrollRow r : rows) {
                total = total.add(r.getTotalPayment());
            }
            req.setAttribute("rows", rows);
            req.setAttribute("total", total);
            req.setAttribute("type", type);
            req.getRequestDispatcher("/WEB-INF/views/payroll/payroll.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Gagal mengambil data payroll", e);
        }
    }
}

package servlet;

import dao.FinancialReportDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import model.FinancialReport;

/**
 * GET  /reports/financial                 -> form generate + riwayat laporan
 * GET  /reports/financial?action=view&id= -> detail satu laporan
 * POST /reports/financial (accountantId)  -> generate laporan, lalu redirect ke detail
 *
 * TODO (setelah login dari Orang 1 jadi): batasi akses hanya untuk akuntan/admin,
 * dan isi accountantId dari akun yang login, bukan dari dropdown.
 */
@WebServlet("/reports/financial")
public class FinancialReportServlet extends HttpServlet {

    private final FinancialReportDAO dao = new FinancialReportDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            if ("view".equals(req.getParameter("action"))) {
                showDetail(req, resp);
            } else {
                showList(req, resp);
            }
        } catch (SQLException e) {
            throw new ServletException("Gagal mengakses database", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String accountantId = req.getParameter("accountantId");
        try {
            if (accountantId == null || accountantId.trim().isEmpty()) {
                req.setAttribute("error", "Pilih akuntan terlebih dahulu.");
                showList(req, resp);
                return;
            }
            long reportId = dao.generate(accountantId.trim());
            // Post-Redirect-Get agar refresh tidak membuat laporan ganda
            resp.sendRedirect(req.getContextPath() + "/reports/financial?action=view&id=" + reportId);
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            try {
                showList(req, resp);
            } catch (SQLException ex) {
                throw new ServletException("Gagal mengakses database", ex);
            }
        } catch (SQLException e) {
            throw new ServletException("Gagal membuat laporan keuangan", e);
        }
    }

    private void showList(HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, ServletException, IOException {
        req.setAttribute("accountants", dao.findAccountants());
        req.setAttribute("reports", dao.findAllReports());
        req.getRequestDispatcher("/WEB-INF/views/report/financial-report.jsp").forward(req, resp);
    }

    private void showDetail(HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, ServletException, IOException {
        long id;
        try {
            id = Long.parseLong(req.getParameter("id"));
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID laporan tidak valid");
            return;
        }
        FinancialReport report = dao.findReport(id);
        if (report == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Laporan tidak ditemukan");
            return;
        }
        req.setAttribute("report", report);
        req.setAttribute("details", dao.findDetails(id));
        req.getRequestDispatcher("/WEB-INF/views/report/financial-report-detail.jsp").forward(req, resp);
    }
}

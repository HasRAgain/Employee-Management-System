
package fitur;

import dao.LeaveRequestDAO;
import java.io.IOException;
import java.sql.Date;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/apply-leave")
public class ApplyLeaveServlet extends HttpServlet {

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        LeaveRequestDAO dao = new LeaveRequestDAO();

        try {
            boolean success = dao.submitLeave(
                    request.getParameter("emp_id"),
                    Date.valueOf(request.getParameter("start_date")),
                    Date.valueOf(request.getParameter("end_date")),
                    request.getParameter("reason"),
                    Integer.parseInt(request.getParameter("total_days")));

            if (success) {
                request.setAttribute(
                        "message",
                        "Pengajuan cuti berhasil disimpan!");
            }

        } catch (Exception e) {
            request.setAttribute("error", e.getMessage());
        }

        request.getRequestDispatcher("/leave.jsp")
                .forward(request, response);
    }
}

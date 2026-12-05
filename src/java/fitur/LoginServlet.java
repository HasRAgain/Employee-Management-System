package fitur;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Shows the login form (GET) and checks the credentials (POST). */
@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends HttpServlet {

    // Session attribute names (also used by AuthFilter and the JSPs).
    public static final String ATTR_USER_ID = "userId";
    public static final String ATTR_USERNAME = "username";
    public static final String ATTR_FULL_NAME = "fullName";
    public static final String ATTR_ROLE = "role";
    /** Set by AuthFilter: the page the visitor originally asked for. */
    public static final String ATTR_NEXT = "redirectAfterLogin";

    private static final Logger LOG = Logger.getLogger(LoginServlet.class.getName());
    private static final String LOGIN_VIEW = "/WEB-INF/views/login.jsp";
    private static final int SESSION_TIMEOUT_SECONDS = 30 * 60;
    private static final int MAX_USERNAME_LENGTH = 50;
    private static final int MAX_PASSWORD_LENGTH = 128;

    private static final String FIND_USER_SQL
            = "SELECT id, username, password_hash, full_name, role "
            + "FROM users WHERE username = ? AND is_active = 1";

    private record AuthUser(int id, String username, String fullName, String role) {
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (AuthFilter.isLoggedIn(request)) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }
        request.getRequestDispatcher(LOGIN_VIEW).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String username = request.getParameter("username");
        String password = request.getParameter("password");
        username = username == null ? "" : username.trim();

        if (username.isEmpty() || password == null || password.isEmpty()) {
            showLogin(request, response, "Please enter your username and password.", username,
                    HttpServletResponse.SC_OK);
            return;
        }
        if (username.length() > MAX_USERNAME_LENGTH || password.length() > MAX_PASSWORD_LENGTH) {
            showLogin(request, response, "Invalid username or password.", username, HttpServletResponse.SC_OK);
            return;
        }

        AuthUser user;
        try {
            user = authenticate(username, password);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Login failed because of a database error", e);
            showLogin(request, response, "The service is temporarily unavailable. Please try again later.",
                    username, HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            return;
        }

        if (user == null) {
            // Same message for "no such user" and "wrong password" so attackers can't tell which.
            showLogin(request, response, "Invalid username or password.", username, HttpServletResponse.SC_OK);
            return;
        }

        // Success. Grab the saved target, then start a brand-new session (prevents session fixation).
        HttpSession old = request.getSession(false);
        String next = old == null ? null : safeNext((String) old.getAttribute(ATTR_NEXT));
        if (old != null) {
            old.invalidate();
        }

        HttpSession session = request.getSession(true);
        session.setMaxInactiveInterval(SESSION_TIMEOUT_SECONDS);
        session.setAttribute(ATTR_USER_ID, user.id());
        session.setAttribute(ATTR_USERNAME, user.username());
        session.setAttribute(ATTR_FULL_NAME, user.fullName());
        session.setAttribute(ATTR_ROLE, user.role());

        // Post/Redirect/Get so refreshing the page doesn't re-submit the form.
        response.sendRedirect(request.getContextPath() + (next != null ? next : "/dashboard"));
    }

    /** Returns the user if the credentials are valid, otherwise null. */
    private AuthUser authenticate(String username, String password) throws SQLException {
        try (Connection con = Db.getConnection();
                PreparedStatement ps = con.prepareStatement(FIND_USER_SQL)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    PasswordUtil.dummyVerify(password);
                    return null;
                }
                if (!PasswordUtil.verify(password, rs.getString("password_hash"))) {
                    return null;
                }
                return new AuthUser(rs.getInt("id"), rs.getString("username"),
                        rs.getString("full_name"), rs.getString("role"));
            }
        }
    }

    private void showLogin(HttpServletRequest request, HttpServletResponse response,
            String error, String username, int status) throws ServletException, IOException {
        request.setAttribute("error", error);
        request.setAttribute("formUsername", username); // escaped with <c:out> in the JSP
        response.setStatus(status);
        request.getRequestDispatcher(LOGIN_VIEW).forward(request, response);
    }

    /** Only allow local, in-app paths (blocks open redirects such as //evil.com). */
    private static String safeNext(String next) {
        if (next == null || !next.startsWith("/") || next.startsWith("//")
                || next.contains("\\") || next.contains("\r") || next.contains("\n")
                || next.startsWith("/login") || next.startsWith("/logout")) {
            return null;
        }
        return next;
    }
}

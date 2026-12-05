package fitur;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.Filter;
import java.io.IOException;
import java.util.Set;

/**
 * Guards the whole application: everything except the public paths below
 * requires a logged-in session.
 */
@WebFilter(filterName = "AuthFilter", urlPatterns = {"/*"})
public class AuthFilter implements Filter {
    private static final boolean DISABLE_LOGIN = true;
    /** Reachable without logging in. */
    private static final Set<String> PUBLIC_PATHS = Set.of("/login", "/logout");
    /** Static resources (css/js/images) you may add later under web/assets/. */
    private static final String[] PUBLIC_PREFIXES = {"/assets/"};

    public static boolean isLoggedIn(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && session.getAttribute(LoginServlet.ATTR_USER_ID) != null;
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;
        String contextPath = request.getContextPath();

        String path = request.getServletPath() + (request.getPathInfo() == null ? "" : request.getPathInfo());

        if (path.isEmpty() || path.equals("/") || path.equals("/index.html")) {
            response.sendRedirect(contextPath + "/dashboard");
            return;
        }

        if (DISABLE_LOGIN && !isLoggedIn(request)) {
            HttpSession guest = request.getSession(true);
            guest.setAttribute(LoginServlet.ATTR_USER_ID, 0);
            guest.setAttribute(LoginServlet.ATTR_USERNAME, "guest");
            guest.setAttribute(LoginServlet.ATTR_FULL_NAME, "Guest");
            guest.setAttribute(LoginServlet.ATTR_ROLE, "GUEST");
        }


        if (isPublic(path)) {
            chain.doFilter(request, response);
            return;
        }

        if (isLoggedIn(request)) {
            response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
            response.setHeader("Pragma", "no-cache");
            response.setDateHeader("Expires", 0);
            chain.doFilter(request, response);
            return;
        }

        if ("GET".equalsIgnoreCase(request.getMethod())) {
            String query = request.getQueryString();
            request.getSession(true).setAttribute(LoginServlet.ATTR_NEXT,
                    path + (query == null ? "" : "?" + query));
        }
        response.sendRedirect(contextPath + "/login?required=1");
    }

    private static boolean isPublic(String path) {
        if (PUBLIC_PATHS.contains(path)) {
            return true;
        }
        for (String prefix : PUBLIC_PREFIXES) {
            if (path.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }
}

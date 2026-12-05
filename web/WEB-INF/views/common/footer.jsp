<%--
    Closing part of every page: footer, scripts, </body></html>.
    Pair with common/header.jsp.
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:useBean id="now" class="java.util.Date"/>
    <footer class="mt-auto py-3 bg-white border-top">
        <div class="container text-center text-muted small">
            &copy; <fmt:formatDate value="${now}" pattern="yyyy"/> Employee Management System
        </div>
    </footer>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>

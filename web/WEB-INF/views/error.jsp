<%--
    Generic error page, wired up in WEB-INF/web.xml for 403, 404, 500 and uncaught exceptions.
    It deliberately never prints stack traces or exception messages to the browser.
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="statusCode" value="${requestScope['jakarta.servlet.error.status_code']}"/>

<jsp:include page="common/header.jsp">
    <jsp:param name="title" value="Error"/>
</jsp:include>
<jsp:include page="common/navbar.jsp"/>

<main class="container flex-grow-1 d-flex align-items-center justify-content-center py-5">
    <div class="text-center">
        <div class="display-1 fw-bold text-secondary">
            <c:out value="${empty statusCode ? 'Oops' : statusCode}"/>
        </div>

        <c:choose>
            <c:when test="${statusCode == 404}">
                <h1 class="h4">Page not found</h1>
                <p class="text-muted">The page you are looking for doesn't exist or has been moved.</p>
            </c:when>
            <c:when test="${statusCode == 403}">
                <h1 class="h4">Access denied</h1>
                <p class="text-muted">You don't have permission to view this page.</p>
            </c:when>
            <c:when test="${statusCode == 405}">
                <h1 class="h4">Action not allowed</h1>
                <p class="text-muted">That action isn't supported for this page.</p>
            </c:when>
            <c:otherwise>
                <h1 class="h4">Something went wrong</h1>
                <p class="text-muted">An unexpected error occurred. Please try again in a moment.</p>
            </c:otherwise>
        </c:choose>

        <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-primary mt-2">Back to dashboard</a>
    </div>
</main>

<jsp:include page="common/footer.jsp"/>

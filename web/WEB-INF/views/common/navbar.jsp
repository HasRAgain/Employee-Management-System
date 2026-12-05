<%--
    Top navigation bar. Shows the user menu (with Logout) only when logged in.
    Usage:
        <jsp:include page="common/navbar.jsp">
            <jsp:param name="active" value="dashboard"/>
        </jsp:include>
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<nav class="navbar navbar-expand-lg navbar-dark bg-dark">
    <div class="container">
        <a class="navbar-brand" href="${ctx}/dashboard">Employee Management System</a>

        <c:if test="${not empty sessionScope.userId}">
            <button class="navbar-toggler" type="button" data-bs-toggle="collapse"
                    data-bs-target="#mainNav" aria-controls="mainNav" aria-expanded="false"
                    aria-label="Toggle navigation">
                <span class="navbar-toggler-icon"></span>
            </button>

            <div class="collapse navbar-collapse" id="mainNav">
                <ul class="navbar-nav me-auto mb-2 mb-lg-0">
                    <li class="nav-item">
                        <a class="nav-link ${param.active eq 'dashboard' ? 'active' : ''}"
                           href="${ctx}/dashboard">Dashboard</a>
                    </li>
                    <%-- Add more links here as you build more pages, e.g. Employees, Payroll --%>
                </ul>

                <div class="d-flex align-items-center gap-3 text-light">
                    <span class="small">
                        <c:out value="${sessionScope.fullName}"/>
                        <span class="badge text-bg-secondary ms-1"><c:out value="${sessionScope.role}"/></span>
                    </span>
                    <form action="${ctx}/logout" method="post" class="m-0">
                        <button type="submit" class="btn btn-outline-light btn-sm">Log out</button>
                    </form>
                </div>
            </div>
        </c:if>
    </div>
</nav>

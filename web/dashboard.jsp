<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="common/header.jsp">
    <jsp:param name="title" value="Dashboard"/>
</jsp:include>
<jsp:include page="common/navbar.jsp">
    <jsp:param name="active" value="dashboard"/>
</jsp:include>

<main class="container flex-grow-1 py-4">

    <div class="mb-4">
        <h1 class="h3 mb-1">Welcome back, <c:out value="${sessionScope.fullName}"/></h1>
        <p class="text-muted mb-0"><c:out value="${today}"/></p>
    </div>

    <%-- Statistics --%>
    <c:choose>
        <c:when test="${statsError}">
            <div class="alert alert-warning" role="alert">
                Employee statistics could not be loaded. Check the database connection and that the
                <code>employees</code> table exists.
            </div>
        </c:when>
        <c:otherwise>
            <div class="row g-3 mb-4">
                <div class="col-md-4">
                    <div class="card stat-card shadow-sm h-100">
                        <div class="card-body">
                            <div class="text-muted small text-uppercase">Total employees</div>
                            <div class="display-6"><c:out value="${totalEmployees}"/></div>
                        </div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="card stat-card shadow-sm h-100">
                        <div class="card-body">
                            <div class="text-muted small text-uppercase">Departments</div>
                            <div class="display-6"><c:out value="${totalDepartments}"/></div>
                        </div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="card stat-card shadow-sm h-100">
                        <div class="card-body">
                            <div class="text-muted small text-uppercase">Monthly payroll</div>
                            <div class="display-6"><c:out value="${totalPayroll}"/></div>
                        </div>
                    </div>
                </div>
            </div>
        </c:otherwise>
    </c:choose>

    <%-- Account info --%>
    <div class="card shadow-sm">
        <div class="card-header bg-white fw-semibold">Your account</div>
        <div class="card-body">
            <dl class="row mb-0">
                <dt class="col-sm-3">Name</dt>
                <dd class="col-sm-9"><c:out value="${sessionScope.fullName}"/></dd>

                <dt class="col-sm-3">Username</dt>
                <dd class="col-sm-9"><c:out value="${sessionScope.username}"/></dd>

                <dt class="col-sm-3">Role</dt>
                <dd class="col-sm-9"><c:out value="${sessionScope.role}"/></dd>

                <dt class="col-sm-3">Session timeout</dt>
                <dd class="col-sm-9 mb-0"><c:out value="${sessionMinutes}"/> minutes of inactivity</dd>
            </dl>
        </div>
    </div>

</main>

<jsp:include page="common/footer.jsp"/>

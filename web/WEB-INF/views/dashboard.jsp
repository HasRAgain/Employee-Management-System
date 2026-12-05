<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="fitur.Html" %>
<jsp:include page="common/header.jsp">
    <jsp:param name="title" value="Dashboard"/>
</jsp:include>
<jsp:include page="common/navbar.jsp">
    <jsp:param name="active" value="dashboard"/>
</jsp:include>

<main class="container flex-grow-1 py-4">

    <div class="mb-4">
        <h1 class="h3 mb-1">Welcome back, ${Html.esc(sessionScope.fullName)}</h1>
        <p class="text-muted mb-0">${Html.esc(today)}</p>
    </div>

    <%-- Statistics --%>
    <% if (Boolean.TRUE.equals(request.getAttribute("statsError"))) { %>
            <div class="alert alert-warning" role="alert">
                Employee statistics could not be loaded. Check the database connection and that the
                <code>employees</code> table exists.
            </div>
        <% } else { %>
            <div class="row g-3 mb-4">
                <div class="col-md-4">
                    <div class="card stat-card shadow-sm h-100">
                        <div class="card-body">
                            <div class="text-muted small text-uppercase">Total employees</div>
                            <div class="display-6">${Html.esc(totalEmployees)}</div>
                        </div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="card stat-card shadow-sm h-100">
                        <div class="card-body">
                            <div class="text-muted small text-uppercase">Departments</div>
                            <div class="display-6">${Html.esc(totalDepartments)}</div>
                        </div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="card stat-card shadow-sm h-100">
                        <div class="card-body">
                            <div class="text-muted small text-uppercase">Monthly payroll</div>
                            <div class="display-6">${Html.esc(totalPayroll)}</div>
                        </div>
                    </div>
                </div>
            </div>
        <% } %>

    <%-- Account info --%>
    <div class="card shadow-sm">
        <div class="card-header bg-white fw-semibold">Your account</div>
        <div class="card-body">
            <dl class="row mb-0">
                <dt class="col-sm-3">Name</dt>
                <dd class="col-sm-9">${Html.esc(sessionScope.fullName)}</dd>

                <dt class="col-sm-3">Username</dt>
                <dd class="col-sm-9">${Html.esc(sessionScope.username)}</dd>

                <dt class="col-sm-3">Role</dt>
                <dd class="col-sm-9">${Html.esc(sessionScope.role)}</dd>

                <dt class="col-sm-3">Session timeout</dt>
                <dd class="col-sm-9 mb-0">${Html.esc(sessionMinutes)} minutes of inactivity</dd>
            </dl>
        </div>
    </div>

</main>

<jsp:include page="common/footer.jsp"/>

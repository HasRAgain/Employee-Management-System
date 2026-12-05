<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="common/header.jsp">
    <jsp:param name="title" value="Login"/>
</jsp:include>

<main class="container flex-grow-1 d-flex align-items-center justify-content-center py-5">
    <div class="card shadow-sm w-100 login-card">
        <div class="card-body p-4">
            <h1 class="h4 text-center mb-1">Employee Management System</h1>
            <p class="text-center text-muted mb-4">Sign in to continue</p>

            <c:if test="${not empty error}">
                <div class="alert alert-danger" role="alert"><c:out value="${error}"/></div>
            </c:if>
            <c:if test="${param.loggedOut eq '1' and empty error}">
                <div class="alert alert-success" role="alert">You have been logged out.</div>
            </c:if>
            <c:if test="${param.required eq '1' and empty error}">
                <div class="alert alert-info" role="alert">Please sign in to continue.</div>
            </c:if>

            <form action="${pageContext.request.contextPath}/login" method="post" autocomplete="on">
                <div class="mb-3">
                    <label for="username" class="form-label">Username</label>
                    <input type="text" class="form-control" id="username" name="username"
                           value="<c:out value='${formUsername}'/>" maxlength="50"
                           autocomplete="username" required autofocus>
                </div>
                <div class="mb-4">
                    <label for="password" class="form-label">Password</label>
                    <input type="password" class="form-control" id="password" name="password"
                           maxlength="128" autocomplete="current-password" required>
                </div>
                <button type="submit" class="btn btn-primary w-100">Log in</button>
            </form>
        </div>
    </div>
</main>

<jsp:include page="common/footer.jsp"/>

<%--
    Opening part of every page: doctype, <head>, and the opening <body>.
    Usage:
        <jsp:include page="common/header.jsp">
            <jsp:param name="title" value="Dashboard"/>
        </jsp:include>
    Must be paired with common/footer.jsp at the end of the page.
--%>
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${empty param.title ? 'Employee Management System' : param.title}"/> | Employee Management System</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        .stat-card .display-6 { font-weight: 600; }
        .login-card { max-width: 420px; }
    </style>
</head>
<body class="d-flex flex-column min-vh-100 bg-light">

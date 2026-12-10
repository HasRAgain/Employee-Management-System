<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Daftar Karyawan</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 0; background: #f4f6f8; color: #222; }
        .container { max-width: 1000px; margin: 30px auto; padding: 0 16px; }
        .top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
        h1 { margin: 0; font-size: 22px; }
        table { width: 100%; border-collapse: collapse; background: #fff; border-radius: 8px; overflow: hidden; box-shadow: 0 1px 3px rgba(0,0,0,.1); }
        th, td { padding: 10px 12px; text-align: left; border-bottom: 1px solid #e5e8eb; font-size: 14px; }
        th { background: #2c3e50; color: #fff; }
        td.num { text-align: right; }
        .badge { display: inline-block; padding: 2px 8px; border-radius: 10px; background: #e8eef7; color: #2c3e50; font-size: 12px; }
        .btn { display: inline-block; padding: 6px 12px; border-radius: 4px; border: 0; font-size: 13px; text-decoration: none; cursor: pointer; color: #fff; }
        .btn-add { background: #27ae60; }
        .btn-detail { background: #2980b9; }
        .btn-edit { background: #f39c12; }
        .btn-delete { background: #c0392b; }
        form.inline { display: inline; margin: 0; }
        .empty { text-align: center; padding: 30px; color: #777; background: #fff; border-radius: 8px; }
    </style>
</head>
<body>
<div class="container">

    <div class="top">
        <h1>Daftar Karyawan</h1>
        <a class="btn btn-add" href="${pageContext.request.contextPath}/employee?action=new">+ Tambah Karyawan</a>
    </div>

    <c:choose>
        <c:when test="${empty employees}">
            <div class="empty">Belum ada data karyawan.</div>
        </c:when>
        <c:otherwise>
            <table>
                <thead>
                <tr>
                    <th>ID</th>
                    <th>Nama</th>
                    <th>Departemen</th>
                    <th>Jabatan</th>
                    <th style="text-align:right">Gaji (Rp)</th>
                    <th>Aksi</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="e" items="${employees}">
                    <tr>
                        <td><c:out value="${e.empId}"/></td>
                        <td><c:out value="${e.name}"/></td>
                        <td><c:out value="${e.department}"/></td>
                        <td>
                            <span class="badge">
                                <c:choose>
                                    <c:when test="${e['class'].simpleName == 'Accountant'}">Akuntan</c:when>
                                    <c:when test="${e['class'].simpleName == 'ProjectManager'}">Project Manager</c:when>
                                    <c:when test="${e['class'].simpleName == 'Developer'}">Developer</c:when>
                                    <c:when test="${e['class'].simpleName == 'FreelanceDeveloper'}">Freelance Developer</c:when>
                                    <c:when test="${e['class'].simpleName == 'FreelanceProjectManager'}">Freelance PM</c:when>
                                    <c:otherwise><c:out value="${e['class'].simpleName}"/></c:otherwise>
                                </c:choose>
                            </span>
                        </td>
                        <td class="num">
                            <fmt:formatNumber value="${e.salary}" type="number" groupingUsed="true"
                                              minFractionDigits="2" maxFractionDigits="2"/>
                        </td>
                        <td>
                            <a class="btn btn-detail"
                               href="${pageContext.request.contextPath}/employee?action=detail&id=${e.empId}">Detail</a>
                            <a class="btn btn-edit"
                               href="${pageContext.request.contextPath}/employee?action=edit&id=${e.empId}">Edit</a>
                            <form class="inline" method="post"
                                  action="${pageContext.request.contextPath}/employee"
                                  onsubmit="return confirm('Hapus karyawan ini?');">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="id" value="${e.empId}">
                                <button type="submit" class="btn btn-delete">Hapus</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>

</div>
</body>
</html>

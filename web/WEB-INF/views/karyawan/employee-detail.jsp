<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%--
    Detail satu karyawan.
    Atribut dari EmployeeServlet:
      employee : objek karyawan
      role     : jenis karyawan
--%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Detail Karyawan</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 0; background: #f4f6f8; color: #222; }
        .container { max-width: 640px; margin: 30px auto; padding: 0 16px; }
        h1 { font-size: 22px; margin: 0 0 16px; }
        .card { background: #fff; padding: 22px; border-radius: 8px; box-shadow: 0 1px 3px rgba(0,0,0,.1); }
        .badge { display: inline-block; padding: 2px 10px; border-radius: 10px; background: #e8eef7; color: #2c3e50; font-size: 13px; }
        table.info { width: 100%; border-collapse: collapse; margin-top: 12px; }
        table.info td { padding: 9px 4px; border-bottom: 1px solid #eef0f2; font-size: 14px; vertical-align: top; }
        table.info td.label { width: 40%; color: #666; }
        .sub-title { margin: 20px 0 0; font-size: 14px; font-weight: bold; color: #2c3e50; }
        .actions { margin-top: 20px; display: flex; gap: 10px; }
        .btn { display: inline-block; padding: 9px 18px; border-radius: 4px; border: 0; font-size: 14px; text-decoration: none; cursor: pointer; color: #fff; }
        .btn-edit { background: #f39c12; }
        .btn-delete { background: #c0392b; }
        .btn-back { background: #7f8c8d; }
        form.inline { display: inline; margin: 0; }
    </style>
</head>
<body>
<div class="container">

    <h1>Detail Karyawan</h1>

    <div class="card">
        <span class="badge">
            <c:choose>
                <c:when test="${role == 'ACCOUNTANT'}">Akuntan</c:when>
                <c:when test="${role == 'PROJECT_MANAGER'}">Project Manager</c:when>
                <c:when test="${role == 'DEVELOPER'}">Developer</c:when>
                <c:when test="${role == 'FREELANCE_DEVELOPER'}">Freelance Developer</c:when>
                <c:when test="${role == 'FREELANCE_PROJECT_MANAGER'}">Freelance Project Manager</c:when>
                <c:otherwise><c:out value="${role}"/></c:otherwise>
            </c:choose>
        </span>

        <%-- ===== Data umum ===== --%>
        <table class="info">
            <tr><td class="label">ID</td><td><c:out value="${employee.empId}"/></td></tr>
            <tr><td class="label">Nama</td><td><c:out value="${employee.name}"/></td></tr>
            <tr><td class="label">Departemen</td><td><c:out value="${employee.department}"/></td></tr>
            <tr>
                <td class="label">Gaji</td>
                <td>Rp <fmt:formatNumber value="${employee.salary}" type="number" groupingUsed="true"
                                         minFractionDigits="2" maxFractionDigits="2"/></td>
            </tr>
        </table>

        <div class="sub-title">Data Khusus Jabatan</div>

        <%-- ===== Akuntan ===== --%>
        <c:if test="${role == 'ACCOUNTANT'}">
            <table class="info">
                <tr><td class="label">Periode Akuntansi</td><td><c:out value="${employee.accountingPeriod}" default="-"/></td></tr>
                <tr>
                    <td class="label">Batas Anggaran</td>
                    <td>Rp <fmt:formatNumber value="${employee.budgetLimit}" type="number" groupingUsed="true"
                                             minFractionDigits="2" maxFractionDigits="2"/></td>
                </tr>
                <tr><td class="label">Kuota Cuti</td><td><c:out value="${employee.leaveQuota}"/></td></tr>
            </table>
        </c:if>

        <%-- ===== Project Manager ===== --%>
        <c:if test="${role == 'PROJECT_MANAGER'}">
            <table class="info">
                <tr><td class="label">Proyek yang Dikelola</td><td><c:out value="${employee.managedProject}" default="-"/></td></tr>
                <tr><td class="label">Deadline Proyek</td><td><c:out value="${employee.projectDeadline}" default="-"/></td></tr>
                <tr><td class="label">Kuota Cuti</td><td><c:out value="${employee.leaveQuota}"/></td></tr>
            </table>
        </c:if>

        <%-- ===== Developer (karyawan tetap) ===== --%>
        <c:if test="${role == 'DEVELOPER'}">
            <table class="info">
                <tr><td class="label">Bahasa Pemrograman</td><td><c:out value="${employee.programmingLanguage}" default="-"/></td></tr>
                <tr><td class="label">Kuota Cuti</td><td><c:out value="${employee.leaveQuota}"/></td></tr>
            </table>
        </c:if>

        <%-- ===== Freelance Developer ===== --%>
        <c:if test="${role == 'FREELANCE_DEVELOPER'}">
            <table class="info">
                <tr><td class="label">Bahasa Pemrograman</td><td><c:out value="${employee.programmingLanguage}" default="-"/></td></tr>
                <tr><td class="label">Portofolio</td><td><c:out value="${employee.portofolio}" default="-"/></td></tr>
            </table>
        </c:if>

        <%-- ===== Freelance Project Manager ===== --%>
        <c:if test="${role == 'FREELANCE_PROJECT_MANAGER'}">
            <table class="info">
                <tr><td class="label">Proyek yang Dikelola</td><td><c:out value="${employee.managedProject}" default="-"/></td></tr>
                <tr><td class="label">Nama Klien</td><td><c:out value="${employee.clientName}" default="-"/></td></tr>
            </table>
        </c:if>

        <%-- ===== Data kontrak (semua freelancer) ===== --%>
        <c:if test="${role == 'FREELANCE_DEVELOPER' or role == 'FREELANCE_PROJECT_MANAGER'}">
            <div class="sub-title">Kontrak</div>
            <table class="info">
                <tr><td class="label">Durasi Kontrak</td><td><c:out value="${employee.contractDuration}"/> hari</td></tr>
                <tr><td class="label">Akhir Kontrak</td><td><c:out value="${employee.contractEndDate}"/></td></tr>
                <tr><td class="label">Status Kontrak</td><td><c:out value="${employee.checkContractStatus()}"/></td></tr>
                <tr>
                    <td class="label">Total Bayar Kontrak</td>
                    <td>Rp <fmt:formatNumber value="${employee.calculateContractPayment()}" type="number"
                                             groupingUsed="true" minFractionDigits="2" maxFractionDigits="2"/></td>
                </tr>
            </table>
        </c:if>

        <div class="actions">
            <a class="btn btn-edit"
               href="${pageContext.request.contextPath}/employee?action=edit&id=${employee.empId}">Edit</a>
            <form class="inline" method="post" action="${pageContext.request.contextPath}/employee"
                  onsubmit="return confirm('Hapus karyawan ini?');">
                <input type="hidden" name="action" value="delete">
                <input type="hidden" name="id" value="${employee.empId}">
                <button type="submit" class="btn btn-delete">Hapus</button>
            </form>
            <a class="btn btn-back" href="${pageContext.request.contextPath}/employee">Kembali</a>
        </div>
    </div>
</div>
</body>
</html>

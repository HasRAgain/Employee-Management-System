<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
    Form tambah / ubah karyawan.
    Atribut dari EmployeeServlet:
      employee  : objek karyawan (hanya saat edit)
      role      : jenis karyawan (ACCOUNTANT, PROJECT_MANAGER, DEVELOPER,
                  FREELANCE_DEVELOPER, FREELANCE_PROJECT_MANAGER)
      editMode  : true kalau sedang mengubah data
      error     : pesan kesalahan (kalau input tidak valid)
--%>

<%-- Kalau ada error, isi form diambil dari input yang tadi dikirim --%>
<c:set var="fp" value="${not empty error}"/>

<c:set var="v_empId"      value="${fp ? param.empId      : (editMode ? employee.empId : '')}"/>
<c:set var="v_name"       value="${fp ? param.name       : (editMode ? employee.name : '')}"/>
<c:set var="v_department" value="${fp ? param.department : (editMode ? employee.department : '')}"/>
<c:set var="v_salary"     value="${fp ? param.salary     : (editMode ? employee.salary : '')}"/>

<c:set var="v_leaveQuota"
       value="${fp ? param.leaveQuota : ((editMode and (role == 'ACCOUNTANT' or role == 'PROJECT_MANAGER' or role == 'DEVELOPER')) ? employee.leaveQuota : '')}"/>
<c:set var="v_accountingPeriod"
       value="${fp ? param.accountingPeriod : ((editMode and role == 'ACCOUNTANT') ? employee.accountingPeriod : '')}"/>
<c:set var="v_budgetLimit"
       value="${fp ? param.budgetLimit : ((editMode and role == 'ACCOUNTANT') ? employee.budgetLimit : '')}"/>
<c:set var="v_managedProject"
       value="${fp ? param.managedProject : ((editMode and (role == 'PROJECT_MANAGER' or role == 'FREELANCE_PROJECT_MANAGER')) ? employee.managedProject : '')}"/>
<c:set var="v_projectDeadline"
       value="${fp ? param.projectDeadline : ((editMode and role == 'PROJECT_MANAGER') ? employee.projectDeadline : '')}"/>
<c:set var="v_programmingLanguage"
       value="${fp ? param.programmingLanguage : ((editMode and (role == 'DEVELOPER' or role == 'FREELANCE_DEVELOPER')) ? employee.programmingLanguage : '')}"/>
<c:set var="v_portofolio"
       value="${fp ? param.portofolio : ((editMode and role == 'FREELANCE_DEVELOPER') ? employee.portofolio : '')}"/>
<c:set var="v_clientName"
       value="${fp ? param.clientName : ((editMode and role == 'FREELANCE_PROJECT_MANAGER') ? employee.clientName : '')}"/>
<c:set var="v_contractDuration"
       value="${fp ? param.contractDuration : ((editMode and (role == 'FREELANCE_DEVELOPER' or role == 'FREELANCE_PROJECT_MANAGER')) ? employee.contractDuration : '')}"/>
<c:set var="v_contractEndDate"
       value="${fp ? param.contractEndDate : ((editMode and (role == 'FREELANCE_DEVELOPER' or role == 'FREELANCE_PROJECT_MANAGER')) ? employee.contractEndDate : '')}"/>

<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${editMode ? 'Ubah Karyawan' : 'Tambah Karyawan'}"/></title>
    <style>
        body { font-family: Arial, sans-serif; margin: 0; background: #f4f6f8; color: #222; }
        .container { max-width: 640px; margin: 30px auto; padding: 0 16px; }
        h1 { font-size: 22px; margin: 0 0 16px; }
        .card { background: #fff; padding: 22px; border-radius: 8px; box-shadow: 0 1px 3px rgba(0,0,0,.1); }
        .field { margin-bottom: 14px; }
        label { display: block; font-size: 13px; font-weight: bold; margin-bottom: 4px; }
        input, select { width: 100%; padding: 8px 10px; border: 1px solid #c5ccd3; border-radius: 4px; font-size: 14px; box-sizing: border-box; }
        input[readonly], select:disabled { background: #eef0f2; color: #666; }
        .hint { font-size: 12px; color: #777; margin-top: 3px; }
        .sub-title { margin: 20px 0 10px; padding-top: 14px; border-top: 1px solid #e5e8eb; font-size: 14px; font-weight: bold; color: #2c3e50; }
        .error { background: #fdecea; color: #b71c1c; padding: 10px 12px; border-radius: 4px; margin-bottom: 14px; font-size: 14px; }
        .actions { margin-top: 20px; display: flex; gap: 10px; }
        .btn { display: inline-block; padding: 9px 18px; border-radius: 4px; border: 0; font-size: 14px; text-decoration: none; cursor: pointer; color: #fff; }
        .btn-save { background: #27ae60; }
        .btn-cancel { background: #7f8c8d; }
    </style>
</head>
<body>
<div class="container">

    <h1><c:out value="${editMode ? 'Ubah Karyawan' : 'Tambah Karyawan'}"/></h1>

    <div class="card">

        <c:if test="${not empty error}">
            <div class="error"><c:out value="${error}"/></div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/employee">
            <input type="hidden" name="action" value="save">
            <input type="hidden" name="editMode" value="${editMode ? 'true' : 'false'}">

            <%-- Jabatan: saat edit dikunci, nilainya dikirim lewat input tersembunyi --%>
            <div class="field">
                <label for="role">Jabatan</label>
                <c:if test="${editMode}">
                    <input type="hidden" name="role" value="<c:out value='${role}'/>">
                </c:if>
                <select id="role" <c:if test="${not editMode}">name="role"</c:if> <c:if test="${editMode}">disabled</c:if>>
                    <option value="ACCOUNTANT"                ${role == 'ACCOUNTANT' ? 'selected' : ''}>Akuntan</option>
                    <option value="PROJECT_MANAGER"           ${role == 'PROJECT_MANAGER' ? 'selected' : ''}>Project Manager</option>
                    <option value="DEVELOPER"                 ${role == 'DEVELOPER' ? 'selected' : ''}>Developer</option>
                    <option value="FREELANCE_DEVELOPER"       ${role == 'FREELANCE_DEVELOPER' ? 'selected' : ''}>Freelance Developer</option>
                    <option value="FREELANCE_PROJECT_MANAGER" ${role == 'FREELANCE_PROJECT_MANAGER' ? 'selected' : ''}>Freelance Project Manager</option>
                </select>
            </div>

            <%-- ===== Data umum (semua jabatan) ===== --%>
            <div class="field">
                <label for="empId">ID Karyawan</label>
                <input type="text" id="empId" name="empId" maxlength="10" required
                       value="<c:out value='${v_empId}'/>" ${editMode ? 'readonly' : ''}>
                <c:if test="${editMode}"><div class="hint">ID tidak bisa diubah.</div></c:if>
            </div>

            <div class="field">
                <label for="name">Nama</label>
                <input type="text" id="name" name="name" maxlength="100" required
                       value="<c:out value='${v_name}'/>">
            </div>

            <div class="field">
                <label for="department">Departemen</label>
                <input type="text" id="department" name="department" required
                       value="<c:out value='${v_department}'/>">
                <div class="hint">Harus sama dengan departemen di data master (mis. IT, Manajemen, Keuangan).</div>
            </div>

            <div class="field">
                <label for="salary">Gaji (Rp)</label>
                <input type="number" id="salary" name="salary" min="0" step="0.01" required
                       value="<c:out value='${v_salary}'/>">
            </div>

            <%-- ===== Data khusus jabatan (tampil/sembunyi lewat JavaScript) ===== --%>
            <div class="sub-title">Data Khusus Jabatan</div>

            <div class="role-section" data-roles="ACCOUNTANT">
                <div class="field">
                    <label for="accountingPeriod">Periode Akuntansi</label>
                    <input type="text" id="accountingPeriod" name="accountingPeriod" required
                           placeholder="mis. Desember 2026" value="<c:out value='${v_accountingPeriod}'/>">
                </div>
                <div class="field">
                    <label for="budgetLimit">Batas Anggaran (Rp)</label>
                    <input type="number" id="budgetLimit" name="budgetLimit" min="0" step="0.01" required
                           value="<c:out value='${v_budgetLimit}'/>">
                </div>
            </div>

            <div class="role-section" data-roles="PROJECT_MANAGER,FREELANCE_PROJECT_MANAGER">
                <div class="field">
                    <label for="managedProject">Proyek yang Dikelola</label>
                    <input type="text" id="managedProject" name="managedProject" required
                           value="<c:out value='${v_managedProject}'/>">
                </div>
            </div>

            <div class="role-section" data-roles="PROJECT_MANAGER">
                <div class="field">
                    <label for="projectDeadline">Deadline Proyek</label>
                    <input type="date" id="projectDeadline" name="projectDeadline" required
                           value="<c:out value='${v_projectDeadline}'/>">
                </div>
            </div>

            <div class="role-section" data-roles="FREELANCE_PROJECT_MANAGER">
                <div class="field">
                    <label for="clientName">Nama Klien</label>
                    <input type="text" id="clientName" name="clientName" required
                           value="<c:out value='${v_clientName}'/>">
                </div>
            </div>

            <div class="role-section" data-roles="DEVELOPER,FREELANCE_DEVELOPER">
                <div class="field">
                    <label for="programmingLanguage">Bahasa Pemrograman</label>
                    <input type="text" id="programmingLanguage" name="programmingLanguage" required
                           value="<c:out value='${v_programmingLanguage}'/>">
                </div>
            </div>

            <div class="role-section" data-roles="FREELANCE_DEVELOPER">
                <div class="field">
                    <label for="portofolio">Portofolio</label>
                    <input type="text" id="portofolio" name="portofolio" required
                           placeholder="mis. github.com/nama" value="<c:out value='${v_portofolio}'/>">
                </div>
            </div>

            <div class="role-section" data-roles="ACCOUNTANT,PROJECT_MANAGER,DEVELOPER">
                <div class="field">
                    <label for="leaveQuota">Kuota Cuti</label>
                    <input type="number" id="leaveQuota" name="leaveQuota" min="0" step="1" required
                           value="<c:out value='${v_leaveQuota}'/>">
                </div>
            </div>

            <div class="role-section" data-roles="FREELANCE_DEVELOPER,FREELANCE_PROJECT_MANAGER">
                <div class="field">
                    <label for="contractDuration">Durasi Kontrak (hari)</label>
                    <input type="number" id="contractDuration" name="contractDuration" min="1" step="1" required
                           value="<c:out value='${v_contractDuration}'/>">
                </div>
                <div class="field">
                    <label for="contractEndDate">Akhir Kontrak</label>
                    <input type="date" id="contractEndDate" name="contractEndDate" required
                           value="<c:out value='${v_contractEndDate}'/>">
                </div>
            </div>

            <div class="actions">
                <button type="submit" class="btn btn-save">Simpan</button>
                <a class="btn btn-cancel" href="${pageContext.request.contextPath}/employee">Batal</a>
            </div>
        </form>
    </div>
</div>

<script>
    // Tampilkan hanya bagian form yang sesuai jabatan.
    // Input di bagian yang disembunyikan di-disable supaya tidak ikut dikirim
    // dan tidak memicu validasi "required".
    function applyRole() {
        var current = document.getElementById('role').value;
        var sections = document.querySelectorAll('.role-section');
        sections.forEach(function (sec) {
            var roles = sec.getAttribute('data-roles').split(',');
            var show = roles.indexOf(current) !== -1;
            sec.style.display = show ? '' : 'none';
            sec.querySelectorAll('input, select').forEach(function (el) {
                el.disabled = !show;
            });
        });
    }
    document.getElementById('role').addEventListener('change', applyRole);
    applyRole();
</script>
</body>
</html>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="model.Project" %>
<%@ page import="model.ProjectAssignment" %>
<%
    Project project = (Project) request.getAttribute("project");
    List<ProjectAssignment> assignments = (List<ProjectAssignment>) request.getAttribute("assignments");
    List> availableEmployees = (List>) request.getAttribute("availableEmployees");
    String msg = request.getParameter("msg");
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <title>Assign Tim Proyek - <%= project.getProjectName() %></title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<div class="container py-4">
    <div class="d-flex justify-content-between align-items-center mb-3">
        <div>
            <h3 class="mb-0">Penugasan Tim: <%= project.getProjectName() %></h3>
            <small class="text-muted">Status: <strong><%= project.getStatus() %></strong></small>
        </div>
        <a href="<%= request.getContextPath() %>/projects" class="btn btn-outline-secondary">&larr; Kembali ke Daftar Proyek</a>
    </div>

    <% if ("assigned".equals(msg)) { %>
        <div class="alert alert-success">Karyawan berhasil ditambahkan ke proyek.</div>
    <% } else if ("removed".equals(msg)) { %>
        <div class="alert alert-warning">Karyawan berhasil dikeluarkan dari proyek.</div>
    <% } %>

    <div class="row g-4">
        <!-- Form Assign Karyawan -->
        <div class="col-md-4">
            <div class="card shadow-sm">
                <div class="card-header bg-white">
                    <h5 class="mb-0">Tambah Anggota Tim</h5>
                </div>
                <div class="card-body">
                    <form action="<%= request.getContextPath() %>/projects" method="post">
                        <input type="hidden" name="action" value="assignMember">
                        <input type="hidden" name="projectId" value="<%= project.getProjectId() %>">

                        <div class="mb-3">
                            <label class="form-label">Pilih Karyawan <span class="text-danger">*</span></label>
                            <select name="empId" class="form-select" required>
                                <option value="">-- Pilih Karyawan --</option>
                                <% if (availableEmployees != null) {
                                    for (Map<String, String> emp : availableEmployees) { %>
                                    <option value="<%= emp.get("empId") %>">
                                        <%= emp.get("empId") %> - <%= emp.get("name") %> (<%= emp.get("role") %>)
                                    </option>
                                <%  }
                                   } %>
                            </select>
                        </div>

                        <div class="mb-3">
                            <label class="form-label">Peran dalam Proyek <span class="text-danger">*</span></label>
                            <input type="text" name="assignedRole" class="form-control"
                                   placeholder="Contoh: Project Manager, Backend Dev" required>
                        </div>

                        <button type="submit" class="btn btn-success w-100"
                                <%= (availableEmployees == null || availableEmployees.isEmpty()) ? "disabled" : "" %>>
                            + Assign ke Proyek
                        </button>
                    </form>
                </div>
            </div>
        </div>

        <!-- Tabel Anggota Terdaftar -->
        <div class="col-md-8">
            <div class="card shadow-sm">
                <div class="card-header bg-white">
                    <h5 class="mb-0">Daftar Anggota Terdaftar (<%= assignments != null ? assignments.size() : 0 %>)</h5>
                </div>
                <div class="card-body table-responsive">
                    <table class="table table-hover align-middle mb-0">
                        <thead class="table-light">
                            <tr>
                                <th>ID Karyawan</th>
                                <th>Nama</th>
                                <th>Jabatan Utama</th>
                                <th>Peran Proyek</th>
                                <th>Tanggal Assign</th>
                                <th class="text-end">Aksi</th>
                            </tr>
                        </thead>
                        <tbody>
                        <% if (assignments != null && !assignments.isEmpty()) {
                            for (ProjectAssignment pa : assignments) { %>
                            <tr>
                                <td><%= pa.getEmpId() %></td>
                                <td><strong><%= pa.getEmpName() %></strong></td>
                                <td><%= pa.getEmpDepartment() != null ? pa.getEmpDepartment() : "-" %></td>
                                <td><span class="badge bg-primary"><%= pa.getAssignedRole() %></span></td>
                                <td><%= pa.getAssignedDate() %></td>
                                <td class="text-end">
                                    <a href="<%= request.getContextPath() %>/projects?action=unassign&assignmentId=<%= pa.getAssignmentId() %>&projectId=<%= project.getProjectId() %>"
                                       class="btn btn-sm btn-outline-danger"
                                       onclick="return confirm('Keluarkan karyawan ini dari proyek?');">Keluarkan</a>
                                </td>
                            </tr>
                        <%  }
                           } else { %>
                            <tr>
                                <td colspan="6" class="text-center text-muted py-4">Belum ada karyawan yang di-assign ke proyek ini.</td>
                            </tr>
                        <% } %>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</div>
</body>
</html>
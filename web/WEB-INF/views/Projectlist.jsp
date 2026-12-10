<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="model.Project" %>
<%@ page import="java.text.NumberFormat" %>
<%@ page import="java.util.Locale" %>
<%
    List<Project> projects = (List<Project>) request.getAttribute("projects");
    NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
    rupiah.setMaximumFractionDigits(0);
    String msg = request.getParameter("msg");
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <title>Daftar Proyek - Employee Management System</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<div class="container py-4">
    <div class="d-flex justify-content-between align-items-center mb-3">
        <div>
            <h3 class="mb-0">Manajemen Proyek</h3>
            <small class="text-muted">Kelola proyek dan penugasan tim karyawan</small>
        </div>
        <div class="d-flex gap-2">
            <a href="<%= request.getContextPath() %>/dashboard" class="btn btn-outline-secondary">Dashboard</a>
            <a href="<%= request.getContextPath() %>/projects?action=new" class="btn btn-primary">+ Tambah Proyek</a>
        </div>
    </div>

    <% if ("created".equals(msg)) { %>
        <div class="alert alert-success alert-dismissible fade show">Proyek baru berhasil ditambahkan.</div>
    <% } else if ("updated".equals(msg)) { %>
        <div class="alert alert-info alert-dismissible fade show">Data proyek berhasil diperbarui.</div>
    <% } else if ("deleted".equals(msg)) { %>
        <div class="alert alert-warning alert-dismissible fade show">Proyek berhasil dihapus.</div>
    <% } %>

    <div class="card shadow-sm">
        <div class="card-body table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-dark">
                    <tr>
                        <th>ID</th>
                        <th>Nama Proyek</th>
                        <th>Periode</th>
                        <th>Anggaran</th>
                        <th>Status</th>
                        <th class="text-center">Tim</th>
                        <th class="text-end">Aksi</th>
                    </tr>
                </thead>
                <tbody>
                <% if (projects != null && !projects.isEmpty()) {
                    for (Project p : projects) {
                        String badgeClass = "bg-secondary";
                        if ("ONGOING".equals(p.getStatus())) badgeClass = "bg-primary";
                        else if ("COMPLETED".equals(p.getStatus())) badgeClass = "bg-success";
                        else if ("CANCELLED".equals(p.getStatus())) badgeClass = "bg-danger";
                %>
                    <tr>
                        <td>#<%= p.getProjectId() %></td>
                        <td>
                            <strong><%= p.getProjectName() %></strong><br>
                            <small class="text-muted"><%= p.getDescription() != null ? p.getDescription() : "-" %></small>
                        </td>
                        <td>
                            <small>
                                Mulai: <%= p.getStartDate() != null ? p.getStartDate() : "-" %><br>
                                Selesai: <%= p.getEndDate() != null ? p.getEndDate() : "-" %>
                            </small>
                        </td>
                        <td><%= p.getBudget() != null ? rupiah.format(p.getBudget()) : "Rp0" %></td>
                        <td><span class="badge <%= badgeClass %>"><%= p.getStatus() %></span></td>
                        <td class="text-center">
                            <span class="badge bg-info text-dark"><%= p.getMemberCount() %> Anggota</span>
                        </td>
                        <td class="text-end">
                            <a href="<%= request.getContextPath() %>/projects?action=assign&id=<%= p.getProjectId() %>"
                               class="btn btn-sm btn-outline-success">Assign Tim</a>
                            <a href="<%= request.getContextPath() %>/projects?action=edit&id=<%= p.getProjectId() %>"
                               class="btn btn-sm btn-outline-primary">Edit</a>
                            <a href="<%= request.getContextPath() %>/projects?action=delete&id=<%= p.getProjectId() %>"
                               class="btn btn-sm btn-outline-danger"
                               onclick="return confirm('Yakin ingin menghapus proyek ini?');">Hapus</a>
                        </td>
                    </tr>
                <%  }
                   } else { %>
                    <tr>
                        <td colspan="7" class="text-center text-muted py-4">Belum ada data proyek.</td>
                    </tr>
                <% } %>
                </tbody>
            </table>
        </div>
    </div>
</div>
</body>
</html>
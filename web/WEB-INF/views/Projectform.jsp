<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="model.Project" %>
<%
    Project project = (Project) request.getAttribute("project");
    boolean isEdit = (project != null);
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <title><%= isEdit ? "Edit Proyek" : "Tambah Proyek Baru" %></title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<div class="container py-4" style="max-width: 720px;">
    <div class="card shadow-sm">
        <div class="card-header bg-white py-3">
            <h4 class="mb-0"><%= isEdit ? "Edit Proyek #" + project.getProjectId() : "Tambah Proyek Baru" %></h4>
        </div>
        <div class="card-body">
            <form action="<%= request.getContextPath() %>/projects" method="post">
                <input type="hidden" name="action" value="save">
                <% if (isEdit) { %>
                    <input type="hidden" name="projectId" value="<%= project.getProjectId() %>">
                <% } %>

                <div class="mb-3">
                    <label class="form-label">Nama Proyek <span class="text-danger">*</span></label>
                    <input type="text" name="projectName" class="form-control" required
                           value="<%= isEdit ? project.getProjectName() : "" %>">
                </div>

                <div class="mb-3">
                    <label class="form-label">Deskripsi</label>
                    <textarea name="description" rows="3" class="form-control"><%= isEdit && project.getDescription() != null ? project.getDescription() : "" %></textarea>
                </div>

                <div class="row">
                    <div class="col-md-6 mb-3">
                        <label class="form-label">Tanggal Mulai</label>
                        <input type="date" name="startDate" class="form-control"
                               value="<%= isEdit && project.getStartDate() != null ? project.getStartDate() : "" %>">
                    </div>
                    <div class="col-md-6 mb-3">
                        <label class="form-label">Tanggal Selesai</label>
                        <input type="date" name="endDate" class="form-control"
                               value="<%= isEdit && project.getEndDate() != null ? project.getEndDate() : "" %>">
                    </div>
                </div>

                <div class="row">
                    <div class="col-md-6 mb-3">
                        <label class="form-label">Anggaran (Rp)</label>
                        <input type="number" step="0.01" name="budget" class="form-control"
                               value="<%= isEdit && project.getBudget() != null ? project.getBudget() : "0" %>">
                    </div>
                    <div class="col-md-6 mb-3">
                        <label class="form-label">Status Proyek</label>
                        <% String currentStatus = isEdit ? project.getStatus() : "PLANNED"; %>
                        <select name="status" class="form-select">
                            <option value="PLANNED" <%= "PLANNED".equals(currentStatus) ? "selected" : "" %>>PLANNED</option>
                            <option value="ONGOING" <%= "ONGOING".equals(currentStatus) ? "selected" : "" %>>ONGOING</option>
                            <option value="COMPLETED" <%= "COMPLETED".equals(currentStatus) ? "selected" : "" %>>COMPLETED</option>
                            <option value="CANCELLED" <%= "CANCELLED".equals(currentStatus) ? "selected" : "" %>>CANCELLED</option>
                        </select>
                    </div>
                </div>

                <div class="d-flex justify-content-end gap-2 mt-3">
                    <a href="<%= request.getContextPath() %>/projects" class="btn btn-secondary">Batal</a>
                    <button type="submit" class="btn btn-primary">Simpan Proyek</button>
                </div>
            </form>
        </div>
    </div>
</div>
</body>
</html>
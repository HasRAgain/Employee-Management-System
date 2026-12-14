<%-- 
    Document   : deliverable
    Created on : Dec 14, 2026, 8:01:13 AM
    Author     : Lenovo
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="model.Deliverable"%>
<%!
    private String esc(Object val) {
        if (val == null) return "";
        return val.toString()
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <title>Deliverable Freelance Developer</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 24px; background: #f7f9fc; color: #222; }
        .container { max-width: 920px; margin: auto; background: #fff; padding: 24px; border-radius: 8px; box-shadow: 0 2px 6px rgba(0,0,0,0.08); }
        h2, h3 { margin-top: 0; color: #1a3b5d; }
        .info-bar { background: #eef6ff; color: #0d47a1; padding: 10px 14px; border-radius: 6px; margin-bottom: 16px; font-size: 14px; }
        .alert-error { background: #fdecea; color: #b71c1c; padding: 12px; border-radius: 6px; margin-bottom: 16px; border: 1px solid #f5c6cb; }
        .form-group { margin-bottom: 14px; }
        label { display: block; font-weight: bold; margin-bottom: 6px; }
        select, textarea { width: 100%; padding: 8px 10px; border: 1px solid #ccc; border-radius: 4px; box-sizing: border-box; font-family: inherit; }
        textarea { height: 90px; resize: vertical; }
        button { background: #1976d2; color: #fff; border: none; padding: 10px 18px; border-radius: 4px; cursor: pointer; font-weight: bold; }
        button:hover { background: #125aa0; }
        table { width: 100%; border-collapse: collapse; margin-top: 16px; }
        th, td { border: 1px solid #ddd; padding: 10px; text-align: left; font-size: 14px; }
        th { background: #eef3f8; }
    </style>
</head>
<body>
<div class="container">
    <h2>Kirim Deliverable ke Project Manager</h2>

    <%
        String devId = (String) request.getAttribute("developerEmpId");
        String error = (String) request.getAttribute("error");
    %>

    <div class="info-bar">
        Pengirim: <strong><%= esc(session.getAttribute("fullName")) %></strong>
        (ID Karyawan: <strong><%= devId != null ? esc(devId) : "Tidak terdeteksi" %></strong>)
    </div>

    <% if (error != null && !error.isEmpty()) { %>
        <div class="alert-error"><%= esc(error) %></div>
    <% } %>

    <form method="post" action="<%= request.getContextPath() %>/deliverables">
        <div class="form-group">
            <label for="projectId">Project (Opsional)</label>
            <select id="projectId" name="projectId">
                <option value="">-- Tanpa Project Spesifik --</option>
                <%
                    List<String[]> projects = (List<String[]>) request.getAttribute("projects");
                    if (projects != null) {
                        for (String[] p : projects) {
                %>
                    <option value="<%= esc(p[0]) %>"><%= esc(p[1]) %></option>
                <%
                        }
                    }
                %>
            </select>
        </div>

        <div class="form-group">
            <label for="submittedTo">Project Manager Tujuan</label>
            <select id="submittedTo" name="submittedTo" required>
                <option value="">-- Pilih Project Manager --</option>
                <%
                    List<String[]> pms = (List<String[]>) request.getAttribute("projectManagers");
                    if (pms != null) {
                        for (String[] pm : pms) {
                %>
                    <option value="<%= esc(pm[0]) %>"><%= esc(pm[1]) %> (<%= esc(pm[0]) %>)</option>
                <%
                        }
                    }
                %>
            </select>
        </div>

        <div class="form-group">
            <label for="description">Deskripsi Deliverable</label>
            <textarea id="description" name="description" maxlength="255" placeholder="Jelaskan hasil pekerjaan atau cantumkan link repositori/file (maks. 255 karakter)..." required></textarea>
        </div>

        <button type="submit">Kirim Deliverable</button>
    </form>

    <hr style="margin: 28px 0; border: 0; border-top: 1px solid #e0e0e0;">

    <h3>Riwayat Deliverable Terkirim</h3>
    <table>
        <thead>
            <tr>
                <th>ID</th>
                <th>Project</th>
                <th>Tujuan PM</th>
                <th>Deskripsi</th>
                <th>Waktu Kirim</th>
            </tr>
        </thead>
        <tbody>
        <%
            List<Deliverable> list = (List<Deliverable>) request.getAttribute("deliverables");
            if (list != null && !list.isEmpty()) {
                for (Deliverable d : list) {
        %>
            <tr>
                <td><%= d.getDeliverableId() %></td>
                <td><%= d.getProjectName() != null ? esc(d.getProjectName()) : "-" %></td>
                <td><%= esc(d.getPmName()) %> (<%= esc(d.getSubmittedTo()) %>)</td>
                <td><%= d.getDescription() != null ? esc(d.getDescription()) : "-" %></td>
                <td><%= d.getSubmittedAt() != null ? d.getSubmittedAt() : "-" %></td>
            </tr>
        <%
                }
            } else {
        %>
            <tr>
                <td colspan="5" style="text-align: center; color: #666;">Belum ada deliverable yang dikirim.</td>
            </tr>
        <% } %>
        </tbody>
    </table>
</div>
</body>
</html>

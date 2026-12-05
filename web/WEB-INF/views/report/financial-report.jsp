<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="java.text.NumberFormat" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%@ page import="java.util.Locale" %>
<%@ page import="model.AccountantInfo" %>
<%@ page import="model.FinancialReport" %>
<%@ page import="fitur.Html" %>
<%
    String ctx = request.getContextPath();
    String error = (String) request.getAttribute("error");

    @SuppressWarnings("unchecked")
    List<AccountantInfo> accountants = (List<AccountantInfo>) request.getAttribute("accountants");
    @SuppressWarnings("unchecked")
    List<FinancialReport> reports = (List<FinancialReport>) request.getAttribute("reports");

    NumberFormat rp = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
    SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, HH:mm");
%>
<jsp:include page="../common/header.jsp">
    <jsp:param name="title" value="Financial Report"/>
</jsp:include>
<jsp:include page="../common/navbar.jsp">
    <jsp:param name="active" value="report"/>
</jsp:include>

<main class="container flex-grow-1 py-4">

    <div class="mb-4">
        <h1 class="h3 mb-1">Laporan Keuangan (Financial Report)</h1>
        <p class="text-muted mb-0">Buat laporan pengeluaran payroll baru dan lihat riwayat evaluasi anggaran</p>
    </div>

    <% if (error != null && !error.isEmpty()) { %>
        <div class="alert alert-danger alert-dismissible fade show" role="alert">
            <%= Html.esc(error) %>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        </div>
    <% } %>

    <%-- Form Generate Laporan Baru --%>
    <div class="card shadow-sm mb-4">
        <div class="card-header bg-white fw-semibold">Generate Laporan Keuangan Baru</div>
        <div class="card-body">
            <form action="<%= ctx %>/reports/financial" method="post" class="row g-3 align-items-end">
                <div class="col-md-8">
                    <label for="accountantId" class="form-label">Pilih Akuntan Penanggung Jawab</label>
                    <select name="accountantId" id="accountantId" class="form-select" required>
                        <option value="">-- Pilih Akuntan (Periode &amp; Batas Anggaran) --</option>
                        <% if (accountants != null) {
                            for (AccountantInfo a : accountants) { %>
                            <option value="<%= Html.esc(a.getEmpId()) %>">
                                <%= Html.esc(a.getEmpId()) %> - <%= Html.esc(a.getName()) %>
                                | Periode: <%= Html.esc(a.getAccountingPeriod()) %>
                                | Limit: <%= Html.esc(rp.format(a.getBudgetLimit())) %>
                            </option>
                        <%  }
                        } %>
                    </select>
                </div>
                <div class="col-md-4">
                    <button type="submit" class="btn btn-primary w-100">
                        Generate Laporan
                    </button>
                </div>
            </form>
        </div>
    </div>

    <%-- Riwayat Laporan Keuangan --%>
    <div class="card shadow-sm">
        <div class="card-header bg-white fw-semibold">Riwayat Laporan Keuangan</div>
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-light">
                    <tr>
                        <th>ID</th>
                        <th>Periode</th>
                        <th>Akuntan</th>
                        <th class="text-end">Batas Anggaran</th>
                        <th class="text-end">Total Pengeluaran</th>
                        <th>Status</th>
                        <th>Dibuat Pada</th>
                        <th class="text-center">Aksi</th>
                    </tr>
                </thead>
                <tbody>
                    <% if (reports == null || reports.isEmpty()) { %>
                        <tr>
                            <td colspan="8" class="text-center text-muted py-4">
                                Belum ada laporan keuangan yang dibuat.
                            </td>
                        </tr>
                    <% } else {
                        for (FinancialReport r : reports) { %>
                        <tr>
                            <td class="fw-semibold">#<%= r.getReportId() %></td>
                            <td><%= Html.esc(r.getAccountingPeriod()) %></td>
                            <td>
                                <%= Html.esc(r.getAccountantName()) %>
                                <div class="text-muted small"><%= Html.esc(r.getAccountantId()) %></div>
                            </td>
                            <td class="text-end"><%= Html.esc(rp.format(r.getBudgetLimit())) %></td>
                            <td class="text-end fw-semibold"><%= Html.esc(rp.format(r.getTotalExpense())) %></td>
                            <td>
                                <% if (r.isOverbudget()) { %>
                                    <span class="badge text-bg-danger">OVERBUDGET</span>
                                <% } else { %>
                                    <span class="badge text-bg-success">AMAN</span>
                                <% } %>
                            </td>
                            <td class="small text-muted">
                                <%= r.getGeneratedAt() != null ? Html.esc(sdf.format(r.getGeneratedAt())) : "-" %>
                            </td>
                            <td class="text-center">
                                <a href="<%= ctx %>/reports/financial?action=view&id=<%= r.getReportId() %>"
                                   class="btn btn-sm btn-outline-primary">
                                    Detail
                                </a>
                            </td>
                        </tr>
                    <%  }
                    } %>
                </tbody>
            </table>
        </div>
    </div>

</main>

<jsp:include page="../common/footer.jsp"/>
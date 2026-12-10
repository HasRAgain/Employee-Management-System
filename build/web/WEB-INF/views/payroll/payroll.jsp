<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="java.math.BigDecimal" %>
<%@ page import="java.text.NumberFormat" %>
<%@ page import="java.util.Locale" %>
<%@ page import="model.PayrollRow" %>
<%@ page import="fitur.Html" %>
<%
    String ctx = request.getContextPath();
    String activeType = (String) request.getAttribute("type");
    if (activeType == null) activeType = "ALL";

    @SuppressWarnings("unchecked")
    List<PayrollRow> rows = (List<PayrollRow>) request.getAttribute("rows");
    BigDecimal total = (BigDecimal) request.getAttribute("total");
    if (total == null) total = BigDecimal.ZERO;

    NumberFormat rp = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
%>
<jsp:include page="../common/header.jsp">
    <jsp:param name="title" value="Payroll"/>
</jsp:include>
<jsp:include page="../common/navbar.jsp">
    <jsp:param name="active" value="payroll"/>
</jsp:include>

<main class="container flex-grow-1 py-4">

    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-4">
        <div>
            <h1 class="h3 mb-1">Payroll Karyawan</h1>
            <p class="text-muted mb-0">Rincian perhitungan gaji karyawan tetap dan freelancer</p>
        </div>

        <%-- Filter Tipe Karyawan --%>
        <div class="btn-group" role="group" aria-label="Filter tipe karyawan">
            <a href="<%= ctx %>/payroll?type=ALL"
               class="btn btn-sm <%= "ALL".equals(activeType) ? "btn-dark" : "btn-outline-dark" %>">
                Semua
            </a>
            <a href="<%= ctx %>/payroll?type=TETAP"
               class="btn btn-sm <%= "TETAP".equals(activeType) ? "btn-dark" : "btn-outline-dark" %>">
                Karyawan Tetap
            </a>
            <a href="<%= ctx %>/payroll?type=FREELANCE"
               class="btn btn-sm <%= "FREELANCE".equals(activeType) ? "btn-dark" : "btn-outline-dark" %>">
                Freelance
            </a>
        </div>
    </div>

    <%-- Ringkasan Total Payroll --%>
    <div class="row g-3 mb-4">
        <div class="col-md-6">
            <div class="card stat-card shadow-sm h-100">
                <div class="card-body">
                    <div class="text-muted small text-uppercase">Jumlah Karyawan Ditampilkan</div>
                    <div class="display-6"><%= rows != null ? rows.size() : 0 %></div>
                </div>
            </div>
        </div>
        <div class="col-md-6">
            <div class="card stat-card shadow-sm h-100 border-primary">
                <div class="card-body">
                    <div class="text-muted small text-uppercase">Total Pembayaran (<%= Html.esc(activeType) %>)</div>
                    <div class="display-6 text-primary"><%= Html.esc(rp.format(total)) %></div>
                </div>
            </div>
        </div>
    </div>

    <%-- Tabel Payroll --%>
    <div class="card shadow-sm">
        <div class="card-header bg-white fw-semibold">Daftar Payroll</div>
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead class="table-light">
                    <tr>
                        <th>ID</th>
                        <th>Nama</th>
                        <th>Departemen</th>
                        <th>Role</th>
                        <th class="text-end">Gaji Dasar</th>
                        <th class="text-end">Total Bayar</th>
                        <th>Status Kontrak</th>
                    </tr>
                </thead>
                <tbody>
                    <% if (rows == null || rows.isEmpty()) { %>
                        <tr>
                            <td colspan="7" class="text-center text-muted py-4">
                                Tidak ada data payroll untuk kategori ini.
                            </td>
                        </tr>
                    <% } else {
                        for (PayrollRow r : rows) { %>
                        <tr>
                            <td class="fw-semibold"><%= Html.esc(r.getEmpId()) %></td>
                            <td><%= Html.esc(r.getName()) %></td>
                            <td><%= Html.esc(r.getDepartment()) %></td>
                            <td>
                                <span class="badge <%= r.isFreelance() ? "text-bg-info" : "text-bg-secondary" %>">
                                    <%= Html.esc(r.getRole()) %>
                                </span>
                            </td>
                            <td class="text-end"><%= Html.esc(rp.format(r.getSalary())) %></td>
                            <td class="text-end fw-semibold"><%= Html.esc(rp.format(r.getTotalPayment())) %></td>
                            <td>
                                <% if (!r.isFreelance() || r.getContractStatus() == null) { %>
                                    <span class="text-muted small">Karyawan Tetap</span>
                                <% } else if (r.isContractExpired()) { %>
                                    <span class="badge text-bg-danger"><%= Html.esc(r.getContractStatus()) %></span>
                                <% } else { %>
                                    <span class="badge text-bg-success"><%= Html.esc(r.getContractStatus()) %></span>
                                <% } %>
                            </td>
                        </tr>
                    <%  }
                    } %>
                </tbody>
                <% if (rows != null && !rows.isEmpty()) { %>
                <tfoot class="table-light">
                    <tr>
                        <th colspan="5" class="text-end">Total Keseluruhan:</th>
                        <th class="text-end text-primary"><%= Html.esc(rp.format(total)) %></th>
                        <th></th>
                    </tr>
                </tfoot>
                <% } %>
            </table>
        </div>
    </div>

</main>

<jsp:include page="../common/footer.jsp"/>
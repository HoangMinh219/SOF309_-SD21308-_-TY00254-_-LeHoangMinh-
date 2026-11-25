<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Doanh thu"/>
<%@ include file="/WEB-INF/views/_header.jspf" %>
<h1>Thống kê doanh thu</h1>
<div class="card">
  <form method="get" action="${ctx}/manager/stats/revenue" class="row">
    <div><label for="from">Từ ngày</label><input id="from" name="from" type="date" value="${from}" required></div>
    <div><label for="to">Đến ngày</label><input id="to" name="to" type="date" value="${to}" required></div>
    <div class="fit"><button class="btn" type="submit">Xem thống kê</button></div>
  </form>
</div>
<c:if test="${empty error}">
<div class="card">
  <p><strong>Tổng doanh thu:</strong> <fmt:formatNumber value="${report.totalRevenue}" pattern="#,##0"/>đ
     &nbsp;|&nbsp; <strong>Số hóa đơn:</strong> ${report.totalBills}</p>
  <%-- Biểu đồ cột: chiều cao mỗi cột theo tỉ lệ doanh thu của ngày so với ngày cao nhất --%>
  <div class="chart" role="img" aria-label="Biểu đồ doanh thu theo ngày">
    <c:forEach var="p" items="${report.points}">
      <div class="bar" style="height:${report.maxRevenue == 0 ? 0 : p.revenue * 100 / report.maxRevenue}%"
           title="${p.date}: <fmt:formatNumber value='${p.revenue}' pattern='#,##0'/>đ (${p.billCount} hóa đơn)"></div>
    </c:forEach>
  </div>
  <p class="muted">Rê chuột vào cột để xem doanh thu từng ngày.</p>
  <table>
    <tr><th>Ngày</th><th class="num">Số hóa đơn</th><th class="num">Doanh thu</th></tr>
    <c:forEach var="p" items="${report.points}">
      <c:if test="${p.billCount > 0}">
        <tr><td>${p.date}</td><td class="num">${p.billCount}</td><td class="num"><fmt:formatNumber value="${p.revenue}" pattern="#,##0"/>đ</td></tr>
      </c:if>
    </c:forEach>
  </table>
</div>
</c:if>
<%@ include file="/WEB-INF/views/_footer.jspf" %>

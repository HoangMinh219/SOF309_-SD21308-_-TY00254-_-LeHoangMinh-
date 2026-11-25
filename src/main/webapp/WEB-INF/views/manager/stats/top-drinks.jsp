<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Top 5 bán chạy"/>
<%@ include file="/WEB-INF/views/_header.jspf" %>
<h1>Top 5 đồ uống bán chạy</h1>
<div class="card">
  <form method="get" action="${ctx}/manager/stats/top-drinks" class="row">
    <div><label for="from">Từ ngày</label><input id="from" name="from" type="date" value="${from}" required></div>
    <div><label for="to">Đến ngày</label><input id="to" name="to" type="date" value="${to}" required></div>
    <div class="fit"><button class="btn" type="submit">Xem thống kê</button></div>
  </form>
</div>
<c:if test="${empty error}">
<div class="card">
<table>
  <tr><th>Hạng</th><th>Đồ uống</th><th class="num">Số lượng bán</th><th class="num">Doanh thu</th><th style="width:30%"></th></tr>
  <c:forEach var="t" items="${topDrinks}" varStatus="st">
    <tr><td>${st.count}</td><td><c:out value="${t.drinkName}"/></td>
      <td class="num">${t.quantity}</td>
      <td class="num"><fmt:formatNumber value="${t.revenue}" pattern="#,##0"/>đ</td>
      <td><div class="hbar" style="width:${t.quantity * 100 / topDrinks[0].quantity}%"></div></td></tr>
  </c:forEach>
  <c:if test="${empty topDrinks}"><tr><td colspan="5">Không có dữ liệu bán hàng trong khoảng thời gian này.</td></tr></c:if>
</table>
</div>
</c:if>
<%@ include file="/WEB-INF/views/_footer.jspf" %>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Chi tiết hóa đơn"/>
<%@ include file="/WEB-INF/views/_header.jspf" %>
<c:set var="b" value="${bill.bill}"/>
<h1>Hóa đơn #${b.id}
  <span class="badge s${b.status}">${b.status == 0 ? 'Đang xử lý' : (b.status == 1 ? 'Đã thanh toán' : 'Đã hủy')}</span></h1>
<p class="muted">Nhân viên tạo: <c:out value="${b.staffName}"/> | Ngày tạo: ${b.createdAt.toLocalDate()} ${b.createdAt.toLocalTime().withNano(0)}
  <c:if test="${not empty b.checkoutAt}"> | Thanh toán: ${b.checkoutAt.toLocalDate()} ${b.checkoutAt.toLocalTime().withNano(0)}</c:if></p>
<div class="card">
<table>
  <tr><th>Đồ uống</th><th class="num">Đơn giá</th><th class="num">Giảm</th><th class="num">Số lượng</th><th class="num">Thành tiền</th></tr>
  <c:forEach var="l" items="${bill.lines}">
    <tr><td><c:out value="${l.drinkName}"/></td>
      <td class="num"><fmt:formatNumber value="${l.unitPrice}" pattern="#,##0"/>đ</td>
      <td class="num"><fmt:formatNumber value="${l.discount * 100}" pattern="0.#"/>%</td>
      <td class="num">${l.quantity}</td>
      <td class="num"><fmt:formatNumber value="${l.amount}" pattern="#,##0"/>đ</td></tr>
  </c:forEach>
  <tr><th colspan="4" class="num">Tổng tiền</th><th class="num"><fmt:formatNumber value="${bill.total}" pattern="#,##0"/>đ</th></tr>
</table>
</div>
<c:if test="${b.status != 2}">
  <form class="inline" method="post" action="${ctx}/manager/bills" onsubmit="return confirm('Hủy hóa đơn này?')">
    <input type="hidden" name="action" value="cancel"><input type="hidden" name="id" value="${b.id}">
    <button class="btn danger" type="submit">Hủy đơn hàng</button>
  </form>
</c:if>
<a class="btn secondary" href="${ctx}/manager/bills">Quay lại</a>
<%@ include file="/WEB-INF/views/_footer.jspf" %>

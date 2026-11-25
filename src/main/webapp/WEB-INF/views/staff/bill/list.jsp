<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Phiếu bán hàng"/>
<%@ include file="/WEB-INF/views/_header.jspf" %>
<h1>Phiếu bán hàng của tôi</h1>
<form method="post" action="${ctx}/staff/bills">
  <input type="hidden" name="action" value="create">
  <button class="btn" type="submit">+ Tạo phiếu mới</button>
</form>
<div class="card" style="margin-top:14px">
<table>
  <tr><th>Mã phiếu</th><th>Ngày tạo</th><th>Trạng thái</th><th class="num">Tổng tiền</th><th></th></tr>
  <c:forEach var="b" items="${page.items}">
    <tr>
      <td>#${b.id}</td>
      <td>${b.createdAt.toLocalDate()} ${b.createdAt.toLocalTime().withNano(0)}</td>
      <td><span class="badge s${b.status}">${b.status == 0 ? 'Đang xử lý' : (b.status == 1 ? 'Đã thanh toán' : 'Đã hủy')}</span></td>
      <td class="num"><fmt:formatNumber value="${b.total}" pattern="#,##0"/>đ</td>
      <td class="num"><a class="btn small secondary" href="${ctx}/staff/bills?action=view&id=${b.id}">${b.status == 0 ? 'Mở' : 'Xem'}</a></td>
    </tr>
  </c:forEach>
  <c:if test="${empty page.items}"><tr><td colspan="5">Bạn chưa có phiếu bán hàng nào.</td></tr></c:if>
</table>
<c:set var="pagerUrl" value="/staff/bills"/><c:set var="query" value=""/>
<%@ include file="/WEB-INF/views/_pager.jspf" %>
</div>
<%@ include file="/WEB-INF/views/_footer.jspf" %>

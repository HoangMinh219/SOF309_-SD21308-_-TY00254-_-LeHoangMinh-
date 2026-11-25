<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Quản lý hóa đơn"/>
<%@ include file="/WEB-INF/views/_header.jspf" %>
<h1>Quản lý hóa đơn</h1>
<div class="card">
<table>
  <tr><th>Mã</th><th>Nhân viên</th><th>Ngày tạo</th><th>Trạng thái</th><th class="num">Tổng tiền</th><th></th></tr>
  <c:forEach var="b" items="${page.items}">
    <tr>
      <td>#${b.id}</td><td><c:out value="${b.staffName}"/></td>
      <td>${b.createdAt.toLocalDate()} ${b.createdAt.toLocalTime().withNano(0)}</td>
      <td><span class="badge s${b.status}">${b.status == 0 ? 'Đang xử lý' : (b.status == 1 ? 'Đã thanh toán' : 'Đã hủy')}</span></td>
      <td class="num"><fmt:formatNumber value="${b.total}" pattern="#,##0"/>đ</td>
      <td class="num"><a class="btn small secondary" href="${ctx}/manager/bills?action=view&id=${b.id}">Chi tiết</a></td>
    </tr>
  </c:forEach>
  <c:if test="${empty page.items}"><tr><td colspan="6">Chưa có hóa đơn.</td></tr></c:if>
</table>
<c:set var="pagerUrl" value="/manager/bills"/><c:set var="query" value=""/>
<%@ include file="/WEB-INF/views/_pager.jspf" %>
</div>
<%@ include file="/WEB-INF/views/_footer.jspf" %>

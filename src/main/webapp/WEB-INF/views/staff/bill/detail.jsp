<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Phiếu bán hàng"/>
<%@ include file="/WEB-INF/views/_header.jspf" %>
<c:set var="b" value="${bill.bill}"/>
<h1>Phiếu #${b.id}
  <span class="badge s${b.status}">${b.status == 0 ? 'Đang xử lý' : (b.status == 1 ? 'Đã thanh toán' : 'Đã hủy')}</span></h1>
<p class="muted">Nhân viên: <c:out value="${b.staffName}"/> | Ngày tạo: ${b.createdAt.toLocalDate()} ${b.createdAt.toLocalTime().withNano(0)}</p>
<div class="${b.status == 0 ? 'pos-layout' : ''}">
<c:if test="${b.status == 0}">
  <section aria-labelledby="products-title">
    <h2 id="products-title">Danh sách sản phẩm</h2>
    <div class="grid">
      <c:forEach var="d" items="${drinks}">
        <article class="drink">
          <c:if test="${not empty d.image}">
            <c:url var="imageUrl" value="/images/${d.image}"/>
            <img src="<c:out value='${imageUrl}'/>" alt="" loading="lazy">
          </c:if>
          <div class="info">
            <div class="name"><c:out value="${d.name}"/></div>
            <span class="price"><fmt:formatNumber value="${d.finalPrice}" pattern="#,##0"/>đ</span>
            <form method="post" action="${ctx}/staff/bills" class="product-actions">
              <input type="hidden" name="action" value="add">
              <input type="hidden" name="id" value="${b.id}">
              <input type="hidden" name="drinkId" value="${d.id}">
              <input type="number" name="quantity" value="1" min="1" required
                     aria-label="Số lượng <c:out value='${d.name}'/>">
              <button class="btn small" type="submit">Thêm</button>
            </form>
          </div>
        </article>
      </c:forEach>
    </div>
    <c:if test="${empty drinks}"><p>Hiện chưa có đồ uống đang bán.</p></c:if>
  </section>
</c:if>
<section class="card" aria-labelledby="order-title">
<h2 id="order-title">Đơn hàng</h2>
<div class="table-scroll">
<table>
  <tr><th>Đồ uống</th><th class="num">Đơn giá</th><th class="num">Giảm</th><th class="num">Số lượng</th><th class="num">Thành tiền</th><c:if test="${b.status == 0}"><th></th></c:if></tr>
  <c:forEach var="l" items="${bill.lines}">
    <tr>
      <td><c:out value="${l.drinkName}"/></td>
      <td class="num"><fmt:formatNumber value="${l.unitPrice}" pattern="#,##0"/>đ</td>
      <td class="num"><fmt:formatNumber value="${l.discount * 100}" pattern="0.#"/>%</td>
      <c:choose>
        <c:when test="${b.status == 0}">
          <td class="num">
            <form class="inline" method="post" action="${ctx}/staff/bills">
              <input type="hidden" name="action" value="update"><input type="hidden" name="id" value="${b.id}"><input type="hidden" name="drinkId" value="${l.drinkId}">
              <input type="number" name="quantity" value="${l.quantity}" min="1" required class="line-quantity" aria-label="Số lượng <c:out value='${l.drinkName}'/>">
              <button class="btn small secondary" type="submit">Đổi</button>
            </form>
          </td>
          <td class="num"><fmt:formatNumber value="${l.amount}" pattern="#,##0"/>đ</td>
          <td class="num">
            <form class="inline" method="post" action="${ctx}/staff/bills">
              <input type="hidden" name="action" value="remove"><input type="hidden" name="id" value="${b.id}"><input type="hidden" name="drinkId" value="${l.drinkId}">
              <button class="btn small danger" type="submit">Xóa</button>
            </form>
          </td>
        </c:when>
        <c:otherwise>
          <td class="num">${l.quantity}</td>
          <td class="num"><fmt:formatNumber value="${l.amount}" pattern="#,##0"/>đ</td>
        </c:otherwise>
      </c:choose>
    </tr>
  </c:forEach>
  <c:if test="${empty bill.lines}"><tr><td colspan="${b.status == 0 ? 6 : 5}">Phiếu chưa có đồ uống.</td></tr></c:if>
  <tr><th colspan="4" class="num">Tổng tiền</th><th class="num"><fmt:formatNumber value="${bill.total}" pattern="#,##0"/>đ</th><c:if test="${b.status == 0}"><th></th></c:if></tr>
</table>
</div>
<c:if test="${b.status == 0}">
  <form class="inline" method="post" action="${ctx}/staff/bills" onsubmit="return confirm('Thu tiền và đóng phiếu?')">
    <input type="hidden" name="action" value="pay"><input type="hidden" name="id" value="${b.id}">
    <button class="btn ok" type="submit">Thanh toán</button>
  </form>
  <form class="inline" method="post" action="${ctx}/staff/bills" onsubmit="return confirm('Hủy phiếu này?')">
    <input type="hidden" name="action" value="cancel"><input type="hidden" name="id" value="${b.id}">
    <button class="btn danger" type="submit">Hủy phiếu</button>
  </form>
</c:if>
<a class="btn secondary" href="${ctx}/staff/bills">Quay lại</a>
</section>
</div>
<%@ include file="/WEB-INF/views/_footer.jspf" %>

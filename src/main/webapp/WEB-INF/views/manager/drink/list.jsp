<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Đồ uống"/>
<%@ include file="/WEB-INF/views/_header.jspf" %>
<div class="page-heading">
  <h1>Danh sách đồ uống</h1>
  <a class="btn ok" href="${ctx}/manager/drinks?action=new">Thêm mới</a>
</div>
<div class="card">
  <form method="get" action="${ctx}/manager/drinks" class="row">
    <div><label for="keyword">Tên đồ uống</label><input id="keyword" name="keyword" maxlength="100" value="<c:out value='${keyword}'/>"></div>
    <div><label for="categoryId">Loại</label>
      <select id="categoryId" name="categoryId"><option value="">Tất cả</option>
        <c:forEach var="c" items="${categories}"><option value="${c.id}" ${categoryId == c.id ? 'selected' : ''}><c:out value="${c.name}"/></option></c:forEach>
      </select></div>
    <div><label for="available">Trạng thái</label>
      <select id="available" name="available">
        <option value="">Tất cả</option>
        <option value="true" ${available == true ? 'selected' : ''}>Đang bán</option>
        <option value="false" ${available == false ? 'selected' : ''}>Ngừng bán</option>
      </select></div>
    <div class="fit"><button class="btn" type="submit">Tìm kiếm</button></div>
  </form>
</div>
<div class="card">
<table>
  <tr><th>Mã</th><th>Ảnh</th><th>Tên</th><th>Loại</th><th class="num">Đơn giá</th><th class="num">Giảm</th><th>Trạng thái</th><th class="num">Hành động</th></tr>
  <c:forEach var="d" items="${page.items}">
    <tr>
      <td>${d.id}</td>
      <td><c:if test="${not empty d.image}"><img src="${ctx}/images/${d.image}" alt="" width="44" height="44" style="object-fit:cover;border-radius:6px"></c:if></td>
      <td><c:out value="${d.name}"/></td>
      <td><c:forEach var="c" items="${categories}"><c:if test="${c.id == d.categoryId}"><c:out value="${c.name}"/></c:if></c:forEach></td>
      <td class="num"><fmt:formatNumber value="${d.unitPrice}" pattern="#,##0"/>đ</td>
      <td class="num"><fmt:formatNumber value="${d.discount * 100}" pattern="0.#"/>%</td>
      <td><span class="badge ${d.available ? 'on' : 'off'}">${d.available ? 'Đang bán' : 'Ngừng bán'}</span></td>
      <td class="num">
        <a class="btn small secondary" href="${ctx}/manager/drinks?action=edit&id=${d.id}">Sửa</a>
        <form class="inline" method="post" action="${ctx}/manager/drinks" onsubmit="return confirm('Xóa đồ uống này?')">
          <input type="hidden" name="action" value="delete"><input type="hidden" name="id" value="${d.id}">
          <button class="btn small danger" type="submit">Xóa</button>
        </form>
      </td>
    </tr>
  </c:forEach>
  <c:if test="${empty page.items}"><tr><td colspan="8">Không có đồ uống phù hợp.</td></tr></c:if>
</table>
<c:set var="pagerUrl" value="/manager/drinks"/>
<%@ include file="/WEB-INF/views/_pager.jspf" %>
</div>
<%@ include file="/WEB-INF/views/_footer.jspf" %>

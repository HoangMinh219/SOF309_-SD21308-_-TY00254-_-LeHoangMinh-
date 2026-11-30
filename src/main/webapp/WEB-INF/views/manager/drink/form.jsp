<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Đồ uống"/>
<%@ include file="/WEB-INF/views/_header.jspf" %>
<div class="card editor">
  <h1><c:out value="${empty drink.id ? 'Thêm' : 'Sửa'}"/> đồ uống</h1>
  <form method="post" action="${ctx}/manager/drinks" enctype="multipart/form-data">
    <input type="hidden" name="action" value="save">
    <input type="hidden" name="id" value="${drink.id}">
    <input type="hidden" name="currentImage" value="<c:out value='${drink.image}'/>">
    <label for="name">Tên đồ uống</label>
    <input id="name" name="name" required maxlength="100" value="<c:out value='${drink.name}'/>" autofocus>
    <label for="categoryId">Loại đồ uống</label>
    <select id="categoryId" name="categoryId" required>
      <option value="">-- Chọn loại --</option>
      <c:forEach var="c" items="${categories}"><option value="${c.id}" ${drink.categoryId == c.id ? 'selected' : ''}><c:out value="${c.name}"/></option></c:forEach>
    </select>
    <div class="row">
      <div><label for="unitPrice">Đơn giá (đồng)</label>
        <input id="unitPrice" name="unitPrice" type="number" required min="1" max="10000000" value="${drink.unitPrice > 0 ? drink.unitPrice : ''}"></div>
      <div><label for="discount">Giảm giá (%)</label>
        <input id="discount" name="discount" type="number" min="0" max="100" step="any" value="<fmt:formatNumber value='${drink.discount * 100}' pattern='0.#'/>"></div>
    </div>
    <label for="imageFile">Ảnh (jpg, png, gif, webp - tối đa 2MB)</label>
    <input id="imageFile" name="imageFile" type="file" accept="image/*">
    <c:if test="${not empty drink.image}"><p class="muted">Ảnh hiện tại: <c:out value="${drink.image}"/></p></c:if>
    <label><input type="checkbox" name="available" value="true" ${drink.available ? 'checked' : ''}> Đang bán</label>
    <p><button class="btn" type="submit">Lưu</button> <a class="btn secondary" href="${ctx}/manager/drinks">Hủy</a></p>
  </form>
</div>
<%@ include file="/WEB-INF/views/_footer.jspf" %>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Loại đồ uống"/>
<%@ include file="/WEB-INF/views/_header.jspf" %>
<h1><c:out value="${empty category.id ? 'Thêm' : 'Sửa'}"/> loại đồ uống</h1>
<div class="card">
  <form method="post" action="${ctx}/manager/categories">
    <input type="hidden" name="action" value="save">
    <input type="hidden" name="id" value="${category.id}">
    <label for="name">Tên loại đồ uống</label>
    <input id="name" name="name" required maxlength="100" value="<c:out value='${category.name}'/>" autofocus>
    <p><button class="btn" type="submit">Lưu</button> <a class="btn secondary" href="${ctx}/manager/categories">Hủy</a></p>
  </form>
</div>
<%@ include file="/WEB-INF/views/_footer.jspf" %>

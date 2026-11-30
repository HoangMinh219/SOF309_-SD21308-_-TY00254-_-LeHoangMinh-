<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Loại đồ uống"/>
<%@ include file="/WEB-INF/views/_header.jspf" %>
<%@ include file="/WEB-INF/views/manager/category/_form.jspf" %>
<div class="card">
<h2>Danh sách loại đồ uống</h2>
<table>
  <tr><th>Mã</th><th>Tên loại</th><th></th></tr>
  <c:forEach var="c" items="${categories}">
    <tr>
      <td>${c.id}</td><td><c:out value="${c.name}"/></td>
      <td class="num">
        <a class="btn small secondary" href="${ctx}/manager/categories?action=edit&id=${c.id}">Chỉnh sửa</a>
        <form class="inline" method="post" action="${ctx}/manager/categories" onsubmit="return confirm('Xóa loại này?')">
          <input type="hidden" name="action" value="delete"><input type="hidden" name="id" value="${c.id}">
          <button class="btn small danger" type="submit">Xóa</button>
        </form>
      </td>
    </tr>
  </c:forEach>
  <c:if test="${empty categories}"><tr><td colspan="3">Chưa có loại đồ uống.</td></tr></c:if>
</table>
</div>
<%@ include file="/WEB-INF/views/_footer.jspf" %>

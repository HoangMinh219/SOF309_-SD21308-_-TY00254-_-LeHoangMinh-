<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Nhân viên"/>
<%@ include file="/WEB-INF/views/_header.jspf" %>
<h1><c:out value="${empty staff.id ? 'Thêm' : 'Sửa'}"/> nhân viên</h1>
<div class="card">
  <form method="post" action="${ctx}/manager/staff">
    <input type="hidden" name="action" value="save">
    <input type="hidden" name="id" value="${staff.id}">
    <label for="fullname">Họ tên</label>
    <input id="fullname" name="fullname" required maxlength="100" value="<c:out value='${staff.fullname}'/>" autofocus>
    <label for="email">Email</label>
    <input id="email" name="email" type="email" required maxlength="100" value="<c:out value='${staff.email}'/>">
    <c:if test="${empty staff.id}">
      <label for="password">Mật khẩu (6 đến 50 ký tự)</label>
      <input id="password" name="password" type="password" required minlength="6" maxlength="50">
    </c:if>
    <label><input type="checkbox" name="enabled" value="true" ${staff.enabled ? 'checked' : ''}> Tài khoản hoạt động</label>
    <p><button class="btn" type="submit">Lưu</button> <a class="btn secondary" href="${ctx}/manager/staff">Hủy</a></p>
  </form>
</div>
<%@ include file="/WEB-INF/views/_footer.jspf" %>

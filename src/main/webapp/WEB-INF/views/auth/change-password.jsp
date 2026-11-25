<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Đổi mật khẩu"/>
<%@ include file="/WEB-INF/views/_header.jspf" %>
<div class="card login">
  <h1>Đổi mật khẩu</h1>
  <form method="post" action="${ctx}/change-password">
    <label for="oldPassword">Mật khẩu hiện tại</label>
    <input id="oldPassword" name="oldPassword" type="password" required minlength="6" maxlength="50">
    <label for="newPassword">Mật khẩu mới</label>
    <input id="newPassword" name="newPassword" type="password" required minlength="6" maxlength="50">
    <label for="confirm">Nhập lại mật khẩu mới</label>
    <input id="confirm" name="confirm" type="password" required minlength="6" maxlength="50">
    <p><button class="btn" type="submit">Đổi mật khẩu</button></p>
  </form>
</div>
<%@ include file="/WEB-INF/views/_footer.jspf" %>

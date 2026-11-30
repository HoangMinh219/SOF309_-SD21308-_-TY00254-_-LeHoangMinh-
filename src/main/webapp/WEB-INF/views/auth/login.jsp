<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Đăng nhập"/>
<%@ include file="/WEB-INF/views/_header.jspf" %>
<div class="card login">
  <h1>Đăng nhập</h1>
  <form method="post" action="${ctx}/login">
    <label for="email">Email</label>
    <input id="email" name="email" type="email" autocomplete="username" placeholder="email@example.com" required maxlength="100" value="<c:out value='${email}'/>" autofocus>
    <label for="password">Mật khẩu</label>
    <input id="password" name="password" type="password" autocomplete="current-password" required minlength="6" maxlength="50">
    <p><button class="btn" type="submit">Đăng nhập</button></p>
  </form>
</div>
<%@ include file="/WEB-INF/views/_footer.jspf" %>

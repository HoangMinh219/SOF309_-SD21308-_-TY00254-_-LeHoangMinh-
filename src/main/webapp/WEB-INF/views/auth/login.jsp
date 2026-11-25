<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Đăng nhập"/>
<%@ include file="/WEB-INF/views/_header.jspf" %>
<div class="card login">
  <h1>Đăng nhập</h1>
  <form method="post" action="${ctx}/login">
    <label for="email">Email</label>
    <input id="email" name="email" type="email" required maxlength="100" value="<c:out value='${email}'/>" autofocus>
    <label for="password">Mật khẩu</label>
    <input id="password" name="password" type="password" required minlength="6" maxlength="50">
    <p><button class="btn" type="submit">Đăng nhập</button></p>
  </form>
</div>
<%@ include file="/WEB-INF/views/_footer.jspf" %>

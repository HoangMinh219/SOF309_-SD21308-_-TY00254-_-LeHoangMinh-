<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Nhân viên"/>
<%@ include file="/WEB-INF/views/_header.jspf" %>
<div class="page-heading">
  <h1>Danh sách nhân viên</h1>
  <a class="btn ok" href="${ctx}/manager/staff?action=new">Thêm mới</a>
</div>
<div class="card">
  <form method="get" action="${ctx}/manager/staff" class="row">
    <div><label for="name">Tên nhân viên</label><input id="name" name="name" maxlength="100" value="<c:out value='${name}'/>"></div>
    <div><label for="email">Email</label><input id="email" name="email" maxlength="100" value="<c:out value='${email}'/>"></div>
    <div><label for="enabled">Trạng thái</label>
      <select id="enabled" name="enabled">
        <option value="">Tất cả</option>
        <option value="true" ${enabled == true ? 'selected' : ''}>Hoạt động</option>
        <option value="false" ${enabled == false ? 'selected' : ''}>Đã khóa</option>
      </select></div>
    <div class="fit"><button class="btn" type="submit">Tìm kiếm</button></div>
  </form>
</div>
<div class="card">
<table>
  <tr><th>Mã</th><th>Họ tên</th><th>Email</th><th>Trạng thái</th><th class="num">Hành động</th></tr>
  <c:forEach var="u" items="${page.items}">
    <tr>
      <td>${u.id}</td><td><c:out value="${u.fullname}"/></td><td><c:out value="${u.email}"/></td>
      <td><span class="badge ${u.enabled ? 'on' : 'off'}">${u.enabled ? 'Hoạt động' : 'Đã khóa'}</span></td>
      <td class="num">
        <a class="btn small secondary" href="${ctx}/manager/staff?action=edit&id=${u.id}">Sửa</a>
        <form class="inline" method="post" action="${ctx}/manager/staff" onsubmit="return confirm('Cấp lại mật khẩu và gửi qua email nhân viên?')">
          <input type="hidden" name="action" value="reset-password"><input type="hidden" name="id" value="${u.id}">
          <button class="btn small ok" type="submit">Cấp lại MK</button>
        </form>
        <form class="inline" method="post" action="${ctx}/manager/staff" onsubmit="return confirm('Xóa nhân viên này?')">
          <input type="hidden" name="action" value="delete"><input type="hidden" name="id" value="${u.id}">
          <button class="btn small danger" type="submit">Xóa</button>
        </form>
      </td>
    </tr>
  </c:forEach>
  <c:if test="${empty page.items}"><tr><td colspan="5">Không có nhân viên phù hợp.</td></tr></c:if>
</table>
<c:set var="pagerUrl" value="/manager/staff"/>
<%@ include file="/WEB-INF/views/_pager.jspf" %>
</div>
<%@ include file="/WEB-INF/views/_footer.jspf" %>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Lỗi"/>
<%@ include file="/WEB-INF/views/_header.jspf" %>
<div class="card">
  <h1>Lỗi ${pageContext.errorData.statusCode}</h1>
  <p>
    <c:choose>
      <c:when test="${pageContext.errorData.statusCode == 403}">Bạn không có quyền truy cập chức năng này.</c:when>
      <c:when test="${pageContext.errorData.statusCode == 404}">Không tìm thấy trang hoặc dữ liệu yêu cầu.</c:when>
      <c:otherwise>Hệ thống gặp sự cố, vui lòng thử lại sau.</c:otherwise>
    </c:choose>
  </p>
  <a class="btn" href="${ctx}/home">Về trang chủ</a>
</div>
<%@ include file="/WEB-INF/views/_footer.jspf" %>

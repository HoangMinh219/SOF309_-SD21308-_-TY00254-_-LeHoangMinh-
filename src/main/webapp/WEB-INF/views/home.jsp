<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Thực đơn"/>
<%@ include file="/WEB-INF/views/_header.jspf" %>
<h1>Thực đơn PolyCoffee</h1>
<c:forEach var="cat" items="${categories}">
  <c:set var="has" value="false"/>
  <c:forEach var="d" items="${drinks}"><c:if test="${d.categoryId == cat.id}"><c:set var="has" value="true"/></c:if></c:forEach>
  <c:if test="${has}">
    <h2><c:out value="${cat.name}"/></h2>
    <div class="grid">
      <c:forEach var="d" items="${drinks}">
        <c:if test="${d.categoryId == cat.id}">
          <div class="drink">
            <c:choose>
              <c:when test="${not empty d.image}"><img src="${ctx}/images/${d.image}" alt="<c:out value='${d.name}'/>" loading="lazy"></c:when>
              <c:otherwise><img alt="" src="data:image/svg+xml;utf8,&lt;svg xmlns='http://www.w3.org/2000/svg'/&gt;"></c:otherwise>
            </c:choose>
            <div class="info">
              <div class="name"><c:out value="${d.name}"/></div>
              <c:if test="${d.discount > 0}"><span class="old"><fmt:formatNumber value="${d.unitPrice}" pattern="#,##0"/>đ</span></c:if>
              <span class="price"><fmt:formatNumber value="${d.finalPrice}" pattern="#,##0"/>đ</span>
            </div>
          </div>
        </c:if>
      </c:forEach>
    </div>
  </c:if>
</c:forEach>
<c:if test="${empty drinks}"><p>Hiện chưa có đồ uống nào đang bán.</p></c:if>
<%@ include file="/WEB-INF/views/_footer.jspf" %>

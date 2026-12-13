<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" description="A dish picture: the uploaded photo, or a drawn plate in the category's colours." %>
<%@ attribute name="art" required="false" type="java.lang.String" %>
<%@ attribute name="ph" required="false" %>
<%@ attribute name="sz" required="false" %>
<%@ taglib prefix="sh" uri="http://studenthub/functions" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="size" value="${empty sz ? 64 : sz}"/>
<c:choose>
  <c:when test="${not empty ph}"><div class="dish ph" style="width:${size}px;background:url('${pageContext.request.contextPath}/${fn:escapeXml(ph)}') center/cover"></div></c:when>
  <c:otherwise><c:set var="a" value="${sh:art(art)}"/><div class="dish" style="width:${size}px;--a:${fn:escapeXml(a[0])};--b:${fn:escapeXml(a[1])};--c:${fn:escapeXml(a[2])}"></div></c:otherwise>
</c:choose>

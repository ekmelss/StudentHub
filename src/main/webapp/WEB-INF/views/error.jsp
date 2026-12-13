<%@ page isErrorPage="true" %>
<%@ include file="/WEB-INF/views/common/head.jspf" %>
<c:set var="code" value="${requestScope['jakarta.servlet.error.status_code']}"/>
<div class="card empty" style="max-width:520px;margin:20vh auto"><t:ic n="x"/><h3>${code eq 404 ? 'Page not found' : 'This page could not be shown'}</h3><p>${code eq 404 ? 'The address may be wrong, or the page has moved.' : 'Something went wrong on the server. Please try again.'}</p><a class="btn" href="${ctx}/">Back to StudentHub</a></div>
<%@ include file="/WEB-INF/views/common/end.jspf" %>

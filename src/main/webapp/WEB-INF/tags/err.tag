<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" description="The error line of a form. Shows the controller's message when this form (dlg name) was the one sent." %>
<%@ attribute name="d" required="true" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<div class="err" role="alert">${requestScope.dlg == d ? fn:escapeXml(requestScope.err) : ''}</div>

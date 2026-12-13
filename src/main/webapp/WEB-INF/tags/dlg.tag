<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" description="A dialog. It is written into the page hidden; assets/app.js opens it (data-open=name), or the server opens it (dlg attribute)." %>
<%@ attribute name="name" required="true" %>
<%@ attribute name="title" required="true" %>
<%@ attribute name="wide" required="false" type="java.lang.Boolean" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<div class="dlgsrc" id="dlg-${name}" hidden><div class="dlg ${wide ? 'w' : ''}" role="dialog" aria-modal="true" aria-label="${fn:escapeXml(title)}"><header><h2>${fn:escapeXml(title)}</h2><button type="button" class="x" data-close aria-label="Close"><t:ic n="x"/></button></header><div class="stk"><jsp:doBody/></div></div></div>

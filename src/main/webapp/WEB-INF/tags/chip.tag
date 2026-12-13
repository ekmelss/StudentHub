<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" description="A status chip. The colour follows the status unless c is given." %>
<%@ attribute name="s" required="true" %>
<%@ attribute name="c" required="false" %>
<%@ taglib prefix="sh" uri="http://studenthub/functions" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<span class="chip ${empty c ? sh:chipClass(s) : c}">${fn:escapeXml(s)}</span>

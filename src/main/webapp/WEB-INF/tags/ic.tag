<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" description="An icon (stroke SVG)." %>
<%@ attribute name="n" required="true" %>
<%@ attribute name="c" required="false" %>
<%@ taglib prefix="sh" uri="http://studenthub/functions" %>
<svg class="ic ${c}" viewBox="0 0 24 24" aria-hidden="true"><path d="${sh:icon(n)}"/></svg>

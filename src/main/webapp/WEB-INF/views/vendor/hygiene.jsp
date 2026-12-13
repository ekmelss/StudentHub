<%-- Vendor: hygiene verification. --%>
<%@ include file="/WEB-INF/views/common/top.jspf" %>
<c:set var="v" value="${vendor}"/><c:set var="st" value="${v.verShown}"/><c:set var="on" value="${st eq 'Approved' or st eq 'Pending'}"/>
<c:set var="why" value="${not empty v.verReason ? v.verReason : lastReq.reason}"/>
<div class="top"><div><h1>Hygiene verification</h1><p>Your stall can open only while verification is approved.</p></div></div>
<div class="lay"><section class="card stk"><div class="row"><h2>Status</h2><t:chip s="${st}"/></div>
<c:choose><c:when test="${st eq 'Approved'}"><p>Valid until <b>${sh:fDY(v.verUntil)}</b>. ${v.renewSoon ? 'Renewal is open now.' : 'Renewal opens on '.concat(sh:fDY(v.verUntil - 2592000000)).concat('.')}</p></c:when>
<c:when test="${st eq 'Pending'}"><p>Submitted. The administrator usually reviews within 2 working days. You will get an email.</p></c:when>
<c:when test="${st eq 'Rejected' or st eq 'Suspended'}"><p class="err" role="alert">${st}: ${fn:escapeXml(empty why ? 'Please resubmit.' : why)}</p></c:when>
<c:otherwise><p>Upload your documents to start selling on StudentHub.<c:if test="${not empty why}"> <span class="err">Administrator note: ${fn:escapeXml(why)}</span></c:if></p></c:otherwise></c:choose>
<h3>Required documents</h3><c:forEach var="dn" items="${cat.docs['Vendor Hygiene']}"><c:set var="f" value="${null}"/><c:forEach var="x" items="${docs}"><c:if test="${x.label eq dn}"><c:set var="f" value="${x}"/></c:if></c:forEach><div class="doc ${on and not empty f ? 'up' : ''}"><t:ic n="file"/><div><b>${fn:escapeXml(dn)}</b><small style="display:block">${on and not empty f ? 'On file · '.concat(fn:escapeXml(f.origName)) : 'Not uploaded'}</small></div><c:if test="${on and not empty f}"><t:ic n="check"/></c:if></div></c:forEach>
<c:if test="${not empty err and dlg ne 'hyg'}"><p class="err" role="alert">${fn:escapeXml(err)}</p></c:if>
<c:if test="${st ne 'Pending' and (st ne 'Approved' or v.renewSoon)}"><button type="button" class="btn" data-open="hyg">${st eq 'Approved' ? 'Renew verification' : 'Upload and submit'}</button></c:if></section>
<section class="card stk"><h2>Hygiene score</h2><p class="code">${v.hygiene ne null ? v.hygiene : '–'}</p><p class="mut">From runner spot-checks over the last 30 days: ${v.checksYes} of ${v.checksTotal} checklist answers were Yes. Students see this score on your stall.</p></section></div>
<c:set var="docAction" value="/vendor/hygiene"/><c:set var="docList" value="${cat.docs['Vendor Hygiene']}"/><c:set var="docName" value="hyg"/><c:set var="docHidden" value=""/>
<t:dlg name="hyg" title="Submit hygiene verification"><%@ include file="/WEB-INF/views/common/docs.jspf" %></t:dlg>
<%@ include file="/WEB-INF/views/common/bottom.jspf" %>
<%@ include file="/WEB-INF/views/common/end.jspf" %>

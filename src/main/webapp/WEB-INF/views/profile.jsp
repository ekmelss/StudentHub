<%-- Profile for every account, and the Runner and Driver role applications. --%>
<%@ include file="/WEB-INF/views/common/top.jspf" %>
<c:set var="isS" value="${me.studentLike}"/>
<div class="top"><h1>Profile</h1></div><div class="lay"><section class="card stk">
<form method="post" action="${ctx}/profile" enctype="multipart/form-data" class="row">${CS}<input type="hidden" name="op" value="photo"><div class="av" id="pav" style="width:84px;height:84px;border-radius:26px;font-size:28px;${avStyle}">${fn:escapeXml(me.initials)}</div><label class="btn g s" style="display:inline-flex"><t:ic n="upload"/>Change photo<input type="file" name="photo" accept="image/png,image/jpeg" hidden data-auto></label></form>
<form method="post" action="${ctx}/profile" class="stk">${CS}<input type="hidden" name="op" value="save">
<div class="grid2"><label>Full name<input value="${fn:escapeXml(me.name)}" disabled></label><c:choose><c:when test="${me.type eq 'student'}"><label>Matric number<input value="${fn:escapeXml(me.matric)}" disabled></label></c:when><c:otherwise><span></span></c:otherwise></c:choose></div>
<label>Email<input value="${fn:escapeXml(me.email)}" disabled></label>
<div class="grid2"><label>Phone number<input name="phone" value="${fn:escapeXml(empty param.phone ? me.phone : param.phone)}" inputmode="tel"></label><c:choose><c:when test="${isS}"><label>Default delivery location<select name="loc"><c:forEach var="g" items="${cat.locGroups}"><optgroup label="${g}"><c:forEach var="l" items="${cat.locs}"><c:if test="${l.group eq g}"><option value="${l.index}" ${me.loc eq l.index ? 'selected' : ''}>${fn:escapeXml(l.name)}</option></c:if></c:forEach></optgroup></c:forEach></select></label></c:when><c:otherwise><input type="hidden" name="loc" value="0"></c:otherwise></c:choose></div>
<c:if test="${dlg ne 'pw' and not fn:startsWith(dlg, 'apply')}"><div class="err" role="alert">${fn:escapeXml(err)}</div></c:if><div class="row"><button class="btn" type="submit">Save changes</button><button class="btn g" type="button" data-open="pw">Change password</button></div></form></section>
<c:if test="${isS}"><section class="card stk"><h2>Roles</h2><p class="mut">Apply for Runner or Driver here. Once approved, the Runner or Driver pages appear in your menu.</p>
<c:forEach var="r" items="${[['student','Student','Order food and find drivers','Approved','user'],['runner','Runner','Deliver food orders and earn a fee',me.runnerStatus,'bike'],['driver','Driver','List your car or motorcycle in the directory',me.driverStatus,'car']]}">
<c:set var="why" value="${r[0] eq 'runner' ? whyRunner : r[0] eq 'driver' ? whyDriver : ''}"/>
<div class="doc" style="border-style:solid"><t:ic n="${r[4]}"/><div><b>${r[1]}</b> <t:chip s="${r[3]}"/><small style="display:block">${r[2]}</small><c:if test="${(r[3] eq 'Rejected' or r[3] eq 'Not Applied') and not empty why}"><small style="display:block" class="err">Administrator note: ${fn:escapeXml(why)}</small></c:if></div><c:choose><c:when test="${r[0] eq 'student' or r[3] eq 'Approved'}"></c:when><c:when test="${r[3] eq 'Pending'}"><small>Under review</small></c:when><c:when test="${me.type ne 'student'}"></c:when><c:otherwise><button type="button" class="btn s" data-open="apply-${r[0]}">${r[3] eq 'Rejected' ? 'Resubmit' : 'Apply'}</button></c:otherwise></c:choose></div></c:forEach></section></c:if></div>

<t:dlg name="pw" title="Change password"><form method="post" action="${ctx}/profile" class="stk">${CS}<input type="hidden" name="op" value="pw"><label>Current password<input type="password" name="cur" autocomplete="current-password"></label><label>New password<input type="password" name="n1" autocomplete="new-password"></label><label>Confirm new password<input type="password" name="n2" autocomplete="new-password"></label><small>At least 8 characters with a letter and a number.</small><t:err d="pw"/><button class="btn" type="submit">Change password</button></form></t:dlg>
<c:if test="${me.type eq 'student'}">
<c:set var="docAction" value="/profile"/>
<c:set var="docList" value="${cat.docs['Runner']}"/><c:set var="docName" value="apply-runner"/><c:set var="docHidden"><input type="hidden" name="op" value="apply"><input type="hidden" name="role" value="runner"></c:set>
<t:dlg name="apply-runner" title="Apply for Runner role"><%@ include file="/WEB-INF/views/common/docs.jspf" %></t:dlg>
<c:set var="docList" value="${cat.docs['Driver']}"/><c:set var="docName" value="apply-driver"/><c:set var="docHidden"><input type="hidden" name="op" value="apply"><input type="hidden" name="role" value="driver"></c:set>
<t:dlg name="apply-driver" title="Apply for Driver role"><%@ include file="/WEB-INF/views/common/docs.jspf" %></t:dlg>
</c:if>
<%@ include file="/WEB-INF/views/common/bottom.jspf" %>
<%@ include file="/WEB-INF/views/common/end.jspf" %>

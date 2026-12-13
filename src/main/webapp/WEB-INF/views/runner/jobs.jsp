<%-- Runner: delivery jobs. Refreshes by itself. --%>
<%@ include file="/WEB-INF/views/common/top.jspf" %>
<c:set var="full" value="${fn:length(mine) ge 2}"/>
<div class="live" data-n="${fn:length(open)}" data-toast="New delivery job available">
<div class="top"><div><h1>Delivery jobs</h1><p>${fn:length(open)} open · ${fn:length(mine)} of 2 active</p></div></div>
<div class="lay"><div class="stk"><div class="stage" style="height:340px"><div class="ov ovt"><div class="glass"><b>Yellow pins</b> mark stalls with food waiting for a runner.</div></div></div>
<c:forEach var="o" items="${mine}"><section class="card stk" style="border-color:var(--sam)"><div class="row"><h2>${o.code}</h2><t:chip s="${o.status}"/><span class="sp"></span><b class="num">${sh:rm(o.runnerEarning)}</b></div>
<div class="grid2"><div><small>Pickup</small><p><b>${fn:escapeXml(o.vendorName)}</b><br>${fn:escapeXml(o.vendorPlace)}</p></div><div><small>Drop-off</small><p><b>${fn:escapeXml(o.dropOff)}</b><br>${fn:escapeXml(o.studentName)}<c:if test="${not empty o.studentPhone}"> · <a href="tel:${sh:tel(o.studentPhone)}">${fn:escapeXml(o.studentPhone)}</a></c:if></p></div></div>
<small>${fn:escapeXml(o.itemsText)}</small>
<div class="row"><c:forEach var="s" items="${['Waiting for food','Picked up','On the way','Delivered']}" varStatus="k"><t:chip s="${s}" c="${k.index le o.jobStep ? 'ok' : 'n'}"/></c:forEach></div>
<form method="post" action="${ctx}/runner/jobs" class="row">${CS}<input type="hidden" name="id" value="${o.id}"><c:choose>
<c:when test="${o.status eq 'Accepted' or o.status eq 'Preparing'}"><button class="btn" type="button" disabled>Waiting for the vendor</button></c:when>
<c:when test="${o.status eq 'Ready'}"><button class="btn" type="submit" name="op" value="step">Picked up</button></c:when>
<c:when test="${o.status eq 'Picked Up'}"><button class="btn" type="submit" name="op" value="step">On the way</button></c:when>
<c:otherwise><input name="code" inputmode="numeric" maxlength="4" placeholder="4-digit code" style="width:150px" aria-label="Delivery code"><button class="btn" type="submit" name="op" value="deliver">Delivered</button></c:otherwise></c:choose>
<c:if test="${o.status eq 'Picked Up' or o.status eq 'On the Way'}"><button type="button" class="btn g s" data-open="prob${o.id}">Report problem</button></c:if></form>
<c:if test="${o.status eq 'On the Way'}"><small>Ask the student for the 4-digit delivery code shown in their order.</small></c:if>
<c:if test="${param.id eq o.id and param.op ne 'accept' and dlg ne 'spot'}"><div class="err" role="alert">${fn:escapeXml(err)}</div></c:if></section></c:forEach></div>
<section class="stk"><h2>Open jobs</h2><c:choose><c:when test="${not empty open}"><c:forEach var="o" items="${open}"><div class="card" style="padding:16px"><div class="row"><b>${fn:escapeXml(o.vendorName)}</b><span class="sp"></span><b class="num" style="color:var(--leaf2)">${sh:rm(o.runnerEarning)}</b></div><small style="display:block;margin:4px 0 10px"><t:ic n="pin"/> to ${fn:escapeXml(o.locName)} · <t:chip s="${o.status eq 'Ready' ? 'Food ready' : o.status}" c="n"/></small><form method="post" action="${ctx}/runner/jobs" class="inl">${CS}<input type="hidden" name="id" value="${o.id}"><button class="btn s" type="submit" name="op" value="accept" ${full ? 'disabled' : ''}>Accept job</button></form></div></c:forEach></c:when>
<c:otherwise><div class="card empty"><t:ic n="bike"/><h3>No delivery jobs available right now</h3><p>This page refreshes by itself.</p></div></c:otherwise></c:choose><c:if test="${full}"><small>You can hold at most 2 active jobs.</small></c:if>
<c:if test="${not empty err and (param.op eq 'accept' or empty param.id)}"><p class="err" role="alert">${fn:escapeXml(err)}</p></c:if></section></div></div>

<c:forEach var="o" items="${mine}"><t:dlg name="prob${o.id}" title="Report a problem"><p>Use this when you cannot reach the student at ${fn:escapeXml(o.dropOff)}<c:if test="${not empty o.studentPhone}"> after calling <a href="tel:${sh:tel(o.studentPhone)}">${fn:escapeXml(o.studentPhone)}</a></c:if>.</p><form method="post" action="${ctx}/runner/jobs" class="row">${CS}<input type="hidden" name="id" value="${o.id}"><button class="btn" type="submit" name="op" value="issue">Student unreachable</button><button class="btn g" type="button" data-close>Back</button></form></t:dlg></c:forEach>
<c:if test="${not empty spotOrder}"><t:dlg name="spot" title="Hygiene spot-check"><form method="post" action="${ctx}/runner/jobs" enctype="multipart/form-data" class="stk">${CS}<input type="hidden" name="op" value="spot"><input type="hidden" name="id" value="${spotOrder.id}"><input type="hidden" name="dlg" value="spot"><p class="mut">This pickup at <b style="color:var(--ink)">${fn:escapeXml(spotOrder.vendorName)}</b> was picked at random. The vendor will not see who answered.</p>
<c:forEach var="q" items="${cat.hygieneQuestions}" varStatus="s"><fieldset style="border:1px solid var(--line);border-radius:14px;padding:12px"><legend style="font-weight:600;padding:0 6px">${q}</legend><div class="row"><label class="opt" style="flex:1"><input type="radio" name="q${s.index}" value="y">Yes</label><label class="opt" style="flex:1"><input type="radio" name="q${s.index}" value="n">No</label></div></fieldset></c:forEach>
<label>Photo (optional)<input type="file" name="ph" accept="image/png,image/jpeg"></label><t:err d="spot"/><button class="btn" type="submit">Submit checklist</button></form></t:dlg></c:if>
<%@ include file="/WEB-INF/views/common/bottom.jspf" %>
<%@ include file="/WEB-INF/views/common/end.jspf" %>

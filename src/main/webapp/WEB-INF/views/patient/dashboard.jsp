<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="title" value="Dashboard"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="d-flex justify-content-between align-items-end flex-wrap gap-2 mb-3">
  <div>
    <h1 class="page-title">Hello, <c:out value="${sessionScope.user.name}"/></h1>
    <p class="muted m-0">${fn:length(upcoming)} upcoming &middot; ${completedCount} completed &middot; ${totalCount} in total</p>
  </div>
  <a class="btn btn-primary" href="${ctx}/patient/doctors">Book an appointment</a>
</div>

<h2 class="h4 mt-4 mb-3">Your next visits</h2>
<div class="panel panel-tight">
  <c:choose>
    <c:when test="${empty upcoming}">
      <p class="muted p-4 m-0">You have nothing booked. <a href="${ctx}/patient/doctors">Find a doctor</a> to pick a time.</p>
    </c:when>
    <c:otherwise>
      <c:forEach var="a" items="${upcoming}" end="4">
        <div class="doc-row">
          <div>
            <p class="doc-name"><c:out value="${a.doctorName}"/></p>
            <span class="muted"><c:out value="${a.specialization}"/></span>
          </div>
          <div class="text-end">
            <strong>${a.date}</strong> at <strong>${a.timeSlot}</strong>
          </div>
        </div>
      </c:forEach>
    </c:otherwise>
  </c:choose>
</div>
<p class="mt-3"><a href="${ctx}/patient/appointments">See all appointments and history</a></p>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>

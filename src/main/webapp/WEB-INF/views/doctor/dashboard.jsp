<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="title" value="Schedule"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="d-flex justify-content-between align-items-start flex-wrap gap-3 mb-4">
  <div>
    <h1 class="page-title"><c:out value="${sessionScope.user.name}"/></h1>
    <p class="muted m-0"><c:out value="${sessionScope.user.specialization}"/> &middot; Today is ${today}</p>
    <p class="m-0 mt-1"><strong>${todayPending}</strong> to see today &middot; <strong>${upcomingPending}</strong> booked on later days</p>
  </div>
  <form method="post" action="${ctx}/doctor/dashboard" class="panel py-2 px-3 d-flex align-items-center gap-3 m-0">
    <input type="hidden" name="action" value="availability">
    <div>
      <div class="fw-semibold">Accepting new appointments</div>
      <span class="pill ${sessionScope.user.available ? 'pill-open' : 'pill-away'}">${sessionScope.user.available ? 'Yes' : 'No, you are hidden from booking'}</span>
    </div>
    <button class="btn btn-sm ${sessionScope.user.available ? 'btn-outline-secondary' : 'btn-primary'}" name="available" value="${sessionScope.user.available ? 'false' : 'true'}">
      ${sessionScope.user.available ? 'Pause bookings' : 'Resume bookings'}
    </button>
  </form>
</div>

<h2 class="h4 mb-3">Today</h2>
<div class="panel panel-tight mb-4">
  <c:set var="rows" value="${todayList}" scope="request"/>
  <c:set var="showActions" value="${true}" scope="request"/>
  <c:set var="emptyText" value="No appointments today." scope="request"/>
  <%@ include file="/WEB-INF/jspf/doctorTable.jspf" %>
</div>

<h2 class="h4 mb-3">Upcoming</h2>
<div class="panel panel-tight mb-4">
  <c:set var="rows" value="${upcomingList}" scope="request"/>
  <c:set var="showActions" value="${true}" scope="request"/>
  <c:set var="emptyText" value="Nothing booked for later days yet." scope="request"/>
  <%@ include file="/WEB-INF/jspf/doctorTable.jspf" %>
</div>

<h2 class="h4 mb-3">Recent history</h2>
<div class="panel panel-tight">
  <c:set var="rows" value="${pastList}" scope="request"/>
  <c:set var="showActions" value="${true}" scope="request"/>
  <c:set var="emptyText" value="No past appointments." scope="request"/>
  <%@ include file="/WEB-INF/jspf/doctorTable.jspf" %>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>

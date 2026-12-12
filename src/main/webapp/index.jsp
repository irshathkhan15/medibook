<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="title" value="Book a doctor"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<section class="hero">
  <div class="row align-items-center g-5">
    <div class="col-lg-7">
      <h1>See a doctor without waiting in line.</h1>
      <p class="lead muted mt-3" style="max-width:34rem">Pick a specialist, choose a free time slot and book in under a minute. Doctors see their day at a glance and update each visit as it happens.</p>
      <div class="d-flex gap-2 mt-4 flex-wrap">
        <c:choose>
          <c:when test="${not empty sessionScope.role}">
            <a class="btn btn-primary btn-lg" href="${ctx}/${sessionScope.role}/dashboard">Go to my dashboard</a>
          </c:when>
          <c:otherwise>
            <a class="btn btn-primary btn-lg" href="${ctx}/register">Create a patient account</a>
            <a class="btn btn-outline-primary btn-lg" href="${ctx}/login">Log in</a>
          </c:otherwise>
        </c:choose>
      </div>
      <p class="muted mt-3 mb-0">Are you a doctor? <a href="${ctx}/login?role=doctor">Log in to your schedule</a>.</p>
    </div>
    <div class="col-lg-5">
      <div class="slot-sheet" aria-hidden="true">
        <div class="head">Dr. Arun Kumar</div>
        <div class="muted small">Cardiology &middot; Morning slots</div>
        <div class="slot-grid">
          <div class="slot taken">09:00</div><div class="slot">09:30</div><div class="slot taken">10:00</div><div class="slot">10:30</div>
          <div class="slot">11:00</div><div class="slot mine">11:30</div><div class="slot taken">12:00</div><div class="slot">12:30</div>
        </div>
      </div>
    </div>
  </div>
</section>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>

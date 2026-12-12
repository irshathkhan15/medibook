<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="title" value="Book appointment"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<a href="${ctx}/patient/doctors" class="small">&larr; Back to doctors</a>
<h1 class="page-title mt-2">Book with <c:out value="${doctor.name}"/></h1>
<p class="muted"><c:out value="${doctor.specialization}"/> &middot; ${doctor.experienceYears} years experience &middot; Fee &#8377;${doctor.consultationFee.intValue()}</p>

<div class="panel">
  <form method="get" action="${ctx}/patient/book" class="mb-4" style="max-width:16rem">
    <input type="hidden" name="doctorId" value="${doctor.id}">
    <label class="form-label" for="date">Date</label>
    <input class="form-control" type="date" id="date" name="date" value="${date}" min="${minDate}" max="${maxDate}" onchange="this.form.submit()">
    <noscript><button class="btn btn-outline-primary mt-2" type="submit">Show slots</button></noscript>
  </form>

  <c:choose>
    <c:when test="${empty slots}">
      <div class="alert alert-info m-0">No free slots on ${date}. Try another date.</div>
    </c:when>
    <c:otherwise>
      <form method="post" action="${ctx}/patient/book">
        <input type="hidden" name="doctorId" value="${doctor.id}">
        <input type="hidden" name="date" value="${date}">
        <fieldset class="mb-3">
          <legend class="form-label fs-6">Free slots on ${date}</legend>
          <div class="slot-pick-grid">
            <c:forEach var="s" items="${slots}">
              <label class="slot-choice"><input type="radio" name="slot" value="${s}" required><span>${s}</span></label>
            </c:forEach>
          </div>
        </fieldset>
        <div class="mb-3" style="max-width:36rem">
          <label class="form-label" for="reason">Reason for visit (optional)</label>
          <textarea class="form-control" id="reason" name="reason" rows="2" maxlength="255"></textarea>
        </div>
        <button class="btn btn-primary" type="submit">Book appointment</button>
      </form>
    </c:otherwise>
  </c:choose>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>

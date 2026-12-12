<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="title" value="Find a doctor"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<h1 class="page-title">Find a doctor</h1>
<p class="muted">Filter by specialization, then pick a doctor to see free time slots.</p>

<form method="get" action="${ctx}/patient/doctors" class="d-flex gap-2 align-items-end flex-wrap mb-3">
  <div>
    <label class="form-label" for="specialization">Specialization</label>
    <select class="form-select" id="specialization" name="specialization" onchange="this.form.submit()">
      <option value="">All specializations</option>
      <c:forEach var="s" items="${specializations}">
        <option value="<c:out value='${s}'/>" ${s == selectedSpecialization ? 'selected' : ''}><c:out value="${s}"/></option>
      </c:forEach>
    </select>
  </div>
  <noscript><button class="btn btn-primary" type="submit">Filter</button></noscript>
  <c:if test="${not empty selectedSpecialization}"><a class="btn btn-link" href="${ctx}/patient/doctors">Clear filter</a></c:if>
</form>

<div class="panel panel-tight">
  <c:choose>
    <c:when test="${empty doctors}"><p class="muted p-4 m-0">No doctors found for this specialization.</p></c:when>
    <c:otherwise>
      <c:forEach var="d" items="${doctors}">
        <div class="doc-row">
          <div>
            <p class="doc-name"><c:out value="${d.name}"/></p>
            <span class="muted"><c:out value="${d.specialization}"/> &middot; ${d.experienceYears} years experience &middot; Fee &#8377;${d.consultationFee.intValue()}</span>
          </div>
          <div class="d-flex align-items-center gap-3">
            <span class="pill ${d.available ? 'pill-open' : 'pill-away'}">${d.available ? 'Accepting appointments' : 'Not available'}</span>
            <c:choose>
              <c:when test="${d.available}"><a class="btn btn-primary" href="${ctx}/patient/book?doctorId=${d.id}">Check availability</a></c:when>
              <c:otherwise><button class="btn btn-outline-secondary" disabled>Unavailable</button></c:otherwise>
            </c:choose>
          </div>
        </div>
      </c:forEach>
    </c:otherwise>
  </c:choose>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>

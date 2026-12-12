<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="title" value="My appointments"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="d-flex justify-content-between align-items-end flex-wrap gap-2 mb-3">
  <h1 class="page-title m-0">My appointments</h1>
  <a class="btn btn-primary" href="${ctx}/patient/doctors">Book another</a>
</div>
<div class="panel panel-tight">
  <c:choose>
    <c:when test="${empty appointments}">
      <p class="muted p-4 m-0">No appointments yet. <a href="${ctx}/patient/doctors">Find a doctor</a> to get started.</p>
    </c:when>
    <c:otherwise>
      <div class="table-responsive">
        <table class="table table-clean align-middle">
          <thead><tr><th>Date</th><th>Time</th><th>Doctor</th><th>Specialization</th><th>Reason</th><th>Status</th><th></th></tr></thead>
          <tbody>
            <c:forEach var="a" items="${appointments}">
              <tr>
                <td>${a.date}</td>
                <td>${a.timeSlot}</td>
                <td><c:out value="${a.doctorName}"/></td>
                <td><c:out value="${a.specialization}"/></td>
                <td><c:out value="${empty a.reason ? '-' : a.reason}"/></td>
                <td><span class="pill pill-${a.status.toLowerCase()}">${a.status}</span></td>
                <td>
                  <c:if test="${a.status == 'BOOKED'}">
                    <form method="post" action="${ctx}/patient/appointments" class="m-0">
                      <input type="hidden" name="id" value="${a.id}">
                      <button class="btn btn-sm btn-outline-danger" type="submit" onclick="return confirm('Cancel this appointment?')">Cancel</button>
                    </form>
                  </c:if>
                </td>
              </tr>
            </c:forEach>
          </tbody>
        </table>
      </div>
    </c:otherwise>
  </c:choose>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>

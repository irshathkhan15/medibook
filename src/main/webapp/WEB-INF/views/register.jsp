<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="title" value="Create account"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="row justify-content-center">
  <div class="col-md-8 col-lg-6">
    <h1 class="page-title">Create a patient account</h1>
    <p class="muted">Doctor accounts are created by the hospital.</p>
    <div class="panel">
      <c:if test="${not empty error}"><div class="alert alert-danger" role="alert"><c:out value="${error}"/></div></c:if>
      <form method="post" action="${ctx}/register">
        <div class="mb-3">
          <label class="form-label" for="name">Full name</label>
          <input class="form-control" id="name" name="name" required maxlength="100" value="<c:out value='${param.name}'/>">
        </div>
        <div class="mb-3">
          <label class="form-label" for="email">Email</label>
          <input class="form-control" type="email" id="email" name="email" required value="<c:out value='${param.email}'/>">
        </div>
        <div class="mb-3">
          <label class="form-label" for="password">Password</label>
          <input class="form-control" type="password" id="password" name="password" required minlength="6" aria-describedby="pwHelp">
          <div id="pwHelp" class="form-text">At least 6 characters.</div>
        </div>
        <div class="row">
          <div class="col-md-6 mb-3">
            <label class="form-label" for="phone">Phone (10 digits)</label>
            <input class="form-control" id="phone" name="phone" required pattern="\d{10}" inputmode="numeric" maxlength="10" value="<c:out value='${param.phone}'/>">
          </div>
          <div class="col-6 col-md-3 mb-3">
            <label class="form-label" for="age">Age</label>
            <input class="form-control" type="number" id="age" name="age" required min="1" max="120" value="<c:out value='${param.age}'/>">
          </div>
          <div class="col-6 col-md-3 mb-3">
            <label class="form-label" for="gender">Gender</label>
            <select class="form-select" id="gender" name="gender" required>
              <option value="">Select</option>
              <c:forEach var="g" items="Male,Female,Other">
                <option value="${g}" ${param.gender == g ? 'selected' : ''}>${g}</option>
              </c:forEach>
            </select>
          </div>
        </div>
        <button class="btn btn-primary w-100" type="submit">Create account</button>
      </form>
    </div>
    <p class="muted mt-3">Already registered? <a href="${ctx}/login">Log in</a>.</p>
  </div>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>

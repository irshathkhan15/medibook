<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="title" value="Log in"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="role" value="${not empty selectedRole ? selectedRole : param.role}"/>
<div class="row justify-content-center">
  <div class="col-md-6 col-lg-5">
    <h1 class="page-title">Log in</h1>
    <p class="muted">Choose how you use MediBook.</p>
    <div class="panel">
      <c:if test="${not empty error}"><div class="alert alert-danger" role="alert"><c:out value="${error}"/></div></c:if>
      <form method="post" action="${ctx}/login">
        <div class="role-switch mb-3" role="radiogroup" aria-label="Account type">
          <label><input type="radio" name="role" value="patient" ${role != 'doctor' ? 'checked' : ''}><span>Patient</span></label>
          <label><input type="radio" name="role" value="doctor" ${role == 'doctor' ? 'checked' : ''}><span>Doctor</span></label>
        </div>
        <div class="mb-3">
          <label class="form-label" for="email">Email</label>
          <input class="form-control" type="email" id="email" name="email" required autofocus value="<c:out value='${param.email}'/>">
        </div>
        <div class="mb-3">
          <label class="form-label" for="password">Password</label>
          <input class="form-control" type="password" id="password" name="password" required>
        </div>
        <button class="btn btn-primary w-100" type="submit">Log in</button>
      </form>
    </div>
    <p class="muted mt-3">New patient? <a href="${ctx}/register">Create an account</a>.</p>
    <p class="muted small">Demo doctor login: <code>arun@medibook.com</code> / <code>doctor123</code></p>
  </div>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>

<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="title" value="Something went wrong"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="panel text-center">
  <h1 class="page-title">We couldn't load that page</h1>
  <p class="muted">The page may not exist, or the server hit a problem. Try again, or go back to the start.</p>
  <a class="btn btn-primary" href="${ctx}/">Back to home</a>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>

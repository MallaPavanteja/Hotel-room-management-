<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="${registration ? 'Create account' : 'Login'}"/>
<%@ include file="header.jspf" %>
<div class="login-layout">
  <section class="login-intro">
     <p class="eyebrow">HAVEN HOTEL</p>
     <h1>Welcome to your<br>Haven Hotel.</h1>
     <p class="login-lead">Sign in to browse and reserve a room, or manage the hotel's room inventory as an administrator.</p>
     <div class="login-feature"><span class="feature-icon">✓</span><div><strong>Comfort starts here</strong><p>See room types, nightly prices and real-time availability.</p></div></div>
     <div class="login-feature"><span class="feature-icon">✓</span><div><strong>Easy room reservations</strong><p>Reserve an available room and view your bookings.</p></div></div>
  </section>
  <section class="panel login-panel">
    <h2><c:out value="${pageTitle}"/></h2>
    <p class="sub login-sub">${registration ? 'Register to reserve hotel rooms.' : 'Enter your email address and password.'}</p>
    <c:if test="${not empty error}"><div class="notice error" role="alert"><c:out value="${error}"/></div></c:if>
    <c:if test="${not empty success}"><div class="notice success" role="status"><c:out value="${success}"/></div></c:if>
    <form method="post" action="${base}/${registration ? 'register' : 'login'}" class="login-form">
      <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
      <c:if test="${registration}"><div class="field"><label for="name">Full name</label><input id="name" name="name" type="text" required maxlength="100" autocomplete="name" value="<c:out value='${name}'/>" placeholder="Your name"></div></c:if>
      <div class="field"><label for="email">Email address</label><input id="email" name="email" type="email" required maxlength="120" autocomplete="email" placeholder="you@example.com" value="<c:out value='${email}'/>"></div>
      <div class="field"><label for="password">Password</label><input id="password" name="password" type="password" required maxlength="128" ${registration ? 'minlength="8"' : ''} autocomplete="${registration ? 'new-password' : 'current-password'}" placeholder="Enter password"></div>
      <c:if test="${registration}"><div class="field"><label for="confirm">Confirm password</label><input id="confirm" name="confirm" type="password" required minlength="8" maxlength="128" autocomplete="new-password" placeholder="Confirm password"></div></c:if>
      <button class="button primary" type="submit">${registration ? 'Create account' : 'Sign in'}</button>
    </form>
    <p class="login-bottom"><c:choose><c:when test="${registration}">Already registered? <a href="${base}/login">Sign in</a></c:when><c:otherwise>New customer? <a href="${base}/register">Create an account</a></c:otherwise></c:choose></p>
  </section>
</div>
<%@ include file="footer.jspf" %>

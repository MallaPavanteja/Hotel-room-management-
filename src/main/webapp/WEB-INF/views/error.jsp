<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Room management error" />
<%@ include file="header.jspf" %>
<div class="panel error-panel">
    <p class="eyebrow">ERROR ${statusCode}</p>
    <h1>Something went wrong</h1>
    <p><c:out value="${message}"/></p>
    <c:if test="${databaseError}">
        <ol>
            <li>Make sure the MySQL server is running.</li>
            <li>Run the provided <code>database/hotel_db.sql</code> in MySQL Workbench.</li>
            <li>Check the MySQL username, password and port in <code>DBConnection.java</code>.</li>
            <li>Check the Tomcat console for the detailed database error.</li>
        </ol>
    </c:if>
    <a href="${base}/${sessionScope.role eq 'ADMIN' ? 'rooms' : sessionScope.role eq 'CUSTOMER' ? 'customer/rooms' : 'login'}" class="button primary">Back to home</a>
</div>
<%@ include file="footer.jspf" %>

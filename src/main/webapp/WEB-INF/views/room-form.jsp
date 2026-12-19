<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="${edit ? 'Edit room' : 'Add room'}" />
<%@ include file="header.jspf" %>
<a class="back" href="${base}/rooms">&larr; Back to room inventory</a>
<div class="page-head"><div><h1>${edit ? 'Edit room' : 'Add room'}</h1><p class="sub">${edit ? 'Update the room details and its availability.' : 'Enter details for a new hotel room.'}</p></div></div>
<section class="panel form-panel">
    <h2>Room details</h2>
    <c:if test="${not empty error}"><div class="notice error" role="alert"><c:out value="${error}"/></div></c:if>
    <form method="post" action="${base}/rooms/${edit ? 'edit' : 'add'}">
        <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
        <c:if test="${edit}"><input type="hidden" name="id" value="${roomId}"></c:if>
        <div class="form-grid">
            <div class="field"><label for="roomNumber">Room number</label><input id="roomNumber" name="roomNumber" maxlength="15" pattern="[A-Za-z0-9][A-Za-z0-9\-]{0,14}" required placeholder="e.g. 301" value="<c:out value='${roomNumber}'/>"><small>Letters, numbers and hyphens. Must be unique.</small></div>
            <div class="field"><label for="roomType">Room type</label><select id="roomType" name="roomType" required><option value="">Select room type</option><c:forEach var="type" items="${types}"><option value="<c:out value='${type}'/>" ${roomType eq type ? 'selected' : ''}><c:out value="${type}"/></option></c:forEach></select></div>
            <div class="field"><label for="price">Price per night (&#8377;)</label><input id="price" name="price" type="number" min="0.01" max="99999999.99" step="0.01" required placeholder="e.g. 2500.00" value="<c:out value='${price}'/>"></div>
            <div class="field"><label for="availability">Availability</label><select id="availability" name="availability" required><option value="true" ${availability eq 'true' ? 'selected' : ''}>Available</option><option value="false" ${availability eq 'false' ? 'selected' : ''}>Unavailable</option></select></div>
        </div>
        <div class="form-actions"><a class="button secondary" href="${base}/rooms">Cancel</a><button class="button primary" type="submit">${edit ? 'Save changes' : 'Add room'}</button></div>
    </form>
</section>
<%@ include file="footer.jspf" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Room inventory" />
<%@ include file="header.jspf" %>
<fmt:setLocale value="en_IN" />
<div class="page-head">
    <div><p class="eyebrow">ADMIN DASHBOARD</p><h1>Room inventory</h1><p class="sub">Manage room details, nightly rates and availability. Complete active bookings from Bookings before releasing or deleting a booked room.</p></div>
    <a class="button primary" href="${base}/rooms/add">+ Add room</a>
</div>
<c:if test="${not empty success}"><div class="notice success" role="status"><c:out value="${success}"/></div></c:if>
<div class="stats">
    <article class="stat"><span class="stat-label">Total rooms</span><strong>${totalRooms}</strong><span>All room records</span></article>
    <article class="stat available"><span class="stat-label">Available rooms</span><strong>${availableRooms}</strong><span>Ready to accommodate guests</span></article>
    <article class="stat unavailable"><span class="stat-label">Unavailable rooms</span><strong>${unavailableRooms}</strong><span>Not currently available</span></article>
</div>
<section class="panel">
    <div class="panel-head"><h2>All rooms</h2><span class="count">${fn:length(rooms)} shown</span></div>
    <form class="filters" method="get" action="${base}/rooms">
        <div class="field search"><label for="q">Room number</label><input id="q" name="q" placeholder="Search room number" value="<c:out value='${q}'/>" maxlength="15"></div>
        <div class="field"><label for="type">Room type</label><select id="type" name="type"><option value="">All types</option><c:forEach var="type" items="${types}"><option value="<c:out value='${type}'/>" ${selectedType eq type ? 'selected' : ''}><c:out value="${type}"/></option></c:forEach></select></div>
        <div class="field"><label for="availability">Availability</label><select id="availability" name="availability"><option value="">All statuses</option><option value="true" ${selectedAvailability eq 'true' ? 'selected' : ''}>Available</option><option value="false" ${selectedAvailability eq 'false' ? 'selected' : ''}>Unavailable</option></select></div>
        <div class="filter-actions"><button class="button primary" type="submit">Search</button><a href="${base}/rooms" class="button secondary">Reset</a></div>
    </form>
    <div class="table-wrap">
        <table>
            <thead><tr><th>Room number</th><th>Room type</th><th>Price / night</th><th>Availability</th><th>Actions</th></tr></thead>
            <tbody>
                <c:forEach var="room" items="${rooms}">
                    <tr>
                        <td><span class="room-number"><c:out value="${room.roomNumber}"/></span></td>
                        <td><c:out value="${room.roomType}"/></td>
                        <td class="price">&#8377; <fmt:formatNumber value="${room.price}" minFractionDigits="2" maxFractionDigits="2"/></td>
                        <td><span class="status ${room.available ? 'yes' : 'no'}"><span class="dot"></span>${room.available ? 'Available' : 'Unavailable'}</span></td>
                        <td><div class="actions">
                            <a class="button compact secondary" href="${base}/rooms/edit?id=${room.id}">Edit</a>
                            <form action="${base}/rooms/delete" method="post" onsubmit="return confirm('Delete this room? This cannot be undone.');">
                                <input type="hidden" name="id" value="${room.id}">
                                <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
                                <button type="submit" class="button compact danger">Delete</button>
                            </form>
                        </div></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty rooms}"><tr><td colspan="5" class="empty">
                    <strong>No rooms found</strong>
                    <c:choose><c:when test="${totalRooms eq 0}"><p>Add your first room to begin.</p><a href="${base}/rooms/add" class="button primary">Add room</a></c:when><c:otherwise><p>Try changing your search or filters.</p><a href="${base}/rooms" class="button secondary">Clear filters</a></c:otherwise></c:choose>
                </td></tr></c:if>
            </tbody>
        </table>
    </div>
</section>
<%@ include file="footer.jspf" %>

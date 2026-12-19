<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="admin" value="${sessionScope.role eq 'ADMIN'}"/>
<c:set var="pageTitle" value="${customerManagement ? 'Customer management' : (admin ? 'All bookings' : 'My bookings')}"/>
<%@ include file="header.jspf" %>
<c:choose><c:when test="${customerManagement}">
<div class="page-head">
  <div><p class="eyebrow">ADMIN DASHBOARD</p><h1>Customer management</h1>
    <p class="sub">View registered customers, reservations and account status.</p></div>
</div>
<c:if test="${not empty success}"><div class="notice success" role="status"><c:out value="${success}"/></div></c:if>
<c:if test="${not empty error}"><div class="notice error" role="alert"><c:out value="${error}"/></div></c:if>
<div class="stats">
  <article class="stat"><span class="stat-label">Total customers</span><strong>${totalCustomers}</strong><span>Registered customer accounts</span></article>
  <article class="stat available"><span class="stat-label">Active booking customers</span><strong>${activeCustomers}</strong><span>Protected from deletion</span></article>
  <article class="stat unavailable"><span class="stat-label">Eligible for deletion</span><strong>${eligibleCustomers}</strong><span>No active reservations</span></article>
</div>
<div class="customer-policy"><strong>Customer account deletion</strong><p>Deleting removes the customer's name, email and login access while preserving booking history. Customers with active reservations cannot be deleted.
<c:if test="${automaticCleanup}"> Automatic cleanup runs daily, one calendar month after the latest completed or cancelled booking.</c:if></p></div>
<section class="panel">
  <div class="panel-head"><h2>All customers</h2><span class="count">${fn:length(customers)} shown</span></div>
  <form class="filters" method="get" action="${base}/admin/customers">
    <div class="field search"><label for="q">Name or email</label><input id="q" name="q" maxlength="120" value="<c:out value='${q}'/>" placeholder="Search customers"></div>
    <div class="field"><label for="status">Booking status</label><select id="status" name="status">
      <option value="">All statuses</option>
      <option value="active" ${selectedStatus eq 'active' ? 'selected' : ''}>Active booking</option>
      <option value="eligible" ${selectedStatus eq 'eligible' ? 'selected' : ''}>Eligible for deletion</option>
    </select></div>
    <div class="filter-actions"><button class="button primary">Search</button><a class="button secondary" href="${base}/admin/customers">Reset</a></div>
  </form>
  <div class="table-wrap"><table class="customer-table"><thead><tr>
    <th>Customer ID</th><th>Customer</th><th>Total bookings</th><th>Active bookings</th><th>Status</th>
    <c:if test="${automaticCleanup}"><th>Automatic deletion</th></c:if><th>Action</th>
  </tr></thead><tbody>
    <c:forEach var="customer" items="${customers}">
      <tr>
        <td>#${customer.id}</td>
        <td><strong><c:out value="${customer.name}"/></strong><span class="customer-email"><c:out value="${customer.email}"/></span></td>
        <td>${customer.bookings}</td><td>${customer.activeBookings}</td>
        <td><span class="status ${customer.activeBookings gt 0 ? 'yes' : 'no'}"><span class="dot"></span>${customer.activeBookings gt 0 ? 'Active booking' : 'Eligible'}</span></td>
        <c:if test="${automaticCleanup}"><td><c:choose><c:when test="${customer.activeBookings gt 0}">Protected</c:when><c:when test="${not empty customer.cleanupAt}"><fmt:formatDate value="${customer.cleanupAt}" pattern="dd MMM yyyy"/></c:when><c:otherwise>Not scheduled</c:otherwise></c:choose></td></c:if>
        <td>
          <c:choose>
            <c:when test="${customer.activeBookings gt 0}">
              <button disabled class="button compact customer-delete" title="Complete active bookings before deleting" aria-label="Delete customer unavailable"><span class="trash-icon" aria-hidden="true"></span>Delete</button>
            </c:when>
            <c:otherwise>
              <form method="post" action="${base}/admin/customers/delete" onsubmit="return confirm('Delete this customer account? Login access and personal details will be removed. Booking history will be retained.');">
                <input type="hidden" name="id" value="${customer.id}"><input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
                <button class="button danger compact customer-delete" title="Delete customer" aria-label="Delete customer account"><span class="trash-icon" aria-hidden="true"></span>Delete</button>
              </form>
            </c:otherwise>
          </c:choose>
        </td>
      </tr>
    </c:forEach>
    <c:if test="${empty customers}"><tr><td colspan="${automaticCleanup ? 7 : 6}" class="empty"><strong>No customers found</strong><p>Registered customers will appear here.</p></td></tr></c:if>
  </tbody></table></div>
</section>
</c:when><c:otherwise>
<fmt:setLocale value="en_IN"/>
<div class="page-head"><div><h1><c:out value="${pageTitle}"/></h1><p class="sub">${admin ? 'Review reservations and complete bookings to release rooms.' : 'Review or cancel your reservations.'}</p></div><a class="button secondary" href="${base}/${admin ? 'rooms' : 'customer/rooms'}">${admin ? 'Room inventory' : 'Available rooms'}</a></div>
<c:if test="${not empty success}"><div class="notice success" role="status"><c:out value="${success}"/></div></c:if>
<section class="panel"><div class="panel-head"><h2>Reservations</h2><span class="count">${fn:length(bookings)} total</span></div><div class="table-wrap">
<table><thead><tr><th>Booking ID</th><th>Room</th><c:if test="${admin}"><th>Customer</th></c:if><th>Rate / night</th><th>Status</th><th>Booked on</th><th>Actions</th></tr></thead>
<tbody>
<c:forEach var="booking" items="${bookings}">
<tr>
 <td>#${booking.id}</td><td><strong><c:out value="${booking.roomNumber}"/></strong><br><c:out value="${booking.roomType}"/></td>
 <c:if test="${admin}"><td><strong><c:out value="${booking.customerName}"/></strong><br><small><c:out value="${booking.customerEmail}"/></small></td></c:if>
 <td class="price">&#8377; <fmt:formatNumber value="${booking.price}" minFractionDigits="2" maxFractionDigits="2"/></td>
 <td><span class="status ${booking.status eq 'BOOKED' ? 'yes' : 'no'}"><c:out value="${booking.status}"/></span></td>
 <td><fmt:formatDate value="${booking.createdAt}" pattern="dd MMM yyyy"/></td>
 <td><c:if test="${booking.status eq 'BOOKED'}"><form method="post" action="${base}/${admin ? 'admin/complete' : 'customer/cancel'}" onsubmit="return confirm('${admin ? 'Complete this booking and release the room?' : 'Cancel this booking?'}');">
  <input type="hidden" name="id" value="${booking.id}"><input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>"><button class="button compact ${admin ? 'secondary' : 'danger'}">${admin ? 'Complete' : 'Cancel booking'}</button></form></c:if></td>
</tr>
</c:forEach>
<c:if test="${empty bookings}"><tr><td colspan="${admin ? 7 : 6}" class="empty"><strong>No bookings yet</strong><p>${admin ? 'Customer reservations will appear here.' : 'Reserve an available room to get started.'}</p></td></tr></c:if>
</tbody></table></div></section>
</c:otherwise></c:choose>
<%@ include file="footer.jspf" %>

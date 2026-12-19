<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="Available rooms"/>
<%@ include file="header.jspf" %>
<fmt:setLocale value="en_IN"/>
<div class="page-head">
  <div><p class="eyebrow">CUSTOMER DASHBOARD</p><h1>Available rooms</h1><p class="sub">Welcome, <c:out value="${sessionScope.userName}"/>. Choose the rooms you need for your stay.</p></div>
  <a class="button secondary" href="${base}/customer/bookings">My bookings</a>
</div>
<c:if test="${not empty success}"><div class="notice success" role="status"><c:out value="${success}"/></div></c:if>
<div class="availability-summary ${totalAvailable == 0 ? 'availability-none' : ''}"><span class="availability-total"><span class="dot"></span><strong>${totalAvailable}</strong> rooms available in total</span><a href="${base}/customer/rooms">Refresh availability</a></div>
<c:if test="${totalAvailable == 0}">
  <div class="notice no-rooms-notice" role="status"><strong>No rooms available right now.</strong> Check again later or review your bookings.</div>
</c:if>
<div class="room-cards">
<c:forEach var="group" items="${groups}" varStatus="loop">
  <article class="panel room-card ${group.count == 0 ? 'sold-out' : ''}">
    <div class="room-card-top"><span class="status ${group.count > 0 ? 'yes' : 'no'}"><span class="dot"></span>${group.count > 0 ? 'Available' : 'Unavailable'}</span><span class="room-count">${group.count} ${group.count == 1 ? 'room' : 'rooms'} available</span></div>
    <h2><c:out value="${group.roomType}"/> room</h2>
    <c:choose><c:when test="${group.count > 0}"><p class="sub room-numbers">${group.count == 1 ? 'Room' : 'Rooms'} <c:out value="${group.roomNumbers}"/></p></c:when>
      <c:otherwise><p class="sub room-numbers">No rooms available</p></c:otherwise></c:choose>
    <p class="card-rate">&#8377; <fmt:formatNumber value="${group.price}" minFractionDigits="2" maxFractionDigits="2"/> <small>/ room / night</small></p>
    <c:choose><c:when test="${group.count > 0}">
    <form method="post" action="${base}/customer/book" class="quantity-booking" data-rate="${group.price}">
      <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
      <input type="hidden" name="roomType" value="<c:out value='${group.roomType}'/>">
      <input type="hidden" name="price" value="${group.price}">
      <label for="quantity-${loop.index}">Number of rooms</label>
      <select name="quantity" id="quantity-${loop.index}" required>
        <c:forEach var="n" begin="1" end="${group.count}"><option value="${n}">${n} ${n == 1 ? 'room' : 'rooms'}</option></c:forEach>
      </select>
      <div class="booking-total"><span>Total per night</span><strong class="total-price" aria-live="polite">&#8377; <fmt:formatNumber value="${group.price}" minFractionDigits="2" maxFractionDigits="2"/></strong></div>
      <button class="button primary" type="submit">Book 1 room</button>
    </form>
    </c:when><c:otherwise>
      <div class="quantity-booking unavailable-booking">
        <label for="quantity-${loop.index}">Number of rooms</label>
        <select id="quantity-${loop.index}" disabled><option>0 rooms</option></select>
        <div class="booking-total"><span>Total per night</span><strong>&#8212;</strong></div>
        <button class="button primary" type="button" disabled>No rooms available</button>
      </div>
    </c:otherwise></c:choose>
  </article>
</c:forEach>
</div>
<c:if test="${empty groups}"><div class="panel empty"><strong>No rooms have been added yet</strong><p>Please check again later.</p><a class="button secondary" href="${base}/customer/bookings">My bookings</a></div></c:if>
<script>
(function () {
    const money = new Intl.NumberFormat('en-IN',{style:'currency',currency:'INR',minimumFractionDigits:2});
    document.querySelectorAll('form.quantity-booking').forEach(function (form) {
        const select = form.querySelector('select');
        const button = form.querySelector('button');
        function update() {
            const quantity = Number(select.value);
            form.querySelector('.total-price').textContent = money.format(Number(form.dataset.rate) * quantity);
            button.textContent = 'Book ' + quantity + (quantity === 1 ? ' room' : ' rooms');
        }
        select.addEventListener('change',update);
        form.addEventListener('submit', function (event) {
            if (!confirm('Reserve ' + select.value + (select.value === '1' ? ' room' : ' rooms') + ' at ' + form.querySelector('.total-price').textContent + ' per night?')) event.preventDefault();
        });
        update();
    });
})();
</script>
<%@ include file="footer.jspf" %>

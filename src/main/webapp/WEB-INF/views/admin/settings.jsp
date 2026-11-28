<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/include/header.jsp">
    <jsp:param name="pageTitle" value="System settings" />
</jsp:include>

<jsp:include page="/WEB-INF/include/sidebar.jsp" />

<main id="main-content" class="content">
    <section class="page-banner">
        <div>
            <h1>System settings</h1>
            <p>These values apply to every new booking and cancellation straight away.</p>
        </div>
        <div class="banner-art" aria-hidden="true"><i class="fa-solid fa-gear"></i></div>
    </section>

    <jsp:include page="/WEB-INF/include/flash.jsp" />

    <section class="card" aria-labelledby="settings-title">
        <h2 id="settings-title" class="card-title"><i class="fa-solid fa-sliders" aria-hidden="true"></i> Booking rules</h2>
        <form action="${pageContext.request.contextPath}/admin/settings" method="post" class="form-row">
            <input type="hidden" name="_csrf" value='<c:out value="${sessionScope.csrfToken}" />'>
            <div class="form-group">
                <label for="slotMinutes">Slot length (minutes)</label>
                <select id="slotMinutes" name="slotMinutes" required
                        class="${not empty errors.slotMinutes ? 'input-error' : ''}"
                        <c:if test="${not empty errors.slotMinutes}">aria-invalid="true" aria-describedby="slotMinutes-error"</c:if>>
                    <c:forEach var="m" items="${slotChoices}">
                        <option value="<c:out value='${m}' />"<c:if test="${form.slotMinutes == m}"> selected</c:if>><c:out value="${m}" /></option>
                    </c:forEach>
                </select>
                <c:if test="${not empty errors.slotMinutes}"><span id="slotMinutes-error" class="field-error" role="alert"><c:out value="${errors.slotMinutes}" /></span></c:if>
            </div>
            <div class="form-group">
                <label for="maxBookingsPerDay">Max bookings per professional per day</label>
                <input type="number" id="maxBookingsPerDay" name="maxBookingsPerDay" min="1" max="50" required value="<c:out value='${form.maxBookingsPerDay}' />"
                       class="${not empty errors.maxBookingsPerDay ? 'input-error' : ''}"
                       <c:if test="${not empty errors.maxBookingsPerDay}">aria-invalid="true" aria-describedby="maxBookingsPerDay-error"</c:if>>
                <c:if test="${not empty errors.maxBookingsPerDay}"><span id="maxBookingsPerDay-error" class="field-error" role="alert"><c:out value="${errors.maxBookingsPerDay}" /></span></c:if>
            </div>
            <div class="form-group">
                <label for="bookingWindowDays">Booking window (days ahead)</label>
                <input type="number" id="bookingWindowDays" name="bookingWindowDays" min="1" max="90" required value="<c:out value='${form.bookingWindowDays}' />"
                       class="${not empty errors.bookingWindowDays ? 'input-error' : ''}"
                       <c:if test="${not empty errors.bookingWindowDays}">aria-invalid="true" aria-describedby="bookingWindowDays-error"</c:if>>
                <c:if test="${not empty errors.bookingWindowDays}"><span id="bookingWindowDays-error" class="field-error" role="alert"><c:out value="${errors.bookingWindowDays}" /></span></c:if>
            </div>
            <div class="form-group">
                <label for="cancelBeforeHours">Cancel up to (hours before start)</label>
                <input type="number" id="cancelBeforeHours" name="cancelBeforeHours" min="0" max="72" required value="<c:out value='${form.cancelBeforeHours}' />"
                       class="${not empty errors.cancelBeforeHours ? 'input-error' : ''}"
                       <c:if test="${not empty errors.cancelBeforeHours}">aria-invalid="true" aria-describedby="cancelBeforeHours-error"</c:if>>
                <c:if test="${not empty errors.cancelBeforeHours}"><span id="cancelBeforeHours-error" class="field-error" role="alert"><c:out value="${errors.cancelBeforeHours}" /></span></c:if>
            </div>
            <div class="form-group form-action">
                <button type="submit" class="btn-primary">Save settings</button>
            </div>
        </form>
    </section>
</main>

<jsp:include page="/WEB-INF/include/footer.jsp" />

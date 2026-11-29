<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<jsp:include page="/WEB-INF/include/header.jsp">
    <jsp:param name="pageTitle" value="Patient dashboard" />
</jsp:include>

<jsp:include page="/WEB-INF/include/sidebar.jsp" />

<main id="main-content" class="content">
    <section class="page-banner">
        <div>
            <h1>Hello, <c:out value="${sessionScope.userName}" />!</h1>
            <p>Book a consultation, check your appointments and keep track of your health in one place.</p>
            <p><a class="btn-primary btn-inline" href="${pageContext.request.contextPath}/patient/book"><i class="fa-solid fa-stethoscope" aria-hidden="true"></i> Book new consultation</a></p>
        </div>
        <div class="banner-art" aria-hidden="true"><i class="fa-solid fa-user-doctor"></i></div>
    </section>

    <jsp:include page="/WEB-INF/include/flash.jsp" />

    <div class="stat-grid">
        <div class="stat-card">
            <span class="stat-icon" aria-hidden="true"><i class="fa-solid fa-calendar-check"></i></span>
            <div><p class="stat-label">Upcoming appointments</p><p class="stat-value"><c:out value="${dash.counts['upcoming']}" default="0" /></p></div>
        </div>
        <div class="stat-card">
            <span class="stat-icon stat-icon-success" aria-hidden="true"><i class="fa-solid fa-file-prescription"></i></span>
            <div><p class="stat-label">Advice received</p><p class="stat-value"><c:out value="${dash.counts['advice']}" default="0" /></p></div>
        </div>
        <div class="stat-card">
            <span class="stat-icon" aria-hidden="true"><i class="fa-solid fa-file-medical"></i></span>
            <div><p class="stat-label">Health records</p><p class="stat-value"><c:out value="${dash.counts['records']}" default="0" /></p></div>
        </div>
        <div class="stat-card">
            <span class="stat-icon stat-icon-success" aria-hidden="true"><i class="fa-solid fa-envelope"></i></span>
            <div><p class="stat-label">Unread messages</p><p class="stat-value"><c:out value="${dash.counts['unreadMessages']}" default="0" /></p></div>
        </div>
    </div>

    <section class="card section-gap">
        <div class="card-head">
            <h2 class="card-title"><i class="fa-solid fa-calendar-days" aria-hidden="true"></i> My upcoming appointments</h2>
            <a href="${pageContext.request.contextPath}/patient/appointments">View all bookings</a>
        </div>
        <c:choose>
            <c:when test="${empty dash.appointments}">
                <p class="empty-state">No upcoming appointments. <a href="${pageContext.request.contextPath}/patient/book">Book one now.</a></p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="table">
                        <caption class="visually-hidden">Your upcoming appointments</caption>
                        <thead><tr><th scope="col">Doctor</th><th scope="col">Date</th><th scope="col">Time</th><th scope="col">Status</th></tr></thead>
                        <tbody>
                            <c:forEach var="a" items="${dash.appointments}">
                                <tr>
                                    <td><span class="person"><span class="avatar avatar-sm" aria-hidden="true"><c:out value="${fn:toUpperCase(fn:substring(a.professionalName, 0, 1))}" /></span> <c:out value="${a.professionalName}" /></span></td>
                                    <td><c:out value="${a.date}" /></td>
                                    <td><c:out value="${a.startTime}" /></td>
                                    <td><c:choose>
                                <c:when test="${a.status == 'BOOKED'}"><span class="pill pill-success">Booked</span></c:when>
                                <c:when test="${a.status == 'COMPLETED'}"><span class="pill pill-info">Completed</span></c:when>
                                <c:otherwise><span class="pill pill-danger">Cancelled</span></c:otherwise>
                            </c:choose></td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </section>

    <section class="card">
        <h2 class="card-title"><i class="fa-solid fa-user-doctor" aria-hidden="true"></i> Consult our specialists</h2>
        <c:if test="${empty dash.professionals}"><p class="empty-state">No doctors are available right now.</p></c:if>
        <div class="specialist-grid">
            <c:forEach var="p" items="${dash.professionals}">
                <div class="specialist-card">
                    <span class="avatar avatar-lg" aria-hidden="true"><c:out value="${fn:toUpperCase(fn:substring(p.name, 0, 1))}" /></span>
                    <h3><c:out value="${p.name}" /></h3><p><c:out value="${p.specialization}" /></p>
                    <a class="btn-outline" href="${pageContext.request.contextPath}/patient/book?professionalId=${p.id}">Consult now</a>
                </div>
            </c:forEach>
        </div>
    </section>
</main>

<jsp:include page="/WEB-INF/include/footer.jsp" />

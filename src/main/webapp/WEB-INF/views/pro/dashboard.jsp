<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<jsp:include page="/WEB-INF/include/header.jsp">
    <jsp:param name="pageTitle" value="Professional dashboard" />
</jsp:include>

<jsp:include page="/WEB-INF/include/sidebar.jsp" />

<main id="main-content" class="content">
    <section class="page-banner">
        <div>
            <h1>Welcome back, <c:out value="${sessionScope.userName}" />!</h1>
            <p>See today's consultations and keep your working hours up to date so patients can book you.</p>
            <p><a class="btn-primary btn-inline" href="${pageContext.request.contextPath}/pro/schedule"><i class="fa-solid fa-calendar-plus" aria-hidden="true"></i> Manage availability</a></p>
        </div>
        <div class="banner-art" aria-hidden="true"><i class="fa-solid fa-stethoscope"></i></div>
    </section>

    <jsp:include page="/WEB-INF/include/flash.jsp" />

    <div class="stat-grid">
        <div class="stat-card">
            <span class="stat-icon" aria-hidden="true"><i class="fa-solid fa-calendar-check"></i></span>
            <div><p class="stat-label">Today's appointments</p><p class="stat-value"><c:out value="${dash.counts['today']}" default="0" /></p></div>
        </div>
        <div class="stat-card">
            <span class="stat-icon stat-icon-success" aria-hidden="true"><i class="fa-solid fa-clipboard-check"></i></span>
            <div><p class="stat-label">Upcoming consultations</p><p class="stat-value"><c:out value="${dash.counts['upcoming']}" default="0" /></p></div>
        </div>
        <div class="stat-card">
            <span class="stat-icon" aria-hidden="true"><i class="fa-solid fa-circle-check"></i></span>
            <div><p class="stat-label">Completed consultations</p><p class="stat-value"><c:out value="${dash.counts['completed']}" default="0" /></p></div>
        </div>
    </div>

    <section class="card">
        <div class="card-head">
            <h2 class="card-title"><i class="fa-solid fa-list-ul" aria-hidden="true"></i> Today's appointment queue</h2>
            <a href="${pageContext.request.contextPath}/pro/consultations">Open consultations</a>
        </div>
        <c:choose>
            <c:when test="${empty dash.appointments}">
                <p class="empty-state">No appointments today.</p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="table">
                        <caption class="visually-hidden">Appointments for today</caption>
                        <thead><tr><th scope="col">Time</th><th scope="col">Patient</th><th scope="col">Reason</th><th scope="col">Status</th></tr></thead>
                        <tbody>
                            <c:forEach var="a" items="${dash.appointments}">
                                <tr>
                                    <td><c:out value="${a.startTime}" /> - <c:out value="${a.endTime}" /></td>
                                    <td><span class="person"><span class="avatar avatar-sm" aria-hidden="true"><c:out value="${fn:toUpperCase(fn:substring(a.patientName, 0, 1))}" /></span> <c:out value="${a.patientName}" /></span></td>
                                    <td><c:out value="${a.reason}" default="-" /></td>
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
</main>

<jsp:include page="/WEB-INF/include/footer.jsp" />

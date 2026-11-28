<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/include/header.jsp">
    <jsp:param name="pageTitle" value="Consultations" />
</jsp:include>

<jsp:include page="/WEB-INF/include/sidebar.jsp" />

<main id="main-content" class="content">
    <section class="page-banner">
        <div>
            <h1>Consultations</h1>
            <p>Your appointments, newest first. Write the advice for a booked or completed appointment to mark it completed.</p>
        </div>
    </section>

    <jsp:include page="/WEB-INF/include/flash.jsp" />

    <c:set var="nBooked" value="0" />
    <c:set var="nDone" value="0" />
    <c:forEach var="a" items="${appointments}">
        <c:choose>
            <c:when test="${a.status == 'BOOKED'}"><c:set var="nBooked" value="${nBooked + 1}" /></c:when>
            <c:when test="${a.status == 'COMPLETED'}"><c:set var="nDone" value="${nDone + 1}" /></c:when>
        </c:choose>
    </c:forEach>
    <div class="stat-grid">
        <div class="stat-card">
            <span class="stat-icon" aria-hidden="true"><i class="fa-solid fa-calendar-check"></i></span>
            <div><p class="stat-label">To write up</p><p class="stat-value"><c:out value="${nBooked}" /></p></div>
        </div>
        <div class="stat-card">
            <span class="stat-icon stat-icon-success" aria-hidden="true"><i class="fa-solid fa-circle-check"></i></span>
            <div><p class="stat-label">Completed</p><p class="stat-value"><c:out value="${nDone}" /></p></div>
        </div>
    </div>

    <section class="card" aria-labelledby="appts-title">
        <h2 id="appts-title" class="card-title"><i class="fa-solid fa-stethoscope" aria-hidden="true"></i> Your appointments</h2>
        <c:choose>
            <c:when test="${empty appointments}">
                <p class="empty-state">No appointments yet. Patients can book you once you have set your working hours.</p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="table">
                        <caption class="visually-hidden">Your appointments</caption>
                        <thead>
                            <tr>
                                <th scope="col">Date</th><th scope="col">Time</th><th scope="col">Patient</th>
                                <th scope="col">Reason</th><th scope="col">Status</th><th scope="col">Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="a" items="${appointments}">
                                <tr>
                                    <td><c:out value="${a.date}" /></td>
                                    <td><c:out value="${a.startTime}" /> - <c:out value="${a.endTime}" /></td>
                                    <td><c:out value="${a.patientName}" /></td>
                                    <td><c:out value="${a.reason}" /></td>
                                    <td><span class="badge badge-${a.status}"><c:out value="${a.status}" /></span></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${a.status == 'BOOKED'}">
                                                <a class="btn-outline" href="${pageContext.request.contextPath}/pro/consultations?id=${a.appointmentId}">Write consultation</a>
                                            </c:when>
                                            <c:when test="${a.status == 'COMPLETED'}">
                                                <a class="btn-outline" href="${pageContext.request.contextPath}/pro/consultations?id=${a.appointmentId}">View / edit</a>
                                            </c:when>
                                        </c:choose>
                                    </td>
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

<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/include/header.jsp">
    <jsp:param name="pageTitle" value="Analytics" />
</jsp:include>

<jsp:include page="/WEB-INF/include/sidebar.jsp" />

<main id="main-content" class="content">
    <section class="page-banner">
        <div>
            <h1>Analytics</h1>
            <p>A read-only look at users, appointments and audit activity.</p>
        </div>
        <div class="banner-art" aria-hidden="true"><i class="fa-solid fa-chart-pie"></i></div>
    </section>

    <jsp:include page="/WEB-INF/include/flash.jsp" />

    <c:if test="${not empty report}">
        <div class="stat-grid">
            <div class="stat-card">
                <span class="stat-icon" aria-hidden="true"><i class="fa-solid fa-users"></i></span>
                <div><p class="stat-label">Total users</p><p class="stat-value"><c:out value="${report.totalUsers}" /></p></div>
            </div>
            <c:forEach var="e" items="${report.usersByRole}">
                <div class="stat-card">
                    <span class="stat-icon stat-icon-success" aria-hidden="true"><i class="fa-solid fa-user"></i></span>
                    <div><p class="stat-label"><c:out value="${e.key}" /></p><p class="stat-value"><c:out value="${e.value}" /></p></div>
                </div>
            </c:forEach>
            <div class="stat-card">
                <span class="stat-icon stat-icon-danger" aria-hidden="true"><i class="fa-solid fa-eye"></i></span>
                <div><p class="stat-label">Record views, last 30 days</p><p class="stat-value"><c:out value="${report.viewRecordsLast30Days}" /></p></div>
            </div>
        </div>

        <div class="two-col section-gap">
            <section class="card" aria-labelledby="status-title">
                <h2 id="status-title" class="card-title"><i class="fa-solid fa-calendar-check" aria-hidden="true"></i> Appointments by status</h2>
                <div class="table-wrap">
                    <table class="table">
                        <caption class="visually-hidden">Appointments by status</caption>
                        <thead><tr><th scope="col">Status</th><th scope="col">Count</th></tr></thead>
                        <tbody>
                            <c:forEach var="e" items="${report.appointmentsByStatus}">
                                <tr>
                                    <td><span class="badge badge-${e.key}"><c:out value="${e.key}" /></span></td>
                                    <td><c:out value="${e.value}" /></td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </section>

            <section class="card" aria-labelledby="top-title">
                <h2 id="top-title" class="card-title"><i class="fa-solid fa-user-doctor" aria-hidden="true"></i> Top professionals</h2>
                <c:choose>
                    <c:when test="${empty report.topProfessionals}">
                        <p class="empty-state">No completed appointments yet.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="table-wrap">
                            <table class="table">
                                <caption class="visually-hidden">Top professionals by completed appointments</caption>
                                <thead><tr><th scope="col">Professional</th><th scope="col">Completed</th></tr></thead>
                                <tbody>
                                    <c:forEach var="p" items="${report.topProfessionals}">
                                        <tr><td><c:out value="${p.name}" /></td><td><c:out value="${p.completed}" /></td></tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </section>
        </div>

        <section class="card section-gap" aria-labelledby="days-title">
            <h2 id="days-title" class="card-title"><i class="fa-solid fa-chart-column" aria-hidden="true"></i> Bookings made, last 7 days</h2>
            <div class="table-wrap">
                <table class="table">
                    <caption class="visually-hidden">Bookings made per day</caption>
                    <thead><tr><th scope="col">Day</th><th scope="col">Bookings</th><th scope="col">Share of busiest day</th></tr></thead>
                    <tbody>
                        <c:forEach var="d" items="${report.bookingsPerDay}">
                            <tr>
                                <td><c:out value="${d.date}" /></td>
                                <td><c:out value="${d.count}" /></td>
                                <td><div class="bar-track" aria-hidden="true"><div class="bar-fill" style="width: ${d.percent}%"></div></div></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </section>

        <section class="card" aria-labelledby="log-title">
            <h2 id="log-title" class="card-title"><i class="fa-solid fa-clipboard-list" aria-hidden="true"></i> Latest activity</h2>
            <c:choose>
                <c:when test="${empty report.recentActivity}">
                    <p class="empty-state">No activity recorded yet.</p>
                </c:when>
                <c:otherwise>
                    <div class="table-wrap">
                        <table class="table">
                            <caption class="visually-hidden">Latest activity log entries</caption>
                            <thead><tr><th scope="col">When</th><th scope="col">User</th><th scope="col">Action</th><th scope="col">Details</th></tr></thead>
                            <tbody>
                                <c:forEach var="l" items="${report.recentActivity}">
                                    <tr>
                                        <td><c:out value="${l.createdAtText}" /></td>
                                        <td><c:out value="${empty l.userName ? 'System' : l.userName}" /></td>
                                        <td><span class="pill pill-info"><c:out value="${l.action}" /></span></td>
                                        <td><c:out value="${l.details}" /></td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>
    </c:if>
</main>

<jsp:include page="/WEB-INF/include/footer.jsp" />

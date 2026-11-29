<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/include/header.jsp">
    <jsp:param name="pageTitle" value="Admin dashboard" />
</jsp:include>

<jsp:include page="/WEB-INF/include/sidebar.jsp" />

<main id="main-content" class="content">
    <section class="page-banner">
        <div>
            <h1>Admin control center</h1>
            <p>Manage users and appointments, tune booking settings and keep an eye on how the platform is being used.</p>
        </div>
        <div class="banner-art" aria-hidden="true"><i class="fa-solid fa-shield-halved"></i></div>
    </section>

    <jsp:include page="/WEB-INF/include/flash.jsp" />

    <div class="stat-grid">
        <div class="stat-card">
            <span class="stat-icon" aria-hidden="true"><i class="fa-solid fa-users"></i></span>
            <div><p class="stat-label">Registered users</p><p class="stat-value"><c:out value="${dash.counts['users']}" default="0" /></p></div>
        </div>
        <div class="stat-card">
            <span class="stat-icon stat-icon-success" aria-hidden="true"><i class="fa-solid fa-user-doctor"></i></span>
            <div><p class="stat-label">Professionals</p><p class="stat-value"><c:out value="${dash.counts['professionals']}" default="0" /></p></div>
        </div>
        <div class="stat-card">
            <span class="stat-icon" aria-hidden="true"><i class="fa-solid fa-calendar-check"></i></span>
            <div><p class="stat-label">Active bookings</p><p class="stat-value"><c:out value="${dash.counts['booked']}" default="0" /></p></div>
        </div>
        <a class="stat-card stat-link" href="${pageContext.request.contextPath}/admin/verification">
            <span class="stat-icon stat-icon-warning" aria-hidden="true"><i class="fa-solid fa-user-clock"></i></span>
            <div><p class="stat-label">Pending verification</p><p class="stat-value"><c:out value="${dash.counts['pendingDoctors']}" default="0" /></p></div>
        </a>
    </div>

    <div class="two-col">
        <section class="card">
            <div class="card-head">
                <h2 class="card-title"><i class="fa-solid fa-clock-rotate-left" aria-hidden="true"></i> Recent activity</h2>
                <a href="${pageContext.request.contextPath}/admin/analytics">Open analytics</a>
            </div>
            <c:choose>
                <c:when test="${empty dash.activity}"><p class="empty-state">No activity recorded yet.</p></c:when>
                <c:otherwise>
                    <ul class="note-list">
                        <c:forEach var="e" items="${dash.activity}">
                            <li><strong><c:out value="${e.action}" /></strong> by <c:out value="${e.userName}" default="system" /> - <c:out value="${e.createdAtText}" /></li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </section>

        <section class="card">
            <h2 class="card-title"><i class="fa-solid fa-clipboard-list" aria-hidden="true"></i> Admin guidelines</h2>
            <ul class="note-list">
                <li>Check the medical registration number against the state council registry.</li>
                <li>Confirm the qualification and years of experience on the profile.</li>
                <li>Professionals are created by an administrator. Public registration is for patients only.</li>
            </ul>
        </section>
    </div>
</main>

<jsp:include page="/WEB-INF/include/footer.jsp" />

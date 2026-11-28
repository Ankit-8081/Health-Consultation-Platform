<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/include/header.jsp">
    <jsp:param name="pageTitle" value="Medical advice" />
</jsp:include>

<jsp:include page="/WEB-INF/include/sidebar.jsp" />

<main id="main-content" class="content">
    <section class="page-banner">
        <div>
            <h1>Medical advice</h1>
            <p>The advice, prescriptions and follow-up dates from your completed consultations, newest first.</p>
        </div>
        <a class="btn-primary btn-inline" href="${pageContext.request.contextPath}/patient/book"><i class="fa-solid fa-stethoscope" aria-hidden="true"></i> Book new consultation</a>
    </section>

    <jsp:include page="/WEB-INF/include/flash.jsp" />

    <c:choose>
        <c:when test="${empty advice}">
            <section class="card">
                <p class="empty-state">No advice yet. It appears here after a professional completes one of your consultations.</p>
            </section>
        </c:when>
        <c:otherwise>
            <c:forEach var="a" items="${advice}">
                <section class="card advice-card">
                    <div class="card-head">
                        <h2 class="card-title"><i class="fa-solid fa-user-doctor" aria-hidden="true"></i> <c:out value="${a.professionalName}" /></h2>
                        <span class="pill pill-success"><c:out value="${a.appointmentDate}" /></span>
                    </div>
                    <p class="detail-label">Advice</p>
                    <p class="detail-text"><c:out value="${a.advice}" /></p>
                    <c:if test="${not empty a.prescription}">
                        <p class="detail-label">Prescription</p>
                        <p class="detail-text"><c:out value="${a.prescription}" /></p>
                    </c:if>
                    <c:if test="${not empty a.followUpDate}">
                        <p class="detail-label">Follow-up</p>
                        <p class="detail-text"><span class="pill pill-warning"><c:out value="${a.followUpDate}" /></span></p>
                    </c:if>
                </section>
            </c:forEach>
        </c:otherwise>
    </c:choose>
</main>

<jsp:include page="/WEB-INF/include/footer.jsp" />

<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/include/header.jsp">
    <jsp:param name="pageTitle" value="All appointments" />
</jsp:include>

<jsp:include page="/WEB-INF/include/sidebar.jsp" />

<main id="main-content" class="content">
    <section class="page-banner">
        <div>
            <h1>All appointments</h1>
            <p>Every consultation on the platform. Admins can cancel any booked appointment.</p>
        </div>
        <div class="banner-art" aria-hidden="true"><i class="fa-solid fa-calendar-check"></i></div>
    </section>

    <jsp:include page="/WEB-INF/include/flash.jsp" />

    <section class="card" aria-labelledby="appts-title">
        <h2 id="appts-title" class="card-title"><i class="fa-solid fa-calendar-days" aria-hidden="true"></i> Appointments</h2>
        <form action="${pageContext.request.contextPath}/admin/appointments" method="get" class="form-row filter-bar">
            <div class="form-group">
                <label for="status">Status</label>
                <select id="status" name="status">
                    <option value="">All statuses</option>
                    <c:forEach var="s" items="${statuses}">
                        <option value="<c:out value='${s}' />"<c:if test="${filterStatus == s}"> selected</c:if>><c:out value="${s}" /></option>
                    </c:forEach>
                </select>
                <c:if test="${not empty errors.status}"><span class="field-error" role="alert"><c:out value="${errors.status}" /></span></c:if>
            </div>
            <div class="form-group">
                <label for="from">From date</label>
                <input type="date" id="from" name="from" value="<c:out value='${filterFrom}' />"
                       class="${not empty errors.from ? 'input-error' : ''}">
                <c:if test="${not empty errors.from}"><span class="field-error" role="alert"><c:out value="${errors.from}" /></span></c:if>
            </div>
            <div class="form-group">
                <label for="to">To date</label>
                <input type="date" id="to" name="to" value="<c:out value='${filterTo}' />"
                       class="${not empty errors.to ? 'input-error' : ''}">
                <c:if test="${not empty errors.to}"><span class="field-error" role="alert"><c:out value="${errors.to}" /></span></c:if>
            </div>
            <div class="form-group form-action">
                <button type="submit" class="btn-primary">Filter</button>
            </div>
        </form>

        <c:choose>
            <c:when test="${empty appointments}">
                <p class="empty-state">No appointments match these filters.</p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="table">
                        <caption class="visually-hidden">All appointments</caption>
                        <thead>
                            <tr>
                                <th scope="col">Date</th><th scope="col">Time</th><th scope="col">Patient</th>
                                <th scope="col">Professional</th><th scope="col">Status</th><th scope="col">Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="a" items="${appointments}">
                                <tr>
                                    <td><c:out value="${a.date}" /></td>
                                    <td><c:out value="${a.startTime}" /> - <c:out value="${a.endTime}" /></td>
                                    <td><c:out value="${a.patientName}" /></td>
                                    <td><c:out value="${a.professionalName}" /></td>
                                    <td><span class="badge badge-${a.status}"><c:out value="${a.status}" /></span></td>
                                    <td>
                                        <c:if test="${a.status == 'BOOKED'}">
                                            <form action="${pageContext.request.contextPath}/admin/appointments" method="post" class="inline-form">
                                                <input type="hidden" name="_csrf" value='<c:out value="${sessionScope.csrfToken}" />'>
                                                <input type="hidden" name="appointmentId" value="<c:out value='${a.appointmentId}' />">
                                                <button type="submit" class="btn-danger">Cancel</button>
                                            </form>
                                        </c:if>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
                <jsp:include page="/WEB-INF/include/pager.jsp" />
            </c:otherwise>
        </c:choose>
    </section>
</main>

<jsp:include page="/WEB-INF/include/footer.jsp" />

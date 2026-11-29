<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/include/header.jsp">
    <jsp:param name="pageTitle" value="Doctor verification" />
</jsp:include>

<jsp:include page="/WEB-INF/include/sidebar.jsp" />

<main id="main-content" class="content">
    <section class="page-banner">
        <div>
            <h1>Doctor verification</h1>
            <p>Check each professional's license, qualification and experience. Only verified doctors appear on the booking page.</p>
        </div>
        <div class="banner-art" aria-hidden="true"><i class="fa-solid fa-user-check"></i></div>
    </section>

    <jsp:include page="/WEB-INF/include/flash.jsp" />

    <section class="card section-gap" aria-labelledby="pending-title">
        <h2 id="pending-title" class="card-title"><i class="fa-solid fa-hourglass-half" aria-hidden="true"></i> Awaiting verification</h2>
        <c:choose>
            <c:when test="${empty pending}">
                <p class="empty-state">No professionals are waiting for verification.</p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="table">
                        <caption class="visually-hidden">Professionals awaiting verification</caption>
                        <thead>
                            <tr>
                                <th scope="col">Name</th><th scope="col">Specialization</th><th scope="col">License</th>
                                <th scope="col">Qualification</th><th scope="col">Experience</th><th scope="col">Registered</th>
                                <th scope="col">Decision</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="p" items="${pending}">
                                <tr>
                                    <td><c:out value="${p.fullName}" /><span class="hint"><c:out value="${p.email}" /></span></td>
                                    <td><c:out value="${p.specialization}" /></td>
                                    <td><c:out value="${p.licenseNo}" /></td>
                                    <td><c:out value="${p.qualification}" default="-" /></td>
                                    <td><c:out value="${p.experienceYears}" /> yrs</td>
                                    <td><c:out value="${p.registeredDate}" /></td>
                                    <td>
                                        <div class="verify-actions">
                                            <form action="${pageContext.request.contextPath}/admin/verification" method="post" class="inline-form">
                                                <input type="hidden" name="_csrf" value='<c:out value="${sessionScope.csrfToken}" />'>
                                                <input type="hidden" name="action" value="approve">
                                                <input type="hidden" name="professionalId" value="<c:out value='${p.professionalId}' />">
                                                <button type="submit" class="btn-outline">Approve</button>
                                            </form>
                                            <form action="${pageContext.request.contextPath}/admin/verification" method="post" class="verify-reject">
                                                <input type="hidden" name="_csrf" value='<c:out value="${sessionScope.csrfToken}" />'>
                                                <input type="hidden" name="action" value="reject">
                                                <input type="hidden" name="professionalId" value="<c:out value='${p.professionalId}' />">
                                                <label for="reason-${p.professionalId}" class="visually-hidden">Reason for rejecting <c:out value="${p.fullName}" /></label>
                                                <input type="text" id="reason-${p.professionalId}" name="reason" minlength="5" maxlength="255" required placeholder="Reason for rejection">
                                                <button type="submit" class="btn-danger">Reject</button>
                                            </form>
                                        </div>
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

    <section class="card" aria-labelledby="decisions-title">
        <h2 id="decisions-title" class="card-title"><i class="fa-solid fa-clock-rotate-left" aria-hidden="true"></i> Recent decisions</h2>
        <c:choose>
            <c:when test="${empty decisions}">
                <p class="empty-state">No decisions recorded yet.</p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="table">
                        <caption class="visually-hidden">Recent verification decisions</caption>
                        <thead>
                            <tr>
                                <th scope="col">Name</th><th scope="col">License</th><th scope="col">Status</th>
                                <th scope="col">Reason</th><th scope="col">Decided</th><th scope="col">By</th><th scope="col">Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="d" items="${decisions}">
                                <tr>
                                    <td><c:out value="${d.fullName}" /></td>
                                    <td><c:out value="${d.licenseNo}" /></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${d.status == 'VERIFIED'}"><span class="pill pill-success">Verified</span></c:when>
                                            <c:otherwise><span class="pill pill-danger">Rejected</span></c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td><c:out value="${d.reason}" default="-" /></td>
                                    <td><c:out value="${d.decidedDate}" /></td>
                                    <td><c:out value="${d.decidedByName}" default="-" /></td>
                                    <td>
                                        <c:if test="${d.status == 'REJECTED'}">
                                            <form action="${pageContext.request.contextPath}/admin/verification" method="post" class="inline-form">
                                                <input type="hidden" name="_csrf" value='<c:out value="${sessionScope.csrfToken}" />'>
                                                <input type="hidden" name="action" value="approve">
                                                <input type="hidden" name="professionalId" value="<c:out value='${d.professionalId}' />">
                                                <button type="submit" class="btn-outline">Approve</button>
                                            </form>
                                        </c:if>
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

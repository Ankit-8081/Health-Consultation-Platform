<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/include/header.jsp">
    <jsp:param name="pageTitle" value="Write consultation" />
</jsp:include>

<jsp:include page="/WEB-INF/include/sidebar.jsp" />

<main id="main-content" class="content">
    <section class="page-banner">
        <div>
            <h1>Write consultation</h1>
            <p>
                <c:out value="${appointment.patientName}" />,
                <c:out value="${appointment.date}" /> at <c:out value="${appointment.startTime}" />.
                Saving marks the appointment completed.
            </p>
        </div>
        <a class="btn-outline" href="${pageContext.request.contextPath}/pro/consultations"><i class="fa-solid fa-arrow-left" aria-hidden="true"></i> Back to list</a>
    </section>

    <jsp:include page="/WEB-INF/include/flash.jsp" />

    <section class="card section-gap" aria-labelledby="form-title">
        <h2 id="form-title" class="card-title"><i class="fa-solid fa-file-prescription" aria-hidden="true"></i> Consultation</h2>
        <p class="hint section-gap">Reason for the visit: <c:out value="${appointment.reason}" /></p>
        <form action="${pageContext.request.contextPath}/pro/consultations" method="post">
            <input type="hidden" name="_csrf" value='<c:out value="${sessionScope.csrfToken}" />'>
            <input type="hidden" name="appointmentId" value="${appointment.appointmentId}">
            <div class="form-group">
                <label for="advice">Advice for the patient</label>
                <textarea id="advice" name="advice" rows="5" required minlength="5" maxlength="2000"
                          class="${not empty errors.advice ? 'input-error' : ''}"
                          <c:if test="${not empty errors.advice}">aria-invalid="true" aria-describedby="advice-error"</c:if>><c:out value="${form.advice}" /></textarea>
                <c:if test="${not empty errors.advice}">
                    <span id="advice-error" class="field-error" role="alert"><c:out value="${errors.advice}" /></span>
                </c:if>
            </div>
            <div class="form-group">
                <label for="prescription">Prescription (optional)</label>
                <textarea id="prescription" name="prescription" rows="3" maxlength="2000"
                          class="${not empty errors.prescription ? 'input-error' : ''}"
                          <c:if test="${not empty errors.prescription}">aria-invalid="true" aria-describedby="prescription-error"</c:if>><c:out value="${form.prescription}" /></textarea>
                <c:if test="${not empty errors.prescription}">
                    <span id="prescription-error" class="field-error" role="alert"><c:out value="${errors.prescription}" /></span>
                </c:if>
            </div>
            <div class="form-group">
                <label for="privateNotes">Private notes (optional)</label>
                <textarea id="privateNotes" name="privateNotes" rows="3" maxlength="2000"
                          class="${not empty errors.privateNotes ? 'input-error' : ''}"
                          <c:if test="${not empty errors.privateNotes}">aria-invalid="true" aria-describedby="privateNotes-error"</c:if>><c:out value="${form.privateNotes}" /></textarea>
                <span class="hint"><i class="fa-solid fa-lock" aria-hidden="true"></i> Only you can see these notes. The patient never sees them.</span>
                <c:if test="${not empty errors.privateNotes}">
                    <span id="privateNotes-error" class="field-error" role="alert"><c:out value="${errors.privateNotes}" /></span>
                </c:if>
            </div>
            <div class="form-group">
                <label for="followUpDate">Follow-up date (optional)</label>
                <input type="date" id="followUpDate" name="followUpDate" value="<c:out value='${form.followUpDate}' />"
                       class="${not empty errors.followUpDate ? 'input-error' : ''}"
                       <c:if test="${not empty errors.followUpDate}">aria-invalid="true" aria-describedby="followUpDate-error"</c:if>>
                <c:if test="${not empty errors.followUpDate}">
                    <span id="followUpDate-error" class="field-error" role="alert"><c:out value="${errors.followUpDate}" /></span>
                </c:if>
            </div>
            <div class="form-actions">
                <button type="submit" class="btn-primary btn-inline">Save and mark completed</button>
            </div>
        </form>
    </section>

    <section class="card" aria-labelledby="records-title">
        <h2 id="records-title" class="card-title"><i class="fa-solid fa-file-medical" aria-hidden="true"></i> Patient health records <span class="pill pill-muted">Read only</span></h2>
        <c:if test="${not empty errors.records}">
            <p class="field-error" role="alert"><c:out value="${errors.records}" /></p>
        </c:if>
        <c:choose>
            <c:when test="${empty records}">
                <p class="empty-state">This patient has not added any health records.</p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="table">
                        <caption class="visually-hidden">Health records of the patient</caption>
                        <thead>
                            <tr><th scope="col">Date</th><th scope="col">Type</th><th scope="col">Title</th><th scope="col">Description</th></tr>
                        </thead>
                        <tbody>
                            <c:forEach var="r" items="${records}">
                                <tr>
                                    <td><c:out value="${r.recordedOn}" /></td>
                                    <td><span class="pill pill-muted"><c:out value="${r.type.label}" /></span></td>
                                    <td><c:out value="${r.title}" /></td>
                                    <td><c:out value="${r.description}" /></td>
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

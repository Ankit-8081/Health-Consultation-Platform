<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/include/header.jsp">
    <jsp:param name="pageTitle" value="Health records" />
</jsp:include>

<jsp:include page="/WEB-INF/include/sidebar.jsp" />

<main id="main-content" class="content">
    <section class="page-banner">
        <div>
            <h1>Health records</h1>
            <p>Keep your allergies, conditions, medications and results in one place. Professionals you have booked can read them.</p>
        </div>
    </section>

    <jsp:include page="/WEB-INF/include/flash.jsp" />

    <section class="card section-gap" aria-labelledby="add-record-title">
        <h2 id="add-record-title" class="card-title"><i class="fa-solid fa-plus" aria-hidden="true"></i> Add a record</h2>
        <form action="${pageContext.request.contextPath}/patient/records" method="post">
            <input type="hidden" name="_csrf" value='<c:out value="${sessionScope.csrfToken}" />'>
            <input type="hidden" name="action" value="add">
            <div class="form-grid">
                <div class="form-group">
                    <label for="type">Type</label>
                    <select id="type" name="type" required
                            class="${not empty errors.type ? 'input-error' : ''}"
                            <c:if test="${not empty errors.type}">aria-invalid="true" aria-describedby="type-error"</c:if>>
                        <option value="" disabled <c:if test="${empty form.type}">selected</c:if>>Choose a type</option>
                        <c:forEach var="t" items="${types}">
                            <option value="${t.name()}" <c:if test="${form.type == t.name()}">selected</c:if>><c:out value="${t.label}" /></option>
                        </c:forEach>
                    </select>
                    <c:if test="${not empty errors.type}">
                        <span id="type-error" class="field-error" role="alert"><c:out value="${errors.type}" /></span>
                    </c:if>
                </div>
                <div class="form-group">
                    <label for="recordedOn">Date of record</label>
                    <input type="date" id="recordedOn" name="recordedOn" required value="<c:out value='${form.recordedOn}' />"
                           class="${not empty errors.recordedOn ? 'input-error' : ''}"
                           <c:if test="${not empty errors.recordedOn}">aria-invalid="true" aria-describedby="recordedOn-error"</c:if>>
                    <c:if test="${not empty errors.recordedOn}">
                        <span id="recordedOn-error" class="field-error" role="alert"><c:out value="${errors.recordedOn}" /></span>
                    </c:if>
                </div>
                <div class="form-group form-wide">
                    <label for="title">Title</label>
                    <input type="text" id="title" name="title" required minlength="2" maxlength="120" value="<c:out value='${form.title}' />"
                           class="${not empty errors.title ? 'input-error' : ''}"
                           <c:if test="${not empty errors.title}">aria-invalid="true" aria-describedby="title-error"</c:if>>
                    <c:if test="${not empty errors.title}">
                        <span id="title-error" class="field-error" role="alert"><c:out value="${errors.title}" /></span>
                    </c:if>
                </div>
                <div class="form-group form-wide">
                    <label for="description">Description (optional)</label>
                    <textarea id="description" name="description" rows="3" maxlength="1000"
                              class="${not empty errors.description ? 'input-error' : ''}"
                              <c:if test="${not empty errors.description}">aria-invalid="true" aria-describedby="description-error"</c:if>><c:out value="${form.description}" /></textarea>
                    <c:if test="${not empty errors.description}">
                        <span id="description-error" class="field-error" role="alert"><c:out value="${errors.description}" /></span>
                    </c:if>
                </div>
            </div>
            <div class="form-actions">
                <button type="submit" class="btn-primary btn-inline">Add record</button>
            </div>
        </form>
    </section>

    <section class="card" aria-labelledby="records-title">
        <h2 id="records-title" class="card-title"><i class="fa-solid fa-file-medical" aria-hidden="true"></i> Your records</h2>
        <c:choose>
            <c:when test="${empty records}">
                <p class="empty-state">You have not added any records yet. Use the form above to add the first one.</p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="table">
                        <caption class="visually-hidden">Your health records</caption>
                        <thead>
                            <tr><th scope="col">Date</th><th scope="col">Type</th><th scope="col">Title</th><th scope="col">Description</th><th scope="col">Action</th></tr>
                        </thead>
                        <tbody>
                            <c:forEach var="r" items="${records}">
                                <tr>
                                    <td><c:out value="${r.recordedOn}" /></td>
                                    <td><span class="pill pill-muted"><c:out value="${r.type.label}" /></span></td>
                                    <td><c:out value="${r.title}" /></td>
                                    <td><c:out value="${r.description}" /></td>
                                    <td>
                                        <form action="${pageContext.request.contextPath}/patient/records" method="post" class="inline-form">
                                            <input type="hidden" name="_csrf" value='<c:out value="${sessionScope.csrfToken}" />'>
                                            <input type="hidden" name="action" value="delete">
                                            <input type="hidden" name="recordId" value="${r.recordId}">
                                            <button type="submit" class="btn-danger">Delete</button>
                                        </form>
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

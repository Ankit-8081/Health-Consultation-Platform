<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/include/header.jsp">
    <jsp:param name="pageTitle" value="My profile" />
</jsp:include>

<jsp:include page="/WEB-INF/include/sidebar.jsp" />

<main id="main-content" class="content">
    <section class="page-banner">
        <div>
            <h1>My profile</h1>
            <p>Keep your details up to date. Your email is your login and cannot be changed here.</p>
        </div>
    </section>

    <jsp:include page="/WEB-INF/include/flash.jsp" />

    <section class="card" aria-labelledby="profile-title">
        <h2 id="profile-title" class="card-title"><i class="fa-solid fa-user-gear" aria-hidden="true"></i> Personal details</h2>
        <form action="${pageContext.request.contextPath}/patient/profile" method="post">
            <input type="hidden" name="_csrf" value='<c:out value="${sessionScope.csrfToken}" />'>
            <div class="form-grid">
                <div class="form-group">
                    <label for="fullName">Full name</label>
                    <input type="text" id="fullName" name="fullName" required minlength="2" maxlength="100" value="<c:out value='${form.fullName}' />"
                           class="${not empty errors.fullName ? 'input-error' : ''}"
                           <c:if test="${not empty errors.fullName}">aria-invalid="true" aria-describedby="fullName-error"</c:if>>
                    <c:if test="${not empty errors.fullName}">
                        <span id="fullName-error" class="field-error" role="alert"><c:out value="${errors.fullName}" /></span>
                    </c:if>
                </div>
                <div class="form-group">
                    <label for="email">Email</label>
                    <input type="email" id="email" class="readonly-field" value="<c:out value='${email}' />" readonly aria-describedby="email-hint">
                    <span id="email-hint" class="hint">Read only.</span>
                </div>
                <div class="form-group">
                    <label for="phone">Phone (optional)</label>
                    <input type="tel" id="phone" name="phone" inputmode="numeric" maxlength="10" pattern="[0-9]{10}" value="<c:out value='${form.phone}' />"
                           class="${not empty errors.phone ? 'input-error' : ''}"
                           <c:if test="${not empty errors.phone}">aria-invalid="true" aria-describedby="phone-error"</c:if>>
                    <c:if test="${not empty errors.phone}">
                        <span id="phone-error" class="field-error" role="alert"><c:out value="${errors.phone}" /></span>
                    </c:if>
                </div>
                <div class="form-group">
                    <label for="dateOfBirth">Date of birth (optional)</label>
                    <input type="date" id="dateOfBirth" name="dateOfBirth" value="<c:out value='${form.dateOfBirth}' />"
                           class="${not empty errors.dateOfBirth ? 'input-error' : ''}"
                           <c:if test="${not empty errors.dateOfBirth}">aria-invalid="true" aria-describedby="dateOfBirth-error"</c:if>>
                    <c:if test="${not empty errors.dateOfBirth}">
                        <span id="dateOfBirth-error" class="field-error" role="alert"><c:out value="${errors.dateOfBirth}" /></span>
                    </c:if>
                </div>
                <div class="form-group">
                    <label for="gender">Gender (optional)</label>
                    <select id="gender" name="gender"
                            class="${not empty errors.gender ? 'input-error' : ''}"
                            <c:if test="${not empty errors.gender}">aria-invalid="true" aria-describedby="gender-error"</c:if>>
                        <option value="" <c:if test="${empty form.gender}">selected</c:if>>Prefer not to say</option>
                        <c:forEach var="g" items="${genders}">
                            <option value="${g.name()}" <c:if test="${form.gender == g.name()}">selected</c:if>><c:out value="${g.label}" /></option>
                        </c:forEach>
                    </select>
                    <c:if test="${not empty errors.gender}">
                        <span id="gender-error" class="field-error" role="alert"><c:out value="${errors.gender}" /></span>
                    </c:if>
                </div>
                <div class="form-group">
                    <label for="bloodGroup">Blood group (optional)</label>
                    <select id="bloodGroup" name="bloodGroup"
                            class="${not empty errors.bloodGroup ? 'input-error' : ''}"
                            <c:if test="${not empty errors.bloodGroup}">aria-invalid="true" aria-describedby="bloodGroup-error"</c:if>>
                        <option value="" <c:if test="${empty form.bloodGroup}">selected</c:if>>Not set</option>
                        <c:forEach var="b" items="${bloodGroups}">
                            <option value="<c:out value='${b}' />" <c:if test="${form.bloodGroup == b}">selected</c:if>><c:out value="${b}" /></option>
                        </c:forEach>
                    </select>
                    <c:if test="${not empty errors.bloodGroup}">
                        <span id="bloodGroup-error" class="field-error" role="alert"><c:out value="${errors.bloodGroup}" /></span>
                    </c:if>
                </div>
                <div class="form-group">
                    <label for="emergencyContact">Emergency contact phone (optional)</label>
                    <input type="tel" id="emergencyContact" name="emergencyContact" inputmode="numeric" maxlength="10" pattern="[0-9]{10}" value="<c:out value='${form.emergencyContact}' />"
                           class="${not empty errors.emergencyContact ? 'input-error' : ''}"
                           <c:if test="${not empty errors.emergencyContact}">aria-invalid="true" aria-describedby="emergencyContact-error"</c:if>>
                    <c:if test="${not empty errors.emergencyContact}">
                        <span id="emergencyContact-error" class="field-error" role="alert"><c:out value="${errors.emergencyContact}" /></span>
                    </c:if>
                </div>
                <div class="form-group form-wide">
                    <label for="address">Address (optional)</label>
                    <textarea id="address" name="address" rows="2" maxlength="255"
                              class="${not empty errors.address ? 'input-error' : ''}"
                              <c:if test="${not empty errors.address}">aria-invalid="true" aria-describedby="address-error"</c:if>><c:out value="${form.address}" /></textarea>
                    <c:if test="${not empty errors.address}">
                        <span id="address-error" class="field-error" role="alert"><c:out value="${errors.address}" /></span>
                    </c:if>
                </div>
            </div>
            <div class="form-actions">
                <button type="submit" class="btn-primary btn-inline">Save profile</button>
            </div>
        </form>
    </section>
</main>

<jsp:include page="/WEB-INF/include/footer.jsp" />

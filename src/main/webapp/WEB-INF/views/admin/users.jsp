<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/include/header.jsp">
    <jsp:param name="pageTitle" value="Users" />
</jsp:include>

<jsp:include page="/WEB-INF/include/sidebar.jsp" />

<main id="main-content" class="content">
    <section class="page-banner">
        <div>
            <h1>User management</h1>
            <p>Find accounts, switch patients and professionals on or off, and create professional accounts.</p>
        </div>
        <div class="banner-art" aria-hidden="true"><i class="fa-solid fa-users"></i></div>
    </section>

    <jsp:include page="/WEB-INF/include/flash.jsp" />

    <section class="card section-gap" aria-labelledby="create-title">
        <details class="details-toggle"<c:if test="${not empty errors and empty errors.general}"> open</c:if>>
            <summary id="create-title"><i class="fa-solid fa-user-doctor" aria-hidden="true"></i> Create professional account</summary>
            <form action="${pageContext.request.contextPath}/admin/users" method="post">
                <input type="hidden" name="_csrf" value='<c:out value="${sessionScope.csrfToken}" />'>
                <input type="hidden" name="action" value="createProfessional">
                <div class="form-row">
                    <div class="form-group">
                        <label for="fullName">Full name</label>
                        <input type="text" id="fullName" name="fullName" maxlength="100" required value="<c:out value='${form.fullName}' />"
                               class="${not empty errors.fullName ? 'input-error' : ''}"
                               <c:if test="${not empty errors.fullName}">aria-invalid="true" aria-describedby="fullName-error"</c:if>>
                        <c:if test="${not empty errors.fullName}"><span id="fullName-error" class="field-error" role="alert"><c:out value="${errors.fullName}" /></span></c:if>
                    </div>
                    <div class="form-group">
                        <label for="email">Email address</label>
                        <input type="email" id="email" name="email" maxlength="120" required value="<c:out value='${form.email}' />"
                               class="${not empty errors.email ? 'input-error' : ''}"
                               <c:if test="${not empty errors.email}">aria-invalid="true" aria-describedby="email-error"</c:if>>
                        <c:if test="${not empty errors.email}"><span id="email-error" class="field-error" role="alert"><c:out value="${errors.email}" /></span></c:if>
                    </div>
                    <div class="form-group">
                        <label for="phone">Phone (optional)</label>
                        <input type="tel" id="phone" name="phone" inputmode="numeric" pattern="[0-9]{10}" maxlength="10" value="<c:out value='${form.phone}' />"
                               class="${not empty errors.phone ? 'input-error' : ''}"
                               <c:if test="${not empty errors.phone}">aria-invalid="true" aria-describedby="phone-error"</c:if>>
                        <c:if test="${not empty errors.phone}"><span id="phone-error" class="field-error" role="alert"><c:out value="${errors.phone}" /></span></c:if>
                    </div>
                </div>
                <div class="form-row">
                    <div class="form-group">
                        <label for="specialization">Specialization</label>
                        <input type="text" id="specialization" name="specialization" maxlength="80" required value="<c:out value='${form.specialization}' />"
                               class="${not empty errors.specialization ? 'input-error' : ''}"
                               <c:if test="${not empty errors.specialization}">aria-invalid="true" aria-describedby="specialization-error"</c:if>>
                        <c:if test="${not empty errors.specialization}"><span id="specialization-error" class="field-error" role="alert"><c:out value="${errors.specialization}" /></span></c:if>
                    </div>
                    <div class="form-group">
                        <label for="licenseNo">License number</label>
                        <input type="text" id="licenseNo" name="licenseNo" maxlength="40" required value="<c:out value='${form.licenseNo}' />"
                               class="${not empty errors.licenseNo ? 'input-error' : ''}"
                               <c:if test="${not empty errors.licenseNo}">aria-invalid="true" aria-describedby="licenseNo-error"</c:if>>
                        <c:if test="${not empty errors.licenseNo}"><span id="licenseNo-error" class="field-error" role="alert"><c:out value="${errors.licenseNo}" /></span></c:if>
                    </div>
                    <div class="form-group">
                        <label for="qualification">Qualification (optional)</label>
                        <input type="text" id="qualification" name="qualification" maxlength="120" value="<c:out value='${form.qualification}' />"
                               class="${not empty errors.qualification ? 'input-error' : ''}"
                               <c:if test="${not empty errors.qualification}">aria-invalid="true" aria-describedby="qualification-error"</c:if>>
                        <c:if test="${not empty errors.qualification}"><span id="qualification-error" class="field-error" role="alert"><c:out value="${errors.qualification}" /></span></c:if>
                    </div>
                </div>
                <div class="form-row">
                    <div class="form-group">
                        <label for="experienceYears">Years of experience</label>
                        <input type="number" id="experienceYears" name="experienceYears" min="0" max="60" required value="<c:out value='${form.experienceYears}' />"
                               class="${not empty errors.experienceYears ? 'input-error' : ''}"
                               <c:if test="${not empty errors.experienceYears}">aria-invalid="true" aria-describedby="experienceYears-error"</c:if>>
                        <c:if test="${not empty errors.experienceYears}"><span id="experienceYears-error" class="field-error" role="alert"><c:out value="${errors.experienceYears}" /></span></c:if>
                    </div>
                    <div class="form-group">
                        <label for="password">Temporary password</label>
                        <input type="password" id="password" name="password" minlength="8" maxlength="64" required autocomplete="new-password"
                               class="${not empty errors.password ? 'input-error' : ''}"
                               <c:if test="${not empty errors.password}">aria-invalid="true" aria-describedby="password-error"</c:if>>
                        <span class="hint">8 to 64 characters with a letter and a number. Share it with the professional securely.</span>
                        <c:if test="${not empty errors.password}"><span id="password-error" class="field-error" role="alert"><c:out value="${errors.password}" /></span></c:if>
                    </div>
                    <div class="form-group form-action">
                        <button type="submit" class="btn-primary">Create professional</button>
                    </div>
                </div>
            </form>
        </details>
    </section>

    <section class="card" aria-labelledby="users-title">
        <h2 id="users-title" class="card-title"><i class="fa-solid fa-users" aria-hidden="true"></i> All users</h2>
        <form action="${pageContext.request.contextPath}/admin/users" method="get" class="form-row filter-bar">
            <div class="form-group">
                <label for="role">Role</label>
                <select id="role" name="role">
                    <option value="">All roles</option>
                    <c:forEach var="r" items="${roles}">
                        <option value="<c:out value='${r}' />"<c:if test="${filterRole == r}"> selected</c:if>><c:out value="${r}" /></option>
                    </c:forEach>
                </select>
            </div>
            <div class="form-group">
                <label for="q">Search name or email</label>
                <input type="search" id="q" name="q" maxlength="100" value="<c:out value='${filterQuery}' />">
            </div>
            <div class="form-group form-action">
                <button type="submit" class="btn-primary">Filter</button>
            </div>
        </form>

        <c:choose>
            <c:when test="${empty users}">
                <p class="empty-state">No users match these filters.</p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="table">
                        <caption class="visually-hidden">Users</caption>
                        <thead>
                            <tr>
                                <th scope="col">Name</th><th scope="col">Email</th><th scope="col">Role</th>
                                <th scope="col">Status</th><th scope="col">Created</th><th scope="col">Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="u" items="${users}">
                                <tr>
                                    <td><c:out value="${u.fullName}" /></td>
                                    <td><c:out value="${u.email}" /></td>
                                    <td><span class="pill pill-info"><c:out value="${u.role}" /></span></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${u.status == 'ACTIVE'}"><span class="pill pill-success">Active</span></c:when>
                                            <c:otherwise><span class="pill pill-danger">Inactive</span></c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td><c:out value="${u.createdDate}" /></td>
                                    <td>
                                        <c:if test="${u.role != 'ADMIN'}">
                                            <form action="${pageContext.request.contextPath}/admin/users" method="post" class="inline-form">
                                                <input type="hidden" name="_csrf" value='<c:out value="${sessionScope.csrfToken}" />'>
                                                <input type="hidden" name="userId" value="<c:out value='${u.userId}' />">
                                                <c:choose>
                                                    <c:when test="${u.status == 'ACTIVE'}">
                                                        <input type="hidden" name="action" value="deactivate">
                                                        <button type="submit" class="btn-danger">Deactivate</button>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <input type="hidden" name="action" value="activate">
                                                        <button type="submit" class="btn-outline">Activate</button>
                                                    </c:otherwise>
                                                </c:choose>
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

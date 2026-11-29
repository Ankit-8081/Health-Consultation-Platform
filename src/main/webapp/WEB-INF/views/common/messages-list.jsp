<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%-- Inbox fragment. Expects: messagesBase, conversations, and (patients only) partners. --%>
<c:set var="inbox" value="${pageContext.request.contextPath}${messagesBase}" />

<section class="page-banner">
    <div>
        <h1>Messages</h1>
        <p>Private messages between you and the people you have an appointment with.</p>
    </div>
    <div class="banner-art" aria-hidden="true"><i class="fa-solid fa-comments"></i></div>
</section>

<jsp:include page="/WEB-INF/include/flash.jsp" />

<c:if test="${not empty partners}">
    <section class="card section-gap" aria-labelledby="start-title">
        <h2 id="start-title" class="card-title"><i class="fa-solid fa-user-doctor" aria-hidden="true"></i> Start a conversation</h2>
        <form action="${inbox}" method="get" class="form-row">
            <div class="form-group">
                <label for="with">Doctor</label>
                <select id="with" name="with" required>
                    <option value="" disabled selected>Choose a doctor</option>
                    <c:forEach var="p" items="${partners}">
                        <option value="${p.id}"><c:out value="${p.name}" /></option>
                    </c:forEach>
                </select>
            </div>
            <div class="form-group form-action">
                <button type="submit" class="btn-primary">Open chat</button>
            </div>
        </form>
    </section>
</c:if>

<section class="card" aria-labelledby="inbox-title">
    <h2 id="inbox-title" class="card-title"><i class="fa-solid fa-inbox" aria-hidden="true"></i> Conversations</h2>
    <c:choose>
        <c:when test="${empty conversations}">
            <p class="empty-state">No conversations yet.</p>
        </c:when>
        <c:otherwise>
            <ul class="chat-list">
                <c:forEach var="cv" items="${conversations}">
                    <li>
                        <a class="chat-row" href="${inbox}?with=${cv.partnerId}">
                            <span class="avatar" aria-hidden="true"><c:out value="${fn:toUpperCase(fn:substring(cv.partnerName, 0, 1))}" /></span>
                            <span class="chat-main">
                                <span class="chat-name"><c:out value="${cv.partnerName}" /></span>
                                <span class="chat-preview"><c:if test="${cv.lastFromMe}">You: </c:if><c:out value="${cv.preview}" /></span>
                            </span>
                            <span class="chat-side">
                                <span class="chat-time"><c:out value="${cv.timeLabel}" /></span>
                                <c:if test="${cv.unread > 0}">
                                    <span class="pill pill-info chat-unread"><c:out value="${cv.unread}" /> new</span>
                                </c:if>
                            </span>
                        </a>
                    </li>
                </c:forEach>
            </ul>
        </c:otherwise>
    </c:choose>
</section>

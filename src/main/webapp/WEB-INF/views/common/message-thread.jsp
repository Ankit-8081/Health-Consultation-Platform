<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Thread fragment. Expects: messagesBase, thread (MessageThread). --%>
<c:set var="inbox" value="${pageContext.request.contextPath}${messagesBase}" />

<section class="page-banner">
    <div>
        <h1><c:out value="${thread.partnerName}" /></h1>
        <p><a class="chat-back" href="${inbox}"><i class="fa-solid fa-arrow-left" aria-hidden="true"></i> All messages</a></p>
    </div>
    <div class="banner-art" aria-hidden="true"><i class="fa-solid fa-comments"></i></div>
</section>

<jsp:include page="/WEB-INF/include/flash.jsp" />

<section class="card section-gap" aria-labelledby="thread-title">
    <h2 id="thread-title" class="visually-hidden">Conversation with <c:out value="${thread.partnerName}" /></h2>
    <c:if test="${thread.truncated}">
        <p class="chat-note">Showing the latest 100 messages.</p>
    </c:if>
    <c:choose>
        <c:when test="${empty thread.messages}">
            <p class="empty-state">No messages yet. Say hello below.</p>
        </c:when>
        <c:otherwise>
            <ol class="chat-thread">
                <c:forEach var="m" items="${thread.messages}">
                    <li class="bubble ${m.mine ? 'bubble-mine' : 'bubble-theirs'}">
                        <p class="bubble-body"><c:out value="${m.body}" /></p>
                        <p class="bubble-meta"><c:out value="${m.mine ? 'You' : thread.partnerName}" /> &middot; <c:out value="${m.timeLabel}" /><c:if test="${m.mine and not empty m.readAt}"> &middot; Read</c:if></p>
                    </li>
                </c:forEach>
            </ol>
        </c:otherwise>
    </c:choose>
</section>

<section class="card" aria-labelledby="send-title">
    <h2 id="send-title" class="card-title"><i class="fa-solid fa-paper-plane" aria-hidden="true"></i> New message</h2>
    <form action="${inbox}" method="post">
        <input type="hidden" name="_csrf" value='<c:out value="${sessionScope.csrfToken}" />'>
        <input type="hidden" name="with" value="${thread.partnerId}">
        <div class="form-group">
            <label for="body">Message (up to 1000 characters)</label>
            <textarea id="body" name="body" rows="4" maxlength="1000" required></textarea>
        </div>
        <div class="form-actions">
            <button type="submit" class="btn-primary btn-inline">Send</button>
        </div>
    </form>
</section>

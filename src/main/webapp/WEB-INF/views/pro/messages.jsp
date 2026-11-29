<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<jsp:include page="/WEB-INF/include/header.jsp">
    <jsp:param name="pageTitle" value="Messages" />
</jsp:include>

<jsp:include page="/WEB-INF/include/sidebar.jsp" />

<main id="main-content" class="content">
    <c:choose>
        <c:when test="${not empty thread}">
            <jsp:include page="/WEB-INF/views/common/message-thread.jsp" />
        </c:when>
        <c:otherwise>
            <jsp:include page="/WEB-INF/views/common/messages-list.jsp" />
        </c:otherwise>
    </c:choose>
</main>

<jsp:include page="/WEB-INF/include/footer.jsp" />

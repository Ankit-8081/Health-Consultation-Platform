<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Previous / next links under a table. Needs request attributes pager (a Page), pagerPath (a URL below the
     context path) and pagerQuery (the current filters, encoded, ending with "&" or empty). Hidden for one page. --%>
<c:if test="${pager.totalPages > 1}">
    <nav class="pager" aria-label="Pages">
        <p class="pager-info">Showing <c:out value="${pager.firstShown}" /> to <c:out value="${pager.lastShown}" /> of <c:out value="${pager.totalItems}" /></p>
        <ul class="pager-links">
            <c:if test="${pager.hasPrevious}">
                <li><a href="${pageContext.request.contextPath}<c:out value='${pagerPath}' />?<c:out value='${pagerQuery}' />page=${pager.page - 1}" rel="prev">Previous</a></li>
            </c:if>
            <li><span class="pager-current" aria-current="page">Page <c:out value="${pager.page}" /> of <c:out value="${pager.totalPages}" /></span></li>
            <c:if test="${pager.hasNext}">
                <li><a href="${pageContext.request.contextPath}<c:out value='${pagerPath}' />?<c:out value='${pagerQuery}' />page=${pager.page + 1}" rel="next">Next</a></li>
            </c:if>
        </ul>
    </nav>
</c:if>

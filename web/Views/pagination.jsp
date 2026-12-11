<%@page pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:if test="${sessionScope.page != null && sessionScope.page.getTotalPage() > 1}">
    <div class="d-flex justify-content-center mt-5">
        <nav aria-label="Product pagination">
            <ul class="pagination mb-0">
                <li class="page-item ${sessionScope.page.getCurrentPage() <= 1 ? 'disabled' : ''}">
                    <a class="page-link" href="clothes?cp=${sessionScope.page.getCurrentPage() - 1}">Trước</a>
                </li>

                <c:forEach begin="1" end="${sessionScope.page.getTotalPage()}" var="i">
                    <li class="page-item ${sessionScope.page.getCurrentPage() == i ? 'active' : ''}">
                        <a class="page-link" href="clothes?cp=${i}">${i}</a>
                    </li>
                </c:forEach>

                <li class="page-item ${sessionScope.page.getCurrentPage() >= sessionScope.page.getTotalPage() ? 'disabled' : ''}">
                    <a class="page-link" href="clothes?cp=${sessionScope.page.getCurrentPage() + 1}">Sau</a>
                </li>
            </ul>
        </nav>
    </div>
</c:if>

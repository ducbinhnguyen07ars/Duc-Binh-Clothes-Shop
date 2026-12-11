<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<!DOCTYPE html>
<html>

    <head>
        <!-- Basic -->
        <meta charset="utf-8" />
        <meta http-equiv="X-UA-Compatible" content="IE=edge" />
        <!-- Mobile Metas -->
        <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no" />
        <!-- Site Metas -->
        <meta name="keywords" content="" />
        <meta name="description" content="" />
        <meta name="author" content="" />

        <title>ClothesShop</title>

        <link rel="stylesheet" type="text/css" href="https://cdnjs.cloudflare.com/ajax/libs/OwlCarousel2/2.1.3/assets/owl.carousel.min.css" />
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@4.3.1/dist/css/bootstrap.min.css" integrity="sha384-ggOyR0iXCbMQv3Xipma34MD+dH/1fQ784/j6cY/iJTQUOhcWr7x9JvoRxT2MZw1T" crossorigin="anonymous">
        <link href="https://fonts.googleapis.com/css?family=Baloo+Chettan|Dosis:400,600,700|Poppins:400,600,700&display=swap" rel="stylesheet" />
        <link href="css/style.css?v=5" rel="stylesheet" />
        <link href="css/responsive.css" rel="stylesheet" />
        <script src="https://kit.fontawesome.com/9a14d14ca3.js" crossorigin="anonymous"></script>
    </head>

    <body class="sub_page">
        <%@include file="navbar.jsp" %>

        <section class="catalog-section">
            <div class="catalog-container">
                <div class="catalog-toolbar">
                    <div class="catalog-heading">
                        <hr>
                        <h2>Tất Cả Sản Phẩm</h2>
                    </div>

                    <div class="catalog-actions">
                        <form action="search" method="get" class="catalog-search-form">
                            <input type="text" placeholder="Tìm sản phẩm..." name="key" value="<c:out value='${param.key}'/>"/>
                            <button type="submit" aria-label="Search">
                                <i class="fa-solid fa-magnifying-glass"></i>
                            </button>
                        </form>

                        <c:if test="${sessionScope.account.role == true}">
                            <a href="add" class="btn btn-dark btn-sm px-3 py-2">
                                <i class="fa-solid fa-circle-plus mr-1"></i> Thêm sản phẩm mới
                            </a>
                        </c:if>
                    </div>
                </div>

                <c:choose>
                    <c:when test="${empty requestScope.products}">
                        <div class="text-center py-5 text-muted">
                            <p class="mb-2">Không tìm thấy sản phẩm nào phù hợp.</p>
                            <a href="clothes?cp=1" class="btn btn-outline-dark btn-sm">Xem tất cả sản phẩm</a>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="product-grid">
                            <c:forEach items="${products}" var="p">
                                <c:set var="targetUrl" value="login"/>
                                <c:if test="${sessionScope.account != null && sessionScope.account.role == false}">
                                    <c:set var="targetUrl" value="detail?pid=${p.id}"/>
                                </c:if>
                                <c:if test="${sessionScope.account != null && sessionScope.account.role == true}">
                                    <c:set var="targetUrl" value="update?pid=${p.id}"/>
                                </c:if>

                                <div class="product-card">
                                    <div class="product-thumb-wrap">
                                        <c:if test="${p.quantity <= 0}">
                                            <span class="product-badge sold-out">Hết hàng</span>
                                        </c:if>
                                        <a href="${targetUrl}" class="d-block w-100 h-100">
                                            <img src="${p.image}" alt="<c:out value='${p.name}'/>"
                                                 onerror="this.onerror=null;this.src='images/shop-img.jpg';" />
                                        </a>
                                        <c:if test="${sessionScope.account == null || sessionScope.account.role == false}">
                                            <a href="${targetUrl}" class="product-quick-btn">
                                                ${sessionScope.account == null ? 'Đăng nhập để mua' : 'Xem chi tiết'}
                                            </a>
                                        </c:if>
                                    </div>

                                    <div class="product-info">
                                        <a href="${targetUrl}" class="product-title" title="<c:out value='${p.name}'/>">
                                            <c:out value="${p.name}"/>
                                        </a>
                                        <div class="product-price">
                                            <fmt:formatNumber pattern="#,##0" value="${p.price}"/>đ
                                        </div>
                                        <div class="product-meta-row">
                                            <div class="product-swatch-group">
                                                <span class="product-swatch-circle" title="<c:out value='${p.name}'/>">
                                                    <img src="${p.image}" alt=""
                                                         onerror="this.onerror=null;this.src='images/shop-img.jpg';" />
                                                </span>
                                            </div>
                                            <span class="product-stock-pill">
                                                ${p.quantity > 0 ? 'Còn ' : 'Hết hàng'}<c:if test="${p.quantity > 0}">${p.quantity} sp</c:if>
                                            </span>
                                        </div>

                                        <c:if test="${sessionScope.account.role == true}">
                                            <div class="product-admin-actions">
                                                <a href="update?pid=${p.id}" class="btn-edit">Chỉnh sửa</a>
                                                <a href="delete?pid=${p.id}" class="btn-del"
                                                   onclick="return confirm('Bạn có chắc chắn muốn xóa sản phẩm này?');">Xóa</a>
                                            </div>
                                        </c:if>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>

                <c:if test="${search != '1'}">
                    <%@include file="pagination.jsp" %>
                </c:if>
            </div>
        </section>

        <%@include file="footer.jsp" %>

        <script src="https://code.jquery.com/jquery-3.3.1.slim.min.js" integrity="sha384-q8i/X+965DzO0rT7abK41JStQIAqVgRVzpbzo5smXKp4YfRvH+8abtTE1Pi6jizo" crossorigin="anonymous"></script>
        <script src="https://cdn.jsdelivr.net/npm/popper.js@1.14.7/dist/umd/popper.min.js" integrity="sha384-UO2eT0CpHqdSJQ6hJty5KVphtPhzWj9WO1clHTMGa3JDZwrnQq4sF86dIHNDz0W1" crossorigin="anonymous"></script>
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@4.3.1/dist/js/bootstrap.min.js" integrity="sha384-JjSmVgyd0p3pXB1rRibZUAYoIIy6OrQ6VrjIEaFf/nJGzIxFDsf4x0xIM+B07jRM" crossorigin="anonymous"></script>
    </body>

</html>

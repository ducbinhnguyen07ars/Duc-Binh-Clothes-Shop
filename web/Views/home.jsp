
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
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

        <!-- slider stylesheet -->
        <link rel="stylesheet" type="text/css" href="https://cdnjs.cloudflare.com/ajax/libs/OwlCarousel2/2.1.3/assets/owl.carousel.min.css" />
        <script src="https://kit.fontawesome.com/9a14d14ca3.js" crossorigin="anonymous"></script>
        <!-- bootstrap core css -->
        <link rel="stylesheet" type="text/css" href="css/bootstrap.css" />

        <!-- fonts style -->
        <link href="https://fonts.googleapis.com/css?family=Baloo+Chettan|Dosis:400,600,700|Poppins:400,600,700&display=swap" rel="stylesheet" />
        <!-- Custom styles for this template -->
        <link href="css/style.css?v=5" rel="stylesheet" />
        <!-- responsive style -->
        <link href="css/responsive.css" rel="stylesheet" />

    </head>

    <body class="sub_page">
        <!-- nav section -->
        <%@include file="navbar.jsp" %>


        <!-- Featured Products Section (Editable by Admin) -->
        <section class="featured-section">
            <div class="catalog-container">
                <div class="catalog-toolbar">
                    <div class="catalog-heading">
                        <hr>
                        <h2><i class="fa-solid fa-star text-warning mr-2"></i>Sản Phẩm Nổi Bật</h2>
                    </div>
                    <div class="catalog-actions">
                        <c:if test="${sessionScope.account != null && sessionScope.account.role == true}">
                            <a href="featured" class="btn btn-primary btn-sm px-3 py-2">
                                <i class="fa-solid fa-pen-to-square mr-1"></i>Chỉnh sửa sản phẩm nổi bật
                            </a>
                        </c:if>
                        <a href="clothes?cp=1" class="btn btn-outline-dark btn-sm px-3 py-2">Xem tất cả</a>
                    </div>
                </div>

                <c:choose>
                    <c:when test="${empty requestScope.featuredProducts}">
                        <div class="text-center py-4 text-muted">
                            Chưa có sản phẩm nổi bật nào được chọn.
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="product-grid-home">
                            <c:forEach items="${featuredProducts}" var="fp">
                                <c:set var="fTargetUrl" value="login"/>
                                <c:if test="${sessionScope.account != null && sessionScope.account.role == false}">
                                    <c:set var="fTargetUrl" value="detail?pid=${fp.id}"/>
                                </c:if>
                                <c:if test="${sessionScope.account != null && sessionScope.account.role == true}">
                                    <c:set var="fTargetUrl" value="update?pid=${fp.id}"/>
                                </c:if>

                                <div class="product-card">
                                    <div class="product-thumb-wrap">
                                        <c:choose>
                                            <c:when test="${fp.quantity <= 0}">
                                                <span class="product-badge sold-out">Hết hàng</span>
                                            </c:when>
                                            <c:when test="${hasCustomFeatured}">
                                                <span class="product-badge featured">Nổi bật</span>
                                            </c:when>
                                        </c:choose>
                                        <a href="${fTargetUrl}" class="d-block w-100 h-100">
                                            <img src="${fp.image}" alt="<c:out value='${fp.name}'/>"
                                                 onerror="this.onerror=null;this.src='images/shop-img.jpg';" />
                                        </a>
                                        <c:if test="${sessionScope.account == null || sessionScope.account.role == false}">
                                            <a href="${fTargetUrl}" class="product-quick-btn">
                                                ${sessionScope.account == null ? 'Đăng nhập để mua' : 'Mua ngay'}
                                            </a>
                                        </c:if>
                                    </div>

                                    <div class="product-info">
                                        <a href="${fTargetUrl}" class="product-title" title="<c:out value='${fp.name}'/>">
                                            <c:out value="${fp.name}"/>
                                        </a>
                                        <div class="product-price">
                                            <fmt:formatNumber pattern="#,##0" value="${fp.price}"/>đ
                                        </div>
                                        <div class="product-meta-row">
                                            <div class="product-swatch-group">
                                                <span class="product-swatch-circle">
                                                    <img src="${fp.image}" alt=""
                                                         onerror="this.onerror=null;this.src='images/shop-img.jpg';" />
                                                </span>
                                            </div>
                                            <span class="product-stock-pill">
                                                ${fp.quantity > 0 ? 'Còn ' : 'Hết hàng'}<c:if test="${fp.quantity > 0}">${fp.quantity} sp</c:if>
                                            </span>
                                        </div>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </section>

        <section class="catalog-section">
            <div class="catalog-container">
                <div class="catalog-toolbar">
                    <div class="catalog-heading">
                        <hr>
                        <h2>Khám Phá Sản Phẩm</h2>
                    </div>
                    <a href="clothes?cp=1" class="btn btn-dark btn-sm px-3 py-2">Xem tất cả</a>
                </div>

                <c:if test="${requestScope.products != null}">
                    <div class="product-grid-home">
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
                                            ${sessionScope.account == null ? 'Đăng nhập để mua' : 'Mua ngay'}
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
                                            <span class="product-swatch-circle">
                                                <img src="${p.image}" alt=""
                                                     onerror="this.onerror=null;this.src='images/shop-img.jpg';" />
                                            </span>
                                        </div>
                                        <span class="product-stock-pill">
                                            ${p.quantity > 0 ? 'Còn ' : 'Hết hàng'}<c:if test="${p.quantity > 0}">${p.quantity} sp</c:if>
                                        </span>
                                    </div>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </c:if>

                <div class="text-center mt-4">
                    <a href="clothes?cp=1" class="btn btn-dark btn-lg px-4">Xem thêm sản phẩm</a>
                </div>
            </div>
        </section>


        <%@include file="footer.jsp" %>


    </body>
    <script type="text/javascript" src="js/jquery-3.4.1.min.js"></script>
    <script type="text/javascript" src="js/bootstrap.js"></script>
    <script type="text/javascript" src="js/custom.js"></script>

</html>

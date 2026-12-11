<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="utf-8" />
        <meta http-equiv="X-UA-Compatible" content="IE=edge" />
        <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no" />
        <title>Chi Tiết Sản Phẩm - ClothesShop</title>

        <link rel="stylesheet" type="text/css" href="css/bootstrap.css" />
        <link href="https://fonts.googleapis.com/css?family=Baloo+Chettan|Dosis:400,600,700|Poppins:400,600,700&display=swap" rel="stylesheet" />
        <link href="css/style.css?v=5" rel="stylesheet" />
        <link href="css/responsive.css" rel="stylesheet" />
        <script src="https://kit.fontawesome.com/9a14d14ca3.js" crossorigin="anonymous"></script>
        <style>
            .product-page-wrapper {
                background-color: #f4f6f9;
                padding: 32px 0 60px;
                min-height: 75vh;
            }
            .product-panel {
                background: #ffffff;
                border-radius: 10px;
                padding: 28px;
                box-shadow: 0 2px 12px rgba(15, 23, 42, 0.06);
            }
            .detail-img-box {
                width: 100%;
                aspect-ratio: 1 / 1;
                max-height: 440px;
                background: #f8fafc;
                border: 1px solid #e2e8f0;
                border-radius: 8px;
                overflow: hidden;
                display: flex;
                align-items: center;
                justify-content: center;
            }
            .detail-img-box img {
                width: 100%;
                height: 100%;
                object-fit: cover;
                display: block;
            }
            .detail-price {
                font-size: 26px;
                font-weight: 700;
                color: #dc2626;
            }
        </style>
    </head>

    <body class="sub_page">
        <%@include file="navbar.jsp" %>

        <div class="product-page-wrapper">
            <div class="container">
                <div class="mb-3">
                    <a href="clothes?cp=1" class="btn btn-outline-secondary btn-sm">
                        <i class="fa-solid fa-arrow-left mr-1"></i>Quay lại cửa hàng
                    </a>
                </div>

                <div class="product-panel">
                    <div class="row">
                        <div class="col-lg-5 mb-4 mb-lg-0">
                            <div class="detail-img-box">
                                <img src="${detail.image}" alt="<c:out value='${detail.name}'/>"
                                     onerror="this.onerror=null;this.src='images/shop-img.jpg';">
                            </div>
                        </div>

                        <div class="col-lg-7">
                            <h2 class="font-weight-bold text-dark mb-2"><c:out value="${detail.name}"/></h2>
                            <div class="detail-price mb-3">
                                <fmt:formatNumber pattern="#,##0" value="${detail.price}"/>đ
                            </div>

                            <div class="mb-3">
                                <span class="font-weight-bold text-dark">Tình trạng: </span>
                                <c:choose>
                                    <c:when test="${detail.quantity > 0}">
                                        <span class="badge badge-success px-2 py-1">Còn ${detail.quantity} sản phẩm</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge badge-danger px-2 py-1">Tạm hết hàng</span>
                                    </c:otherwise>
                                </c:choose>
                            </div>

                            <hr>
                            <div class="mb-4">
                                <h5 class="font-weight-bold text-dark">Mô tả sản phẩm</h5>
                                <p class="text-muted mb-0" style="line-height: 1.7;">
                                    <c:out value="${detail.description}"/>
                                </p>
                            </div>
                            <hr>

                            <form action="cart" method="post">
                                <input type="hidden" name="id" value="${detail.id}">
                                <div class="form-group" style="max-width: 180px;">
                                    <label class="font-weight-bold small">Số lượng đặt mua</label>
                                    <input type="number" name="num" class="form-control text-center"
                                           min="1" value="1" max="${detail.quantity > 0 ? detail.quantity : 1}"
                                           ${detail.quantity <= 0 ? 'disabled' : ''}>
                                </div>

                                <div class="row mt-4">
                                    <div class="col-sm-6 mb-2 mb-sm-0">
                                        <button type="submit" name="buy" value="Buy"
                                                class="btn btn-success btn-block py-2 font-weight-bold"
                                                ${detail.quantity <= 0 ? 'disabled' : ''}>
                                            <i class="fa-solid fa-bolt mr-1"></i>Mua ngay
                                        </button>
                                    </div>
                                    <div class="col-sm-6">
                                        <button type="submit" name="addtocart" value="Add To Cart"
                                                class="btn btn-danger btn-block py-2 font-weight-bold"
                                                ${detail.quantity <= 0 ? 'disabled' : ''}>
                                            <i class="fa-solid fa-cart-plus mr-1"></i>Thêm vào giỏ hàng
                                        </button>
                                    </div>
                                </div>
                            </form>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <%@include file="footer.jsp" %>

        <script type="text/javascript" src="js/jquery-3.4.1.min.js"></script>
        <script type="text/javascript" src="js/bootstrap.js"></script>
        <script type="text/javascript" src="js/custom.js"></script>
    </body>
</html>

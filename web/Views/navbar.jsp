<%@page pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<section class="nav_section">
    <div class="container">
        <div class="custom_nav2">
            <nav class="navbar navbar-expand custom_nav-container ">
                <button class="navbar-toggler" type="button" data-toggle="collapse" data-target="#navbarSupportedContent" aria-controls="navbarSupportedContent" aria-expanded="false" aria-label="Toggle navigation">
                    <span class="navbar-toggler-icon"></span>
                </button>
                <div class="collapse navbar-collapse" id="navbarSupportedContent">
                    <div class="d-flex flex-column flex-lg-row align-items-center">
                        <ul class="navbar-nav">
                            <c:if test="${sessionScope.account == null}">
                                <li class="nav-item active">
                                    <a class="nav-link" href="home">Trang chủ <span class="sr-only">(current)</span></a>
                                </li>
                                <li class="nav-item">
                                    <a class="nav-link" href="about">Giới thiệu</a>
                                </li>
                                <li class="nav-item">
                                    <a class="nav-link" href="clothes?cp=1">Cửa hàng</a>
                                </li>
                                <li class="nav-item">
                                    <a class="nav-link" href="login">Đăng nhập</a>
                                </li>
                            </c:if>

                            <c:if test="${sessionScope.account != null && sessionScope.account.role == false}">
                                <li class="nav-item active">
                                    <a class="nav-link" href="home">Trang chủ <span class="sr-only">(current)</span></a>
                                </li>
                                <li class="nav-item">
                                    <a class="nav-link" href="clothes?cp=1">Cửa hàng</a>
                                </li>
                                <li class="nav-item">
                                    <a class="nav-link" href="changeProfile">Tài khoản</a>
                                </li>
                                <li class="nav-item">
                                    <a class="nav-link" href="cart"><i class="fa-solid fa-cart-shopping"></i> ${sessionScope.size}</a>
                                </li>
                                <li class="nav-item">
                                    <a class="nav-link" href="logout">Đăng xuất</a>
                                </li>
                            </c:if>

                            <c:if test="${sessionScope.account != null && sessionScope.account.role == true}">
                                <li class="nav-item active">
                                    <a class="nav-link" href="home">Trang chủ <span class="sr-only">(current)</span></a>
                                </li>
                                <li class="nav-item">
                                    <a class="nav-link" href="clothes?cp=1">Sản phẩm</a>
                                </li>
                                <li class="nav-item">
                                    <a class="nav-link" href="managerAcc">Tài khoản</a>
                                </li>
                                <li class="nav-item">
                                    <a class="nav-link" href="manageorder">Đơn hàng</a>
                                </li>
                                <li class="nav-item">
                                    <a class="nav-link" href="sales">Doanh số</a>
                                </li>
                                <li class="nav-item">
                                    <a class="nav-link" href="featured">Nổi bật</a>
                                </li>
                                <li class="nav-item">
                                    <a class="nav-link" href="logout">Đăng xuất</a>
                                </li>
                            </c:if>
                        </ul>
                    </div>
                </div>
            </nav>
        </div>
    </div>
</section>

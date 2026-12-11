<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="utf-8" />
        <meta http-equiv="X-UA-Compatible" content="IE=edge" />
        <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no" />
        <title>Giỏ Hàng - ClothesShop</title>

        <link rel="stylesheet" type="text/css" href="css/bootstrap.css" />
        <link href="https://fonts.googleapis.com/css?family=Baloo+Chettan|Dosis:400,600,700|Poppins:400,600,700&display=swap" rel="stylesheet" />
        <link href="css/style.css?v=5" rel="stylesheet" />
        <link href="css/responsive.css" rel="stylesheet" />
        <script src="https://kit.fontawesome.com/9a14d14ca3.js" crossorigin="anonymous"></script>
        <style>
            .payment-option-card {
                border: 1.5px solid #e2e8f0;
                border-radius: 8px;
                padding: 12px 14px;
                cursor: pointer;
                transition: border-color 0.2s ease, background-color 0.2s ease;
                margin-bottom: 10px;
                display: flex;
                align-items: center;
                gap: 10px;
                background: #ffffff;
            }
            .payment-option-card.active {
                border-color: #2563eb;
                background-color: #eff6ff;
            }
            .qr-box-card {
                background: #f8fafc;
                border: 1px solid #cbd5e1;
                border-radius: 10px;
                padding: 16px;
                margin-top: 12px;
                max-width: 340px;
            }
            .qr-box-card img {
                width: 100%;
                max-width: 240px;
                border-radius: 8px;
                border: 1px solid #e2e8f0;
                display: block;
                margin: 0 auto 10px;
            }
        </style>
    </head>

    <body class="sub_page">
        <%@include file="navbar.jsp" %>

        <div class="container my-5" style="min-height: 60vh;">
            <h2 class="text-center font-weight-bold mb-4">Giỏ Hàng Của Bạn</h2>

            <table class="table table-striped">
                <thead>
                    <tr>
                        <th scope="col">STT</th>
                        <th scope="col">Tên sản phẩm</th>
                        <th scope="col" class="text-center">Số lượng</th>
                        <th scope="col" class="text-right">Đơn giá</th>
                        <th scope="col" class="text-right">Thành tiền</th>
                        <th scope="col" class="text-center">Xóa</th>
                    </tr>
                </thead>
                <tbody>
                    <c:set var="o" value="${sessionScope.cart}"/>
                    <c:forEach items="${o.items}" var="i" varStatus="st">
                        <tr>
                            <td class="align-middle">${st.index + 1}</td>
                            <td class="align-middle font-weight-bold"><c:out value="${i.product.name}"/></td>
                            <td class="align-middle text-center">
                                <input type="text" readonly value="${i.getQuantity()}" class="form-control form-control-sm text-center mx-auto" style="width: 65px;">
                            </td>
                            <td class="align-middle text-right"><fmt:formatNumber pattern="#,##0" value="${i.price}"/>đ</td>
                            <td class="align-middle text-right font-weight-bold"><fmt:formatNumber pattern="#,##0" value="${i.price * i.quantity}"/>đ</td>
                            <td class="align-middle text-center">
                                <form action="process" method="post" class="m-0">
                                    <input type="hidden" name="id" value="${i.product.id}">
                                    <button type="submit" class="btn btn-sm btn-outline-danger" title="Xóa khỏi giỏ">
                                        <i class="fa-sharp fa-solid fa-trash"></i>
                                    </button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>

            <c:choose>
                <c:when test="${empty sessionScope.cart or empty sessionScope.cart.items}">
                    <div class="text-center py-5 text-muted">
                        <p class="mb-3">Giỏ hàng của bạn đang trống.</p>
                        <a href="clothes?cp=1" class="btn btn-dark btn-sm">Tiếp tục mua sắm</a>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="row mt-4 align-items-start">
                        <div class="col-md-6 mb-4">
                            <label class="font-weight-bold d-block mb-2">Chọn phương thức thanh toán:</label>

                            <label class="payment-option-card active" id="optPayosCard">
                                <input type="radio" name="paymentMethodChoice" value="payos" checked onchange="togglePaymentOption()">
                                <div>
                                    <div class="font-weight-bold text-dark">
                                        <i class="fa-solid fa-qrcode text-primary mr-1"></i>Thanh toán online qua PayOS (VietQR)
                                    </div>
                                    <div class="small text-muted">Chuyển hướng sang cổng thanh toán PayOS để quét mã VietQR — tự động xác nhận đơn hàng</div>
                                </div>
                            </label>

                            <label class="payment-option-card" id="optCashCard">
                                <input type="radio" name="paymentMethodChoice" value="cash" onchange="togglePaymentOption()">
                                <div>
                                    <div class="font-weight-bold text-dark">
                                        <i class="fa-solid fa-money-bill-wave text-success mr-1"></i>Thanh toán khi nhận hàng (COD)
                                    </div>
                                    <div class="small text-muted">Thanh toán tiền mặt trực tiếp cho nhân viên giao hàng</div>
                                </div>
                            </label>

                            <div id="payosInfoBox" class="qr-box-card text-left" style="max-width: 100%;">
                                <div class="font-weight-bold text-primary mb-1">
                                    <i class="fa-solid fa-shield-halved mr-1"></i>Thanh toán an toàn qua cổng PayOS
                                </div>
                                <div class="small text-muted">
                                    Sau khi bấm <strong>Xác nhận &amp; Thanh toán</strong>, bạn sẽ được chuyển sang trang PayOS để quét mã VietQR. Hệ thống sẽ tự động xác nhận trạng thái <strong>Đã thanh toán</strong> ngay khi giao dịch hoàn tất.
                                </div>
                            </div>
                        </div>

                        <div class="col-md-6 text-md-right">
                            <div class="text-muted">Tổng thanh toán</div>
                            <h3 class="font-weight-bold text-danger mb-3">
                                <fmt:formatNumber pattern="#,##0" value="${total}"/>đ
                            </h3>

                            <c:if test="${not empty sessionScope.checkoutError}">
                                <div class="alert alert-danger text-left"><c:out value="${sessionScope.checkoutError}"/></div>
                                <c:remove var="checkoutError" scope="session"/>
                            </c:if>

                            <form action="checkout" method="post" id="checkoutForm">
                                <input type="hidden" name="paymentMethod" id="hiddenPaymentMethod" value="payos">
                                <a href="clothes?cp=1" class="btn btn-outline-secondary mr-2">Tiếp tục mua sắm</a>
                                <button type="button" onclick="handleCheckoutClick()" class="btn btn-primary px-4 font-weight-bold">
                                    Xác nhận &amp; Thanh toán
                                </button>
                            </form>
                        </div>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>

        <%@include file="footer.jsp" %>

        <script type="text/javascript" src="js/jquery-3.4.1.min.js"></script>
        <script type="text/javascript" src="js/bootstrap.js"></script>
        <script type="text/javascript" src="js/custom.js"></script>
        <script>
            function getSelectedMethod() {
                const checked = document.querySelector('input[name="paymentMethodChoice"]:checked');
                return checked ? checked.value : 'payos';
            }

            function togglePaymentOption() {
                const method = getSelectedMethod();
                const payosInfoBox = document.getElementById('payosInfoBox');
                const hiddenPaymentMethod = document.getElementById('hiddenPaymentMethod');
                const optPayosCard = document.getElementById('optPayosCard');
                const optCashCard = document.getElementById('optCashCard');

                if (optPayosCard && optCashCard) {
                    optPayosCard.classList.toggle('active', method === 'payos');
                    optCashCard.classList.toggle('active', method === 'cash');
                }
                if (payosInfoBox) {
                    payosInfoBox.style.display = (method === 'payos') ? 'block' : 'none';
                }
                if (hiddenPaymentMethod) {
                    hiddenPaymentMethod.value = method;
                }
            }

            function handleCheckoutClick() {
                const method = getSelectedMethod();
                const hiddenPaymentMethod = document.getElementById('hiddenPaymentMethod');
                if (hiddenPaymentMethod) {
                    hiddenPaymentMethod.value = method;
                }
                submitCheckoutForm();
            }

            function submitCheckoutForm() {
                const form = document.getElementById('checkoutForm');
                if (form) {
                    form.submit();
                }
            }

            document.addEventListener('DOMContentLoaded', togglePaymentOption);
        </script>
    </body>
</html>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Lịch Sử Đơn Hàng - ClothesShop</title>

        <link rel="stylesheet" type="text/css" href="css/bootstrap.css" />
        <link href="https://fonts.googleapis.com/css?family=Baloo+Chettan|Dosis:400,600,700|Poppins:400,600,700&display=swap" rel="stylesheet" />
        <link href="css/style.css?v=5" rel="stylesheet" />
        <link href="css/responsive.css" rel="stylesheet" />
        <script src="https://kit.fontawesome.com/9a14d14ca3.js" crossorigin="anonymous"></script>
        <style>
            .history-wrapper {
                background-color: #f4f6f9;
                padding: 35px 0 60px;
                min-height: 75vh;
            }
            .order-card {
                background: #fff;
                border-radius: 10px;
                box-shadow: 0 2px 10px rgba(15, 23, 42, 0.06);
                margin-bottom: 20px;
                overflow: hidden;
                border: 1px solid #e2e8f0;
            }
            .order-card-header {
                background: #f8fafc;
                padding: 14px 20px;
                border-bottom: 1px solid #e2e8f0;
                display: flex;
                flex-wrap: wrap;
                justify-content: space-between;
                align-items: center;
                gap: 10px;
            }
            .badge-status-pending { background: #fef3c7; color: #b45309; padding: 5px 12px; border-radius: 999px; font-weight: 600; font-size: 12px; }
            .badge-status-paid { background: #dcfce7; color: #15803d; padding: 5px 12px; border-radius: 999px; font-weight: 600; font-size: 12px; }
            .badge-status-cancelled { background: #fee2e2; color: #b91c1c; padding: 5px 12px; border-radius: 999px; font-weight: 600; font-size: 12px; }
        </style>
    </head>

    <body class="sub_page">
        <%@include file="navbar.jsp" %>

        <div class="history-wrapper">
            <div class="container">
                <div class="d-flex flex-wrap justify-content-between align-items-center mb-4">
                    <h2 class="font-weight-bold text-dark mb-0">Lịch Sử Đơn Hàng</h2>
                    <a href="clothes?cp=1" class="btn btn-outline-dark btn-sm">Tiếp tục mua sắm</a>
                </div>

                <c:if test="${empty list}">
                    <div class="bg-white rounded p-5 text-center text-muted shadow-sm">
                        <p class="mb-3">Bạn chưa có đơn hàng nào.</p>
                        <a href="clothes?cp=1" class="btn btn-dark btn-sm">Mua sắm ngay</a>
                    </div>
                </c:if>

                <c:forEach var="orderHistory" items="${list}">
                    <div class="order-card">
                        <div class="order-card-header">
                            <div>
                                <div class="font-weight-bold text-dark">Đơn hàng #${orderHistory.orderId}</div>
                                <div class="small text-muted">
                                    Ngày đặt: <strong><c:out value="${orderHistory.orderDate}"/></strong>
                                    &nbsp;|&nbsp;
                                    Phương thức:
                                    <strong>
                                        <c:choose>
                                            <c:when test="${orderHistory.paymentMethod == 'payos'}">PayOS (VietQR)</c:when>
                                            <c:when test="${orderHistory.paymentMethod == 'transfer'}">Chuyển khoản QR</c:when>
                                            <c:otherwise>Thanh toán khi nhận hàng (COD)</c:otherwise>
                                        </c:choose>
                                    </strong>
                                </div>
                            </div>

                            <div class="d-flex align-items-center" style="gap: 12px;">
                                <span class="font-weight-bold text-danger" style="font-size: 17px;">
                                    <fmt:formatNumber value="${orderHistory.orderTotal}" pattern="#,##0"/>đ
                                </span>
                                <c:choose>
                                    <c:when test="${orderHistory.paymentStatus == 'Paid'}">
                                        <span class="badge-status-paid">
                                            <i class="fa-solid fa-circle-check mr-1"></i>Đã xác nhận thanh toán
                                        </span>
                                    </c:when>
                                    <c:when test="${orderHistory.paymentStatus == 'Cancelled'}">
                                        <span class="badge-status-cancelled">
                                            <i class="fa-solid fa-circle-xmark mr-1"></i>Đã hủy
                                        </span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge-status-pending">
                                            <i class="fa-solid fa-clock mr-1"></i>Chờ Admin xác nhận
                                        </span>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>

                        <div class="p-3">
                            <div class="table-responsive">
                                <table class="table table-sm table-bordered mb-0">
                                    <thead class="thead-light">
                                        <tr>
                                            <th>Tên sản phẩm</th>
                                            <th class="text-center" style="width: 120px;">Số lượng</th>
                                            <th class="text-right" style="width: 160px;">Đơn giá</th>
                                            <th class="text-right" style="width: 180px;">Thành tiền</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="orderDetail" items="${orderHistory.orderDetailsList}">
                                            <tr>
                                                <td><c:out value="${orderDetail.pID.name}"/></td>
                                                <td class="text-center">${orderDetail.quantity}</td>
                                                <td class="text-right"><fmt:formatNumber value="${orderDetail.price}" pattern="#,##0"/>đ</td>
                                                <td class="text-right font-weight-bold">
                                                    <fmt:formatNumber value="${orderDetail.price * orderDetail.quantity}" pattern="#,##0"/>đ
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </div>

        <%@include file="footer.jsp" %>

        <script type="text/javascript" src="js/jquery-3.4.1.min.js"></script>
        <script type="text/javascript" src="js/bootstrap.js"></script>
        <script type="text/javascript" src="js/custom.js"></script>
    </body>
</html>

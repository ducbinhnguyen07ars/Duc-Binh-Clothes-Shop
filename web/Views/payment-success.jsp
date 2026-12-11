<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Kết Quả Đơn Hàng - ClothesShop</title>
    <link rel="stylesheet" type="text/css" href="../css/bootstrap.css">
    <link rel="stylesheet" type="text/css" href="../css/style.css?v=5">
    <link rel="stylesheet" type="text/css" href="../css/responsive.css">
    <script src="https://kit.fontawesome.com/9a14d14ca3.js" crossorigin="anonymous"></script>
    <style>
        .success-wrapper { min-height: 65vh; display: flex; align-items: center; justify-content: center; padding: 40px 15px; background: #f4f6f9; }
        .success-card { background: #fff; text-align: center; max-width: 660px; width: 100%; padding: 42px 30px; border-radius: 12px; box-shadow: 0 4px 22px rgba(0,0,0,.08); }
        .status-icon { width: 76px; height: 76px; line-height: 76px; margin: 0 auto 20px; border-radius: 50%; font-size: 34px; font-weight: bold; }
        .status-icon.paid { background: #dcfce7; color: #15803d; }
        .status-icon.cancelled { background: #fee2e2; color: #b91c1c; }
        .status-icon.pending { background: #fef3c7; color: #d97706; }
        .status-title { font-size: 26px; font-weight: 700; margin-bottom: 12px; }
        .status-title.paid { color: #15803d; }
        .status-title.cancelled { color: #b91c1c; }
        .status-title.pending { color: #b45309; }
        .success-message { color: #475569; font-size: 16px; margin-bottom: 18px; }
        .success-total { font-size: 21px; margin: 20px 0 12px; color: #0f172a; }
        .status-badge { display: inline-block; padding: 6px 16px; border-radius: 999px; font-size: 14px; font-weight: 600; margin-bottom: 18px; }
        .status-badge.paid { background: #dcfce7; color: #15803d; border: 1px solid #86efac; }
        .status-badge.cancelled { background: #fee2e2; color: #b91c1c; border: 1px solid #fca5a5; }
        .status-badge.pending { background: #fef3c7; color: #b45309; border: 1px solid #fcd34d; }
    </style>
</head>
<body class="sub_page">
    <% if (session.getAttribute("paymentSuccess") == null) {
        response.sendRedirect("../home");
        return;
    }
    session.removeAttribute("paymentSuccess"); %>

    <div class="success-wrapper">
        <div class="success-card">
            <c:choose>
                <c:when test="${sessionScope.lastOrderStatus == 'Paid'}">
                    <div class="status-icon paid"><i class="fa-solid fa-check"></i></div>
                    <h1 class="status-title paid">Thanh toán thành công!</h1>
                    <p class="success-message">
                        Đơn hàng <strong>#<c:out value="${sessionScope.lastOrderId}"/></strong> của bạn đã được thanh toán và xác nhận tự động qua hệ thống PayOS.
                    </p>
                    <div class="status-badge paid">
                        <i class="fa-solid fa-circle-check mr-1"></i>Đã thanh toán qua PayOS
                    </div>
                </c:when>
                <c:when test="${sessionScope.lastOrderStatus == 'Cancelled'}">
                    <div class="status-icon cancelled"><i class="fa-solid fa-xmark"></i></div>
                    <h1 class="status-title cancelled">Thanh toán đã bị hủy</h1>
                    <p class="success-message">
                        Giao dịch cho đơn hàng <strong>#<c:out value="${sessionScope.lastOrderId}"/></strong> chưa hoàn tất hoặc đã bị hủy. Số lượng sản phẩm đã được hoàn lại vào kho.
                    </p>
                    <div class="status-badge cancelled">
                        <i class="fa-solid fa-circle-xmark mr-1"></i>Đã hủy
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="status-icon pending"><i class="fa-solid fa-clock"></i></div>
                    <h1 class="status-title pending">Đặt hàng thành công — Chờ xác nhận</h1>
                    <p class="success-message">
                        Đơn hàng <c:if test="${not empty sessionScope.lastOrderId}"><strong>#<c:out value="${sessionScope.lastOrderId}"/></strong></c:if> đã được ghi nhận vào hệ thống và đang chờ xác nhận.
                    </p>
                    <div class="status-badge pending">
                        <i class="fa-solid fa-hourglass-half mr-1"></i>Trạng thái: Chờ xác nhận
                    </div>
                </c:otherwise>
            </c:choose>

            <div class="success-total">
                Tổng giá trị đơn hàng:
                <strong class="text-danger"><fmt:formatNumber value="${sessionScope.lastOrderTotal}" pattern="#,##0"/>đ</strong>
            </div>
            <p class="small text-muted mb-4">
                Phương thức:
                <strong>
                    <c:choose>
                        <c:when test="${sessionScope.lastPaymentMethod == 'payos'}">PayOS (VietQR)</c:when>
                        <c:when test="${sessionScope.lastPaymentMethod == 'transfer'}">Chuyển khoản ngân hàng (QR)</c:when>
                        <c:otherwise>Thanh toán khi nhận hàng (COD)</c:otherwise>
                    </c:choose>
                </strong>
            </p>
            <div>
                <a href="../home" class="btn btn-primary mt-2 mr-2">Tiếp tục mua sắm</a>
                <a href="../orderhistory" class="btn btn-outline-secondary mt-2">Xem lịch sử đơn hàng</a>
            </div>
        </div>
    </div>
</body>
</html>

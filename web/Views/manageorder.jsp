<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Quản Lý Đơn Hàng - ClothesShop</title>

        <link rel="stylesheet" type="text/css" href="css/bootstrap.css" />
        <link href="https://fonts.googleapis.com/css?family=Baloo+Chettan|Dosis:400,600,700|Poppins:400,600,700&display=swap" rel="stylesheet" />
        <link href="css/style.css?v=5" rel="stylesheet" />
        <link href="css/responsive.css" rel="stylesheet" />
        <script src="https://kit.fontawesome.com/9a14d14ca3.js" crossorigin="anonymous"></script>
        <style>
            .admin-wrapper {
                background-color: #f4f6f9;
                padding: 35px 0 60px;
                min-height: 75vh;
            }
            .stat-card {
                background: #fff;
                border-radius: 10px;
                padding: 16px 20px;
                box-shadow: 0 2px 10px rgba(15, 23, 42, 0.06);
                border-left: 4px solid #4f46e5;
            }
            .stat-card.pending { border-left-color: #f59e0b; }
            .stat-card.paid { border-left-color: #10b981; }
            .stat-card.cancelled { border-left-color: #ef4444; }
            .stat-label { font-size: 12px; color: #64748b; font-weight: 600; text-transform: uppercase; }
            .stat-value { font-size: 24px; font-weight: 700; color: #0f172a; margin-top: 4px; }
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
                gap: 12px;
            }
            .badge-status-pending { background: #fef3c7; color: #b45309; padding: 5px 12px; border-radius: 999px; font-weight: 600; font-size: 12px; }
            .badge-status-paid { background: #dcfce7; color: #15803d; padding: 5px 12px; border-radius: 999px; font-weight: 600; font-size: 12px; }
            .badge-status-cancelled { background: #fee2e2; color: #b91c1c; padding: 5px 12px; border-radius: 999px; font-weight: 600; font-size: 12px; }
        </style>
    </head>

    <body class="sub_page">
        <%@include file="navbar.jsp" %>

        <div class="admin-wrapper">
            <div class="container">
                <div class="d-flex flex-wrap justify-content-between align-items-center mb-4">
                    <div>
                        <h2 class="font-weight-bold text-dark mb-1">
                            <i class="fa-solid fa-receipt text-primary mr-2"></i>Quản Lý Đơn Hàng &amp; Xác Nhận Thanh Toán
                        </h2>
                        <p class="text-muted mb-0">Chỉ quản trị viên (Admin) mới có quyền xác nhận đơn hàng đã thanh toán hoặc hủy đơn.</p>
                    </div>
                    <a href="sales" class="btn btn-outline-primary btn-sm mt-2 mt-md-0">
                        <i class="fa-solid fa-chart-line mr-1"></i>Xem báo cáo doanh số
                    </a>
                </div>

                <c:if test="${not empty sessionScope.orderSuccess}">
                    <div class="alert alert-success alert-dismissible fade show" role="alert">
                        <c:out value="${sessionScope.orderSuccess}"/>
                        <button type="button" class="close" data-dismiss="alert" aria-label="Close">
                            <span aria-hidden="true">&times;</span>
                        </button>
                    </div>
                    <c:remove var="orderSuccess" scope="session"/>
                </c:if>
                <c:if test="${not empty sessionScope.orderError}">
                    <div class="alert alert-danger alert-dismissible fade show" role="alert">
                        <c:out value="${sessionScope.orderError}"/>
                        <button type="button" class="close" data-dismiss="alert" aria-label="Close">
                            <span aria-hidden="true">&times;</span>
                        </button>
                    </div>
                    <c:remove var="orderError" scope="session"/>
                </c:if>

                <!-- KPI cards -->
                <div class="row mb-4">
                    <div class="col-md-3 col-sm-6 mb-3">
                        <div class="stat-card">
                            <div class="stat-label">Tổng đơn hàng</div>
                            <div class="stat-value">${totalOrders}</div>
                        </div>
                    </div>
                    <div class="col-md-3 col-sm-6 mb-3">
                        <div class="stat-card pending">
                            <div class="stat-label">Chờ xác nhận</div>
                            <div class="stat-value text-warning">${pendingCount}</div>
                        </div>
                    </div>
                    <div class="col-md-3 col-sm-6 mb-3">
                        <div class="stat-card paid">
                            <div class="stat-label">Đã thanh toán</div>
                            <div class="stat-value text-success">${paidCount}</div>
                        </div>
                    </div>
                    <div class="col-md-3 col-sm-6 mb-3">
                        <div class="stat-card cancelled">
                            <div class="stat-label">Đã hủy</div>
                            <div class="stat-value text-danger">${cancelledCount}</div>
                        </div>
                    </div>
                </div>

                <!-- Filter buttons -->
                <div class="mb-4">
                    <a href="manageorder?status=all" class="btn btn-sm mr-1 ${statusFilter == 'all' ? 'btn-dark' : 'btn-outline-dark'}">Tất cả (${totalOrders})</a>
                    <a href="manageorder?status=Pending" class="btn btn-sm mr-1 ${statusFilter == 'Pending' ? 'btn-warning' : 'btn-outline-warning'}">Chờ xác nhận (${pendingCount})</a>
                    <a href="manageorder?status=Paid" class="btn btn-sm mr-1 ${statusFilter == 'Paid' ? 'btn-success' : 'btn-outline-success'}">Đã thanh toán (${paidCount})</a>
                    <a href="manageorder?status=Cancelled" class="btn btn-sm ${statusFilter == 'Cancelled' ? 'btn-danger' : 'btn-outline-danger'}">Đã hủy (${cancelledCount})</a>
                </div>

                <c:if test="${empty list}">
                    <div class="bg-white rounded p-5 text-center text-muted shadow-sm">
                        Không có đơn hàng nào trong trạng thái này.
                    </div>
                </c:if>

                <c:forEach var="orderHistory" items="${list}">
                    <div class="order-card">
                        <div class="order-card-header">
                            <div>
                                <div class="font-weight-bold text-dark" style="font-size: 16px;">
                                    Đơn hàng #${orderHistory.orderId} &bull; <c:out value="${orderHistory.customer.fullName}"/>
                                </div>
                                <div class="small text-muted mt-1">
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

                            <div class="d-flex flex-wrap align-items-center" style="gap: 10px;">
                                <span class="font-weight-bold text-danger mr-2" style="font-size: 17px;">
                                    <fmt:formatNumber value="${orderHistory.orderTotal}" pattern="#,##0"/>đ
                                </span>

                                <c:choose>
                                    <c:when test="${orderHistory.paymentStatus == 'Paid'}">
                                        <span class="badge-status-paid">
                                            <i class="fa-solid fa-circle-check mr-1"></i>Đã thanh toán
                                        </span>
                                    </c:when>
                                    <c:when test="${orderHistory.paymentStatus == 'Cancelled'}">
                                        <span class="badge-status-cancelled">
                                            <i class="fa-solid fa-circle-xmark mr-1"></i>Đã hủy
                                        </span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge-status-pending">
                                            <i class="fa-solid fa-clock mr-1"></i>Chờ xác nhận
                                        </span>

                                        <form action="manageorder" method="post" class="m-0 d-inline"
                                              onsubmit="return confirm('Xác nhận đơn hàng #${orderHistory.orderId} đã thanh toán thành công?');">
                                            <input type="hidden" name="orderId" value="${orderHistory.orderId}">
                                            <input type="hidden" name="action" value="confirm">
                                            <input type="hidden" name="statusFilter" value="${statusFilter}">
                                            <button type="submit" class="btn btn-success btn-sm font-weight-bold">
                                                <i class="fa-solid fa-check mr-1"></i>Xác nhận đã thanh toán
                                            </button>
                                        </form>

                                        <form action="manageorder" method="post" class="m-0 d-inline"
                                              onsubmit="return confirm('Bạn có chắc chắn muốn hủy đơn hàng #${orderHistory.orderId}? Tồn kho sẽ được hoàn lại.');">
                                            <input type="hidden" name="orderId" value="${orderHistory.orderId}">
                                            <input type="hidden" name="action" value="cancel">
                                            <input type="hidden" name="statusFilter" value="${statusFilter}">
                                            <button type="submit" class="btn btn-outline-danger btn-sm">
                                                Hủy đơn
                                            </button>
                                        </form>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>

                        <div class="p-3">
                            <div class="table-responsive">
                                <table class="table table-sm table-bordered mb-0">
                                    <thead class="thead-light">
                                        <tr>
                                            <th>Sản phẩm</th>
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

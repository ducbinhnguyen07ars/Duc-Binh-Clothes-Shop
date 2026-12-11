<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="utf-8" />
        <meta http-equiv="X-UA-Compatible" content="IE=edge" />
        <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no" />
        <title>Quản Lý Doanh Số - ClothesShop</title>

        <link rel="stylesheet" type="text/css" href="css/bootstrap.css" />
        <link href="https://fonts.googleapis.com/css?family=Baloo+Chettan|Dosis:400,600,700|Poppins:400,600,700&display=swap" rel="stylesheet" />
        <link href="css/style.css?v=5" rel="stylesheet" />
        <link href="css/responsive.css" rel="stylesheet" />
        <script src="https://kit.fontawesome.com/9a14d14ca3.js" crossorigin="anonymous"></script>
        <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
        <style>
            .admin-wrapper {
                background-color: #f4f6f9;
                padding: 35px 0 60px;
                min-height: 75vh;
            }
            .page-header-bar {
                display: flex;
                flex-wrap: wrap;
                justify-content: space-between;
                align-items: center;
                gap: 12px;
                margin-bottom: 24px;
            }
            .kpi-card {
                background: #fff;
                border-radius: 10px;
                padding: 20px;
                box-shadow: 0 2px 10px rgba(15, 23, 42, 0.06);
                border-left: 4px solid #4f46e5;
                height: 100%;
            }
            .kpi-card.green { border-left-color: #10b981; }
            .kpi-card.blue { border-left-color: #0ea5e9; }
            .kpi-card.amber { border-left-color: #f59e0b; }
            .kpi-label {
                font-size: 13px;
                color: #64748b;
                text-transform: uppercase;
                font-weight: 600;
                margin-bottom: 6px;
            }
            .kpi-value {
                font-size: 24px;
                font-weight: 700;
                color: #0f172a;
                margin: 0;
            }
            .panel-card {
                background: #fff;
                border-radius: 10px;
                padding: 20px;
                box-shadow: 0 2px 10px rgba(15, 23, 42, 0.06);
                margin-bottom: 24px;
            }
            .panel-title {
                font-size: 17px;
                font-weight: 700;
                color: #1e293b;
                margin-bottom: 16px;
            }
            .preset-btn {
                margin-right: 6px;
                margin-bottom: 6px;
            }
            .product-thumb {
                width: 44px;
                height: 44px;
                object-fit: cover;
                border-radius: 6px;
                border: 1px solid #e2e8f0;
                margin-right: 10px;
            }
            .chart-container {
                position: relative;
                height: 300px;
                width: 100%;
            }
        </style>
    </head>

    <body class="sub_page">
        <%@include file="navbar.jsp" %>

        <div class="admin-wrapper">
            <div class="container">
                <div class="page-header-bar">
                    <div>
                        <h2 class="mb-1 font-weight-bold text-dark">
                            <i class="fa-solid fa-chart-line text-primary mr-2"></i>Quản Lý Doanh Số Bán Hàng
                        </h2>
                        <p class="text-muted mb-0">Theo dõi doanh thu, số đơn hàng, tỷ trọng danh mục và sản phẩm bán chạy (chỉ tính các đơn hàng đã được Admin xác nhận thanh toán).</p>
                    </div>
                    <div>
                        <a href="manageorder" class="btn btn-outline-secondary btn-sm">
                            <i class="fa-solid fa-receipt mr-1"></i>Xem danh sách đơn hàng
                        </a>
                    </div>
                </div>

                <c:if test="${not empty errorMsg}">
                    <div class="alert alert-warning"><c:out value="${errorMsg}"/></div>
                </c:if>

                <!-- Filter Bar -->
                <div class="panel-card">
                    <div class="row align-items-end">
                        <div class="col-lg-6 mb-3 mb-lg-0">
                            <div class="small text-muted font-weight-bold mb-2">LỌC NHANH</div>
                            <a href="sales?preset=all" class="btn btn-sm preset-btn ${preset == 'all' || (empty preset && empty fromDate && empty toDate) ? 'btn-primary' : 'btn-outline-primary'}">Tất cả</a>
                            <a href="sales?preset=today" class="btn btn-sm preset-btn ${preset == 'today' ? 'btn-primary' : 'btn-outline-primary'}">Hôm nay</a>
                            <a href="sales?preset=7days" class="btn btn-sm preset-btn ${preset == '7days' ? 'btn-primary' : 'btn-outline-primary'}">7 ngày qua</a>
                            <a href="sales?preset=month" class="btn btn-sm preset-btn ${preset == 'month' ? 'btn-primary' : 'btn-outline-primary'}">Tháng này</a>
                            <a href="sales?preset=year" class="btn btn-sm preset-btn ${preset == 'year' ? 'btn-primary' : 'btn-outline-primary'}">Năm nay</a>
                        </div>
                        <div class="col-lg-6">
                            <form action="sales" method="get" class="form-row align-items-end">
                                <div class="col-sm-4 mb-2 mb-sm-0">
                                    <label class="small text-muted font-weight-bold mb-1">Từ ngày</label>
                                    <input type="date" name="fromDate" value="${fromDate}" class="form-control form-control-sm">
                                </div>
                                <div class="col-sm-4 mb-2 mb-sm-0">
                                    <label class="small text-muted font-weight-bold mb-1">Đến ngày</label>
                                    <input type="date" name="toDate" value="${toDate}" class="form-control form-control-sm">
                                </div>
                                <div class="col-sm-4">
                                    <button type="submit" class="btn btn-primary btn-sm btn-block">
                                        <i class="fa-solid fa-filter mr-1"></i>Lọc dữ liệu
                                    </button>
                                </div>
                            </form>
                        </div>
                    </div>
                </div>

                <!-- KPI Cards -->
                <div class="row mb-4">
                    <div class="col-md-3 col-sm-6 mb-3">
                        <div class="kpi-card green">
                            <div class="kpi-label">Tổng doanh thu</div>
                            <p class="kpi-value text-success">
                                <fmt:formatNumber value="${summary.totalRevenue}" pattern="#,##0"/> VND
                            </p>
                        </div>
                    </div>
                    <div class="col-md-3 col-sm-6 mb-3">
                        <div class="kpi-card blue">
                            <div class="kpi-label">Tổng đơn hàng</div>
                            <p class="kpi-value text-info">${summary.totalOrders}</p>
                        </div>
                    </div>
                    <div class="col-md-3 col-sm-6 mb-3">
                        <div class="kpi-card">
                            <div class="kpi-label">Sản phẩm đã bán</div>
                            <p class="kpi-value text-primary">${summary.totalItemsSold}</p>
                        </div>
                    </div>
                    <div class="col-md-3 col-sm-6 mb-3">
                        <div class="kpi-card amber">
                            <div class="kpi-label">Giá trị TB / đơn</div>
                            <p class="kpi-value text-warning">
                                <fmt:formatNumber value="${summary.averageOrderValue}" pattern="#,##0"/> VND
                            </p>
                        </div>
                    </div>
                </div>

                <!-- Charts -->
                <div class="row">
                    <div class="col-lg-8">
                        <div class="panel-card">
                            <div class="panel-title">Biểu đồ doanh thu theo ngày</div>
                            <c:choose>
                                <c:when test="${empty dailySales}">
                                    <p class="text-muted text-center py-5 mb-0">Chưa có dữ liệu đơn hàng trong khoảng thời gian đã chọn.</p>
                                </c:when>
                                <c:otherwise>
                                    <div class="chart-container">
                                        <canvas id="dailyRevenueChart"></canvas>
                                    </div>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                    <div class="col-lg-4">
                        <div class="panel-card">
                            <div class="panel-title">Tỷ trọng theo danh mục</div>
                            <c:choose>
                                <c:when test="${summary.totalRevenue == 0}">
                                    <p class="text-muted text-center py-5 mb-0">Chưa có doanh thu theo danh mục.</p>
                                </c:when>
                                <c:otherwise>
                                    <div class="chart-container">
                                        <canvas id="categoryShareChart"></canvas>
                                    </div>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                </div>

                <!-- Detailed Tables -->
                <div class="row">
                    <div class="col-lg-6">
                        <div class="panel-card">
                            <div class="panel-title">Doanh thu theo ngày</div>
                            <div class="table-responsive">
                                <table class="table table-sm table-hover mb-0">
                                    <thead class="thead-light">
                                        <tr>
                                            <th>Ngày</th>
                                            <th class="text-right">Số đơn</th>
                                            <th class="text-right">SL bán</th>
                                            <th class="text-right">Doanh thu</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:if test="${empty dailySales}">
                                            <tr><td colspan="4" class="text-center text-muted py-3">Không có dữ liệu</td></tr>
                                        </c:if>
                                        <c:forEach items="${dailySales}" var="d">
                                            <tr>
                                                <td><c:out value="${d.date}"/></td>
                                                <td class="text-right">${d.orderCount}</td>
                                                <td class="text-right">${d.itemsSold}</td>
                                                <td class="text-right font-weight-bold">
                                                    <fmt:formatNumber value="${d.revenue}" pattern="#,##0"/> VND
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>

                    <div class="col-lg-6">
                        <div class="panel-card">
                            <div class="panel-title">Doanh thu theo danh mục</div>
                            <div class="table-responsive">
                                <table class="table table-sm table-hover mb-0">
                                    <thead class="thead-light">
                                        <tr>
                                            <th>Danh mục</th>
                                            <th class="text-right">SL bán</th>
                                            <th class="text-right">Doanh thu</th>
                                            <th class="text-right">Tỷ trọng</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach items="${categorySales}" var="c">
                                            <tr>
                                                <td><c:out value="${c.categoryName}"/></td>
                                                <td class="text-right">${c.quantitySold}</td>
                                                <td class="text-right font-weight-bold">
                                                    <fmt:formatNumber value="${c.revenue}" pattern="#,##0"/> VND
                                                </td>
                                                <td class="text-right">
                                                    <c:choose>
                                                        <c:when test="${summary.totalRevenue > 0}">
                                                            <fmt:formatNumber value="${(c.revenue * 100.0) / summary.totalRevenue}" maxFractionDigits="1"/>%
                                                        </c:when>
                                                        <c:otherwise>0%</c:otherwise>
                                                    </c:choose>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Top Selling Products -->
                <div class="panel-card">
                    <div class="panel-title">Sản phẩm bán chạy</div>
                    <div class="table-responsive">
                        <table class="table table-striped table-hover mb-0">
                            <thead class="thead-light">
                                <tr>
                                    <th>#</th>
                                    <th>Sản phẩm</th>
                                    <th>Danh mục</th>
                                    <th class="text-right">Số lượng bán</th>
                                    <th class="text-right">Doanh thu</th>
                                    <th class="text-right">Tồn kho hiện tại</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:if test="${empty productSales}">
                                    <tr><td colspan="6" class="text-center text-muted py-3">Chưa có sản phẩm nào được bán trong khoảng thời gian này.</td></tr>
                                </c:if>
                                <c:forEach items="${productSales}" var="p" varStatus="st">
                                    <tr>
                                        <td class="align-middle">${st.index + 1}</td>
                                        <td class="align-middle">
                                            <div class="d-flex align-items-center">
                                                <img src="${p.image}" alt="" class="product-thumb" onerror="this.style.display='none'">
                                                <span class="font-weight-bold"><c:out value="${p.productName}"/></span>
                                            </div>
                                        </td>
                                        <td class="align-middle"><c:out value="${p.categoryName}"/></td>
                                        <td class="align-middle text-right">${p.quantitySold}</td>
                                        <td class="align-middle text-right font-weight-bold text-success">
                                            <fmt:formatNumber value="${p.revenue}" pattern="#,##0"/> VND
                                        </td>
                                        <td class="align-middle text-right">
                                            <span class="badge ${p.currentStock <= 5 ? 'badge-danger' : 'badge-secondary'}">
                                                ${p.currentStock}
                                            </span>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>

        <%@include file="footer.jsp" %>

        <script type="text/javascript" src="js/jquery-3.4.1.min.js"></script>
        <script type="text/javascript" src="js/bootstrap.js"></script>
        <script type="text/javascript" src="js/custom.js"></script>
        <script>
            (function () {
                const dailyLabels = [
                    <c:forEach items="${dailySales}" var="d" varStatus="st">
                        "<c:out value='${d.date}'/>"<c:if test="${!st.last}">,</c:if>
                    </c:forEach>
                ];
                const dailyRevenues = [
                    <c:forEach items="${dailySales}" var="d" varStatus="st">
                        ${d.revenue}<c:if test="${!st.last}">,</c:if>
                    </c:forEach>
                ];

                const dailyCanvas = document.getElementById('dailyRevenueChart');
                if (dailyCanvas && dailyLabels.length > 0 && typeof Chart !== 'undefined') {
                    new Chart(dailyCanvas, {
                        type: 'bar',
                        data: {
                            labels: dailyLabels,
                            datasets: [{
                                label: 'Doanh thu (VND)',
                                data: dailyRevenues,
                                backgroundColor: 'rgba(79, 70, 229, 0.75)',
                                borderColor: '#4f46e5',
                                borderWidth: 1,
                                borderRadius: 6
                            }]
                        },
                        options: {
                            responsive: true,
                            maintainAspectRatio: false,
                            scales: {
                                y: {
                                    beginAtZero: true,
                                    ticks: {
                                        callback: function (val) {
                                            return Number(val).toLocaleString('vi-VN') + ' VND';
                                        }
                                    }
                                }
                            }
                        }
                    });
                }

                const catLabels = [
                    <c:forEach items="${categorySales}" var="c" varStatus="st">
                        "<c:out value='${c.categoryName}'/>"<c:if test="${!st.last}">,</c:if>
                    </c:forEach>
                ];
                const catRevenues = [
                    <c:forEach items="${categorySales}" var="c" varStatus="st">
                        ${c.revenue}<c:if test="${!st.last}">,</c:if>
                    </c:forEach>
                ];

                const catCanvas = document.getElementById('categoryShareChart');
                if (catCanvas && catLabels.length > 0 && typeof Chart !== 'undefined') {
                    new Chart(catCanvas, {
                        type: 'doughnut',
                        data: {
                            labels: catLabels,
                            datasets: [{
                                data: catRevenues,
                                backgroundColor: ['#0ea5e9', '#10b981', '#f59e0b', '#8b5cf6', '#ef4444']
                            }]
                        },
                        options: {
                            responsive: true,
                            maintainAspectRatio: false
                        }
                    });
                }
            })();
        </script>
    </body>
</html>

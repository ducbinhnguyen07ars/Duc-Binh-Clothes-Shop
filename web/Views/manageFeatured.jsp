<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="utf-8" />
        <meta http-equiv="X-UA-Compatible" content="IE=edge" />
        <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no" />
        <title>Quản Lý Sản Phẩm Nổi Bật - ClothesShop</title>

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
            .panel-card {
                background: #fff;
                border-radius: 10px;
                padding: 22px;
                box-shadow: 0 2px 10px rgba(15, 23, 42, 0.06);
            }
            .feat-thumb {
                width: 52px;
                height: 52px;
                object-fit: cover;
                border-radius: 6px;
                border: 1px solid #e2e8f0;
            }
            .featured-row {
                cursor: pointer;
                transition: background-color 0.15s ease;
            }
            .featured-row.is-selected {
                background-color: #eff6ff;
            }
        </style>
    </head>

    <body class="sub_page">
        <%@include file="navbar.jsp" %>

        <div class="admin-wrapper">
            <div class="container">
                <div class="d-flex flex-wrap justify-content-between align-items-center mb-4">
                    <div>
                        <h2 class="font-weight-bold text-dark mb-1">
                            <i class="fa-solid fa-star text-warning mr-2"></i>Chỉnh Sửa Sản Phẩm Nổi Bật
                        </h2>
                        <p class="text-muted mb-0">
                            Chọn các sản phẩm hiển thị tại mục <strong>Sản Phẩm Nổi Bật</strong> trên Trang chủ (nên chọn 4 sản phẩm để hiển thị cân đối 1 hàng).
                        </p>
                    </div>
                    <a href="home" class="btn btn-outline-secondary btn-sm mt-2 mt-md-0">
                        <i class="fa-solid fa-arrow-left mr-1"></i>Về Trang chủ
                    </a>
                </div>

                <c:if test="${not empty sessionScope.featuredSuccess}">
                    <div class="alert alert-success alert-dismissible fade show" role="alert">
                        <c:out value="${sessionScope.featuredSuccess}"/>
                        <button type="button" class="close" data-dismiss="alert" aria-label="Close">
                            <span aria-hidden="true">&times;</span>
                        </button>
                    </div>
                    <c:remove var="featuredSuccess" scope="session"/>
                </c:if>
                <c:if test="${not empty sessionScope.featuredError}">
                    <div class="alert alert-danger alert-dismissible fade show" role="alert">
                        <c:out value="${sessionScope.featuredError}"/>
                        <button type="button" class="close" data-dismiss="alert" aria-label="Close">
                            <span aria-hidden="true">&times;</span>
                        </button>
                    </div>
                    <c:remove var="featuredError" scope="session"/>
                </c:if>

                <form action="featured" method="post" class="panel-card">
                    <div class="d-flex flex-wrap justify-content-between align-items-center mb-3 pb-3 border-bottom">
                        <div>
                            <span class="font-weight-bold">Đang chọn: </span>
                            <span id="selectedCount" class="badge badge-primary px-2 py-1" style="font-size: 13px;">0</span>
                            <span class="text-muted small ml-2">(bỏ chọn tất cả để dùng mặc định 4 sản phẩm đầu tiên)</span>
                        </div>
                        <div class="mt-2 mt-md-0">
                            <button type="submit" name="redirect" value="featured" class="btn btn-primary btn-sm mr-2">
                                <i class="fa-solid fa-floppy-disk mr-1"></i>Lưu thay đổi
                            </button>
                            <button type="submit" name="redirect" value="home" class="btn btn-success btn-sm">
                                <i class="fa-solid fa-check mr-1"></i>Lưu &amp; Xem Trang chủ
                            </button>
                        </div>
                    </div>

                    <div class="table-responsive">
                        <table class="table table-hover mb-0">
                            <thead class="thead-light">
                                <tr>
                                    <th style="width: 60px;" class="text-center">Nổi bật</th>
                                    <th>Sản phẩm</th>
                                    <th class="text-right">Giá bán</th>
                                    <th class="text-right">Tồn kho</th>
                                    <th class="text-center">Trạng thái</th>
                                    <th class="text-right">Chi tiết</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach items="${products}" var="p">
                                    <tr class="featured-row ${p.featured ? 'is-selected' : ''}" onclick="toggleRow(this, event)">
                                        <td class="align-middle text-center">
                                            <input type="checkbox" name="featuredIds" value="${p.id}"
                                                   class="featured-checkbox"
                                                   style="width: 18px; height: 18px; cursor: pointer;"
                                                   ${p.featured ? 'checked' : ''}
                                                   onclick="event.stopPropagation(); updateCount();">
                                        </td>
                                        <td class="align-middle">
                                            <div class="d-flex align-items-center">
                                                <img src="${p.image}" alt="" class="feat-thumb mr-3"
                                                     onerror="this.onerror=null;this.src='images/shop-img.jpg';">
                                                <div>
                                                    <div class="font-weight-bold text-dark"><c:out value="${p.name}"/></div>
                                                    <div class="small text-muted">ID: #${p.id}</div>
                                                </div>
                                            </div>
                                        </td>
                                        <td class="align-middle text-right font-weight-bold">
                                            <fmt:formatNumber pattern="#,##0" value="${p.price}"/>đ
                                        </td>
                                        <td class="align-middle text-right">${p.quantity}</td>
                                        <td class="align-middle text-center">
                                            <c:choose>
                                                <c:when test="${p.status == 1}">
                                                    <span class="badge badge-secondary">Đang ẩn</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge badge-success">Đang bán</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td class="align-middle text-right" onclick="event.stopPropagation();">
                                            <a href="update?pid=${p.id}" class="btn btn-outline-primary btn-sm">Sửa SP</a>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </form>
            </div>
        </div>

        <%@include file="footer.jsp" %>

        <script type="text/javascript" src="js/jquery-3.4.1.min.js"></script>
        <script type="text/javascript" src="js/bootstrap.js"></script>
        <script type="text/javascript" src="js/custom.js"></script>
        <script>
            function updateCount() {
                const boxes = document.querySelectorAll('.featured-checkbox');
                let count = 0;
                boxes.forEach(function (box) {
                    const row = box.closest('tr');
                    if (box.checked) {
                        count++;
                        if (row) row.classList.add('is-selected');
                    } else {
                        if (row) row.classList.remove('is-selected');
                    }
                });
                document.getElementById('selectedCount').textContent = count;
            }

            function toggleRow(row, event) {
                const cb = row.querySelector('.featured-checkbox');
                if (cb) {
                    cb.checked = !cb.checked;
                    updateCount();
                }
            }

            document.addEventListener('DOMContentLoaded', updateCount);
        </script>
    </body>
</html>

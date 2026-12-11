<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="utf-8" />
        <meta http-equiv="X-UA-Compatible" content="IE=edge" />
        <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no" />
        <title>Quản Lý Tài Khoản - ClothesShop</title>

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
                padding: 18px 20px;
                box-shadow: 0 2px 10px rgba(15, 23, 42, 0.06);
                border-left: 4px solid #4f46e5;
            }
            .stat-card.admin { border-left-color: #ef4444; }
            .stat-card.customer { border-left-color: #10b981; }
            .stat-label {
                font-size: 12px;
                color: #64748b;
                font-weight: 600;
                text-transform: uppercase;
            }
            .stat-value {
                font-size: 24px;
                font-weight: 700;
                color: #0f172a;
                margin-top: 4px;
            }
            .panel-card {
                background: #fff;
                border-radius: 10px;
                padding: 20px;
                box-shadow: 0 2px 10px rgba(15, 23, 42, 0.06);
                margin-bottom: 24px;
            }
            .badge-role-admin {
                background-color: #fee2e2;
                color: #b91c1c;
                padding: 4px 10px;
                border-radius: 999px;
                font-size: 12px;
                font-weight: 600;
            }
            .badge-role-customer {
                background-color: #dcfce7;
                color: #15803d;
                padding: 4px 10px;
                border-radius: 999px;
                font-size: 12px;
                font-weight: 600;
            }
        </style>
    </head>

    <body class="sub_page">
        <%@include file="navbar.jsp" %>

        <div class="admin-wrapper">
            <div class="container-fluid px-4">
                <div class="d-flex flex-wrap justify-content-between align-items-center mb-4">
                    <div>
                        <h2 class="font-weight-bold text-dark mb-1">
                            <i class="fa-solid fa-users-gear text-primary mr-2"></i>Quản Lý Tài Khoản Người Dùng
                        </h2>
                        <p class="text-muted mb-0">Tìm kiếm, lọc vai trò, thêm mới, chỉnh sửa thông tin và phân quyền tài khoản.</p>
                    </div>
                </div>

                <c:if test="${not empty sessionScope.accSuccess}">
                    <div class="alert alert-success alert-dismissible fade show" role="alert">
                        <c:out value="${sessionScope.accSuccess}"/>
                        <button type="button" class="close" data-dismiss="alert" aria-label="Close">
                            <span aria-hidden="true">&times;</span>
                        </button>
                    </div>
                    <c:remove var="accSuccess" scope="session"/>
                </c:if>
                <c:if test="${not empty sessionScope.accError}">
                    <div class="alert alert-danger alert-dismissible fade show" role="alert">
                        <c:out value="${sessionScope.accError}"/>
                        <button type="button" class="close" data-dismiss="alert" aria-label="Close">
                            <span aria-hidden="true">&times;</span>
                        </button>
                    </div>
                    <c:remove var="accError" scope="session"/>
                </c:if>

                <!-- Account Summary Stats -->
                <div class="row mb-4">
                    <div class="col-md-4 mb-3">
                        <div class="stat-card">
                            <div class="stat-label">Tổng tài khoản</div>
                            <div class="stat-value">${totalAccounts}</div>
                        </div>
                    </div>
                    <div class="col-md-4 mb-3">
                        <div class="stat-card admin">
                            <div class="stat-label">Quản trị viên (Admin)</div>
                            <div class="stat-value text-danger">${totalAdmins}</div>
                        </div>
                    </div>
                    <div class="col-md-4 mb-3">
                        <div class="stat-card customer">
                            <div class="stat-label">Khách hàng (Customer)</div>
                            <div class="stat-value text-success">${totalCustomers}</div>
                        </div>
                    </div>
                </div>

                <div class="row">
                    <!-- Left: Search + Table -->
                    <div class="col-lg-8">
                        <div class="panel-card">
                            <form action="managerAcc" method="get" class="form-row align-items-end mb-3">
                                <div class="col-md-6 mb-2 mb-md-0">
                                    <label class="small text-muted font-weight-bold mb-1">Tìm kiếm</label>
                                    <input type="text" name="keyword" class="form-control form-control-sm"
                                           placeholder="Họ tên, username, email hoặc SĐT..."
                                           value="<c:out value='${keyword}'/>">
                                </div>
                                <div class="col-md-3 mb-2 mb-md-0">
                                    <label class="small text-muted font-weight-bold mb-1">Vai trò</label>
                                    <select name="roleFilter" class="form-control form-control-sm">
                                        <option value="all" ${roleFilter == 'all' ? 'selected' : ''}>Tất cả</option>
                                        <option value="admin" ${roleFilter == 'admin' ? 'selected' : ''}>Admin</option>
                                        <option value="customer" ${roleFilter == 'customer' ? 'selected' : ''}>Customer</option>
                                    </select>
                                </div>
                                <div class="col-md-3 d-flex">
                                    <button type="submit" class="btn btn-primary btn-sm mr-2 flex-fill">
                                        <i class="fa-solid fa-magnifying-glass mr-1"></i>Lọc
                                    </button>
                                    <a href="managerAcc" class="btn btn-outline-secondary btn-sm">Đặt lại</a>
                                </div>
                            </form>

                            <div class="table-responsive">
                                <table class="table table-striped table-hover mb-0">
                                    <thead class="thead-light">
                                        <tr>
                                            <th>#</th>
                                            <th>Họ tên</th>
                                            <th>Username</th>
                                            <th>Email</th>
                                            <th>SĐT</th>
                                            <th>Địa chỉ</th>
                                            <th>Vai trò</th>
                                            <th class="text-right">Thao tác</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:if test="${empty listCus}">
                                            <tr>
                                                <td colspan="8" class="text-center text-muted py-4">
                                                    Không tìm thấy tài khoản phù hợp.
                                                </td>
                                            </tr>
                                        </c:if>
                                        <c:forEach items="${listCus}" var="cus" varStatus="st">
                                            <tr>
                                                <td class="align-middle">${st.index + 1}</td>
                                                <td class="align-middle font-weight-bold"><c:out value="${cus.fullName}"/></td>
                                                <td class="align-middle"><code><c:out value="${cus.user}"/></code></td>
                                                <td class="align-middle"><c:out value="${cus.email}"/></td>
                                                <td class="align-middle"><c:out value="${cus.phoneNumber}"/></td>
                                                <td class="align-middle"><c:out value="${cus.address}"/></td>
                                                <td class="align-middle">
                                                    <c:choose>
                                                        <c:when test="${cus.role}">
                                                            <span class="badge-role-admin">Admin</span>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span class="badge-role-customer">Customer</span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </td>
                                                <td class="align-middle text-right text-nowrap">
                                                    <a href="managerAcc?cusID=${cus.id}&keyword=${keyword}&roleFilter=${roleFilter}"
                                                       class="btn btn-outline-primary btn-sm">
                                                        <i class="fa-solid fa-pen-to-square"></i> Sửa
                                                    </a>
                                                    <c:if test="${sessionScope.account.id != cus.id}">
                                                        <form action="deletecus" method="post" class="d-inline"
                                                              onsubmit="return confirm('Bạn có chắc chắn muốn xóa tài khoản này?');">
                                                            <input type="hidden" name="cusID" value="${cus.id}">
                                                            <button type="submit" class="btn btn-outline-danger btn-sm">
                                                                <i class="fa-solid fa-trash"></i> Xóa
                                                            </button>
                                                        </form>
                                                    </c:if>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>

                    <!-- Right: Create / Update Form -->
                    <div class="col-lg-4">
                        <div class="panel-card">
                            <div class="d-flex justify-content-between align-items-center mb-3">
                                <h5 class="font-weight-bold mb-0">
                                    <c:choose>
                                        <c:when test="${updateCus != null}">
                                            <i class="fa-solid fa-user-pen text-primary mr-1"></i>Cập nhật tài khoản
                                        </c:when>
                                        <c:otherwise>
                                            <i class="fa-solid fa-user-plus text-success mr-1"></i>Thêm tài khoản mới
                                        </c:otherwise>
                                    </c:choose>
                                </h5>
                                <c:if test="${updateCus != null}">
                                    <a href="managerAcc" class="btn btn-sm btn-outline-secondary">+ Thêm mới</a>
                                </c:if>
                            </div>

                            <form action="managerAcc" method="post">
                                <input type="hidden" name="action" value="${updateCus != null ? 'update' : 'create'}">
                                <c:if test="${updateCus != null}">
                                    <input type="hidden" name="id" value="${updateCus.id}">
                                </c:if>

                                <div class="form-group">
                                    <label class="small font-weight-bold">Họ và tên</label>
                                    <input type="text" class="form-control" name="name" required
                                           placeholder="Nhập họ tên" value="<c:out value='${updateCus.fullName}'/>">
                                </div>

                                <div class="form-row">
                                    <div class="form-group col-md-6">
                                        <label class="small font-weight-bold">Email</label>
                                        <input type="email" class="form-control" name="email" required
                                               placeholder="Email" value="<c:out value='${updateCus.email}'/>">
                                    </div>
                                    <div class="form-group col-md-6">
                                        <label class="small font-weight-bold">Số điện thoại</label>
                                        <input type="text" class="form-control" name="phone" required
                                               placeholder="Số điện thoại" value="<c:out value='${updateCus.phoneNumber}'/>">
                                    </div>
                                </div>

                                <div class="form-group">
                                    <label class="small font-weight-bold">Địa chỉ</label>
                                    <input type="text" class="form-control" name="address" required
                                           placeholder="Địa chỉ" value="<c:out value='${updateCus.address}'/>">
                                </div>

                                <div class="form-row">
                                    <div class="form-group col-md-6">
                                        <label class="small font-weight-bold">Tên đăng nhập</label>
                                        <input type="text" class="form-control" name="user" required
                                               placeholder="Username" value="<c:out value='${updateCus.user}'/>">
                                    </div>
                                    <div class="form-group col-md-6">
                                        <label class="small font-weight-bold">Vai trò</label>
                                        <select name="role" class="form-control">
                                            <option value="0" ${updateCus != null && !updateCus.role ? 'selected' : ''}>Customer</option>
                                            <option value="1" ${updateCus != null && updateCus.role ? 'selected' : ''}>Admin</option>
                                        </select>
                                    </div>
                                </div>

                                <div class="form-group">
                                    <label class="small font-weight-bold">
                                        Mật khẩu
                                        <c:if test="${updateCus != null}">
                                            <span class="text-muted font-weight-normal">(để trống nếu giữ nguyên)</span>
                                        </c:if>
                                    </label>
                                    <input type="password" class="form-control" name="pass"
                                           ${updateCus == null ? 'required' : ''}
                                           placeholder="${updateCus != null ? 'Nhập mật khẩu mới nếu muốn đổi' : 'Nhập mật khẩu'}">
                                </div>

                                <button type="submit" class="btn ${updateCus != null ? 'btn-primary' : 'btn-success'} btn-block font-weight-bold">
                                    <c:choose>
                                        <c:when test="${updateCus != null}">Lưu thay đổi</c:when>
                                        <c:otherwise>Tạo tài khoản</c:otherwise>
                                    </c:choose>
                                </button>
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

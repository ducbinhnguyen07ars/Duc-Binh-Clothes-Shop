<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="utf-8" />
        <meta http-equiv="X-UA-Compatible" content="IE=edge" />
        <meta name="viewport" content="width=device-width, initial-scale=1, shrink-to-fit=no" />
        <title>Cập Nhật Sản Phẩm - ClothesShop</title>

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
            .preview-img-box {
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
            .preview-img-box img {
                width: 100%;
                height: 100%;
                object-fit: cover;
                display: block;
            }
        </style>
    </head>

    <body class="sub_page">
        <%@include file="navbar.jsp" %>

        <div class="product-page-wrapper">
            <div class="container">
                <div class="mb-3">
                    <a href="clothes?cp=1" class="btn btn-outline-secondary btn-sm">
                        <i class="fa-solid fa-arrow-left mr-1"></i>Quay lại danh sách sản phẩm
                    </a>
                </div>

                <div class="product-panel">
                    <div class="row">
                        <div class="col-lg-5 mb-4 mb-lg-0">
                            <div class="preview-img-box">
                                <img id="previewImage" src="${update.image}" alt="<c:out value='${update.name}'/>"
                                     onerror="this.onerror=null;this.src='images/shop-img.jpg';">
                            </div>
                            <p class="small text-muted text-center mt-2 mb-0">
                                Xem trước hình ảnh sản phẩm (tự động cập nhật khi đổi URL bên dưới)
                            </p>
                        </div>

                        <div class="col-lg-7">
                            <h3 class="font-weight-bold text-dark mb-1">Cập nhật sản phẩm</h3>
                            <p class="text-muted small mb-4">Mã sản phẩm: #${update.id}</p>

                            <form action="update" method="post" id="myForm">
                                <input type="hidden" name="id" value="${update.id}">

                                <div class="form-group">
                                    <label class="font-weight-bold small">Tên sản phẩm</label>
                                    <input type="text" name="name" class="form-control" required
                                           value="<c:out value='${update.name}'/>">
                                </div>

                                <div class="form-row">
                                    <div class="form-group col-md-6">
                                        <label class="font-weight-bold small">Giá bán (VNĐ)</label>
                                        <input type="text" name="price" class="form-control" id="myInput" required
                                               value="${update.price}">
                                    </div>
                                    <div class="form-group col-md-6">
                                        <label class="font-weight-bold small">Số lượng tồn kho</label>
                                        <input type="number" name="quantity" class="form-control" min="0" required
                                               value="${update.quantity}">
                                    </div>
                                </div>

                                <div class="form-row">
                                    <div class="form-group col-md-6">
                                        <label class="font-weight-bold small">Danh mục</label>
                                        <select name="cateID" class="form-control">
                                            <c:forEach items="${listCate}" var="o">
                                                <option value="${o.id}" ${o.id == update.categoryID ? 'selected' : ''}>
                                                    <c:out value="${o.name}"/>
                                                </option>
                                            </c:forEach>
                                        </select>
                                    </div>
                                    <div class="form-group col-md-6">
                                        <label class="font-weight-bold small">Trạng thái hiển thị</label>
                                        <select name="status" class="form-control">
                                            <option value="0" ${update.status == 0 ? 'selected' : ''}>Đang bán (Hiển thị)</option>
                                            <option value="1" ${update.status == 1 ? 'selected' : ''}>Đang ẩn</option>
                                        </select>
                                    </div>
                                </div>

                                <div class="form-group">
                                    <label class="font-weight-bold small">Đường dẫn hình ảnh (URL)</label>
                                    <input type="text" name="image" id="imageUrlInput" class="form-control" required
                                           value="<c:out value='${update.image}'/>">
                                </div>

                                <div class="form-group">
                                    <label class="font-weight-bold small">Mô tả chi tiết</label>
                                    <textarea name="des" class="form-control" rows="4"><c:out value="${update.description}"/></textarea>
                                </div>

                                <div class="d-flex justify-content-end mt-4">
                                    <a href="clothes?cp=1" class="btn btn-outline-secondary mr-2">Hủy</a>
                                    <button type="submit" class="btn btn-success px-4 font-weight-bold" id="mySubmit">
                                        <i class="fa-solid fa-floppy-disk mr-1"></i>Cập nhật sản phẩm
                                    </button>
                                </div>
                            </form>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <%@include file="footer.jsp" %>

        <script>
            const myForm = document.getElementById("myForm");
            const myInput = document.getElementById("myInput");
            const imageUrlInput = document.getElementById("imageUrlInput");
            const previewImage = document.getElementById("previewImage");

            imageUrlInput.addEventListener("input", function () {
                const url = this.value.trim();
                if (url.length > 0) {
                    previewImage.src = url;
                }
            });

            myForm.addEventListener("submit", function (event) {
                const inputValue = myInput.value.trim();
                if (!isValidDouble(inputValue) || parseFloat(inputValue) <= 0) {
                    alert("Vui lòng nhập giá bán hợp lệ (> 0)!");
                    event.preventDefault();
                }
            });

            function isValidDouble(value) {
                return !isNaN(parseFloat(value)) && isFinite(value);
            }
        </script>
        <script type="text/javascript" src="js/jquery-3.4.1.min.js"></script>
        <script type="text/javascript" src="js/bootstrap.js"></script>
        <script type="text/javascript" src="js/custom.js"></script>
    </body>
</html>

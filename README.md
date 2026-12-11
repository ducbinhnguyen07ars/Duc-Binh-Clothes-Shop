# 🛍️ Duc Binh Clothes Shop

Ứng dụng web thương mại điện tử bán quần áo trực tuyến xây dựng bằng **Java Servlet / JSP (Jakarta EE 10)** theo mô hình **MVC**, sử dụng **Microsoft SQL Server** và tích hợp cổng thanh toán trực tuyến **PayOS (VietQR)**.

---

## ✨ Tính năng chính

### 👤 Khách hàng
- **Trang chủ (`/home`)**: Hiển thị danh sách sản phẩm nổi bật và sản phẩm mới.
- **Cửa hàng & Tìm kiếm (`/clothes`, `/search`)**: Xem toàn bộ sản phẩm phân trang và tìm kiếm theo tên.
- **Chi tiết sản phẩm (`/detail`)**: Xem thông tin, mô tả, tồn kho, chọn số lượng để thêm vào giỏ hoặc mua ngay.
- **Giỏ hàng (`/cart`, `/process`)**: Quản lý sản phẩm trong giỏ và tính tổng tiền.
- **Thanh toán (`/checkout`)**:
  - **PayOS (VietQR)**: Tạo link thanh toán qua PayOS API v2, chuyển hướng sang trang quét QR của PayOS, tự động đối soát trạng thái khi quay về (`/payos-return`, `/payos-cancel`) và hỗ trợ nhận Webhook tự động (`/api/payos-webhook`). Tự động hoàn tồn kho nếu đơn bị hủy.
  - **COD**: Thanh toán tiền mặt khi nhận hàng.
- **Tài khoản & Đơn hàng**: Đăng ký (`/register`), đăng nhập/đăng xuất (`/login`, `/logout`), cập nhật thông tin cá nhân (`/changeProfile`), đổi mật khẩu (`/ChangePass`) và theo dõi lịch sử đơn hàng (`/orderhistory`).

### 🛠️ Quản trị viên (Admin)
*(Được bảo vệ bởi `FilterForCRUD`)*
- **Quản lý sản phẩm (`/add`, `/update`, `/delete`)**: Thêm, sửa giá/số lượng/danh mục và xóa sản phẩm.
- **Quản lý sản phẩm nổi bật (`/featured`)**: Chọn các sản phẩm hiển thị nổi bật trên trang chủ.
- **Quản lý tài khoản (`/managerAcc`, `/deletecus`)**: Xem và quản lý tài khoản người dùng.
- **Quản lý đơn hàng (`/manageorder`)**: Lọc đơn theo trạng thái (`Pending`, `Paid`, `Cancelled`), xác nhận thanh toán thủ công (cho COD) hoặc hủy đơn hoàn tồn kho.
- **Thống kê doanh số (`/sales`)**: Xem báo cáo doanh thu tổng quan, theo ngày, theo danh mục và theo sản phẩm.

---

## 🧰 Công nghệ sử dụng

- **Ngôn ngữ & Nền tảng:** Java 17, Jakarta EE 10 (Servlet, JSP, JSTL 2.0)
- **Web Server:** Apache Tomcat 10.1
- **Cơ sở dữ liệu:** Microsoft SQL Server (`sqljdbc42.jar`)
- **Thanh toán bên thứ 3:** PayOS API v2 (sử dụng `java.net.http.HttpClient` và `HMAC-SHA256` chuẩn JDK 17, không phụ thuộc thư viện JSON ngoài)
- **Build tool:** NetBeans Ant (`build.xml`)

---

## 📁 Cấu trúc thư mục

```text
Duc_Binh_Shop/
├── lib/                               # Các file JAR (JSTL 2.0, JAXB, SQLJDBC)
├── nbproject/                         # Cấu hình project NetBeans
├── src/
│   ├── conf/MANIFEST.MF
│   └── java/
│       ├── controller/                # Các Servlet xử lý request (Home, Cart, Checkout, PayOS...)
│       ├── dal/                       # DBContext, DAO, SalesDAO
│       ├── filter/                    # FilterForCRUD phân quyền Admin
│       ├── model/                     # Các lớp Model (Products, Orders, Cart, Customers...)
│       ├── service/                   # PayOSConfig, PayOSService, SimpleJson
│       └── payos.properties.example   # File cấu hình mẫu cho PayOS
├── web/
│   ├── META-INF/context.xml           # Context path (/Duc_Binh_Shop)
│   ├── WEB-INF/web.xml
│   ├── Views/                         # Các trang JSP
│   ├── css/, js/, images/             # Tài nguyên tĩnh
├── script.sql                         # Script tạo database & dữ liệu mẫu
└── build.xml
```

---

## 🚀 Hướng dẫn cài đặt & chạy dự án

### 1. Khởi tạo Database (SQL Server)
1. Mở **SQL Server Management Studio (SSMS)** và chạy toàn bộ file `script.sql` để tạo database `ClothesShop` cùng dữ liệu mẫu.
2. Kiểm tra thông tin kết nối trong `src/java/dal/DBContext.java` (`serverName`, `portNumber`, `dbName`, `userID`, `password`) cho phù hợp với máy của bạn.

### 2. Cấu hình PayOS
1. Tạo bản sao của file `src/java/payos.properties.example` thành `src/java/payos.properties`.
2. Điền thông tin **Kênh thanh toán (Kênh thu)** từ trang quản trị [my.payos.vn](https://my.payos.vn):
   ```properties
   payos.clientId=YOUR_PAYOS_CLIENT_ID
   payos.apiKey=YOUR_PAYOS_API_KEY
   payos.checksumKey=YOUR_PAYOS_CHECKSUM_KEY

   # Tùy chọn: ghi đè URL gốc cho returnUrl / cancelUrl (để trống để tự nhận diện theo request)
   payos.baseUrl=http://localhost:8080/Duc_Binh_Shop
   ```
   *(Hoặc có thể cấu hình qua các biến môi trường `PAYOS_CLIENT_ID`, `PAYOS_API_KEY`, `PAYOS_CHECKSUM_KEY`, `PAYOS_BASE_URL`).*

> **Lưu ý:** File `src/java/payos.properties` đã được thêm vào `.gitignore` để tránh lộ khóa bảo mật khi đẩy code lên GitHub.

### 3. Build và chạy trên NetBeans + Tomcat 10.1
1. Mở project `Duc_Binh_Shop` bằng **NetBeans** (khuyên dùng NetBeans 17+ với **JDK 17** và **Apache Tomcat 10.1**).
2. Chuột phải vào project → chọn **Clean and Build**.
3. Chọn **Run** và truy cập `http://localhost:8080/Duc_Binh_Shop`.

### 4. Cấu hình Webhook PayOS khi test local (tùy chọn)
- Khi test ở `localhost`, việc xác nhận thanh toán khi quay lại trang vẫn hoạt động bình thường nhờ `PayOSReturnServlet` gọi API kiểm tra trực tiếp với PayOS.
- Nếu muốn test **Webhook tự động** (cập nhật đơn ngay cả khi khách đóng tab trình duyệt), hãy chạy tunnel bằng **ngrok** hoặc **Cloudflare Tunnel** trỏ về cổng `8080`, rồi dán URL `https://<domain-tunnel>/Duc_Binh_Shop/api/payos-webhook` vào mục **Webhook URL** trên `my.payos.vn`.

---

## 🔑 Tài khoản mẫu (`script.sql`)

| Vai trò | Username | Password |
| :--- | :--- | :--- |
| **Admin** | `admin` | `123` |
| **Khách hàng** | `user1` | `123` |

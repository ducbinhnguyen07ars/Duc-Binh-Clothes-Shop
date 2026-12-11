/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dal;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.Cart;
import model.Categories;
import model.Customers;
import model.Item;
import model.OrderDetails;
import model.OrderHistory;
import model.OrderPaymentInfo;
import model.Pagination;
import model.Products;

/**
 *
 * @author Adim
 */
public class DAO extends DBContext {

    public static DAO INSTANCE = new DAO();
    private Connection con;
    private String status = "OK";
    private volatile boolean featuredColumnChecked = false;
    private volatile boolean orderColumnsChecked = false;

    public DAO() {
        try {
            con = new DBContext().getConnection();
        } catch (Exception e) {
            status = "Error at connection: " + e.getMessage();
            e.printStackTrace();
        }
    }

    /**
     * Ensures the shared connection is open and reconnects if it was null or closed.
     */
    private synchronized Connection getActiveConnection() throws SQLException {
        try {
            if (con == null || con.isClosed()) {
                con = new DBContext().getConnection();
                status = "OK";
            }
        } catch (Exception e) {
            status = "Error at connection: " + e.getMessage();
            throw new SQLException(e.getMessage(), e);
        }
        return con;
    }

    public static DAO getINSTANCE() {
        return INSTANCE;
    }

    public static void setINSTANCE(DAO INSTANCE) {
        DAO.INSTANCE = INSTANCE;
    }

    public Connection getCon() {
        return con;
    }

    public void setCon(Connection con) {
        this.con = con;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // Account
    public Customers checkAcc(String user, String password) {
        String sql = "SELECT [CustomerID]\n"
                + "      ,[FullName]\n"
                + "      ,[Email]\n"
                + "      ,[PhoneNumber]\n"
                + "      ,[Username]\n"
                + "      ,[Password]\n"
                + "      ,[Address]\n"
                + "      ,[Role]\n"
                + "  FROM [dbo].[Customers]\n"
                + "  WHERE Username = ? and Password = ? ";
        try {
            PreparedStatement ps = getActiveConnection().prepareStatement(sql);
            ps.setString(1, user);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Customers c = new Customers(
                        rs.getInt(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getString(4),
                        rs.getString(5),
                        rs.getString(6),
                        rs.getString(7),
                        rs.getBoolean(8)
                );
                return c;
            }
        } catch (SQLException e) {
            status = "Error at checkAcc " + e.getMessage();
        }
        return null;
    }

    // register
    public void register(Customers c) {
        String sql = "INSERT INTO [dbo].[Customers]\n"
                + "           ([FullName]\n"
                + "           ,[Email]\n"
                + "           ,[PhoneNumber]\n"
                + "           ,[Username]\n"
                + "           ,[Password]\n"
                + "           ,[Address]\n"
                + "           ,[Role])\n"
                + "     VALUES(?, ?, ?, ?, ?, ?, 0)";
        try {
            PreparedStatement ps = getActiveConnection().prepareStatement(sql);
            ps.setString(1, c.getFullName());
            ps.setString(2, c.getEmail());
            ps.setString(3, c.getPhoneNumber());
            ps.setString(4, c.getUser());
            ps.setString(5, c.getPass());
            ps.setString(6, c.getAddress());
            ps.executeUpdate();
        } catch (SQLException e) {
            status = "Error at register " + e.getMessage();
        }
    }

    public boolean existedAcc(String username) {
        String sql = "SELECT [CustomerID]\n"
                + "      ,[FullName]\n"
                + "      ,[Email]\n"
                + "      ,[PhoneNumber]\n"
                + "      ,[Username]\n"
                + "      ,[Password]\n"
                + "      ,[Address]\n"
                + "      ,[Role]\n"
                + "  FROM [dbo].[Customers] WHERE Username = ?";
        try {
            PreparedStatement ps = getActiveConnection().prepareStatement(sql);
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return true;
            }
        } catch (SQLException e) {
            status = "Error at existedAcc " + e.getMessage();
        }
        return false;
    }

    public List<Customers> sortByCustomer() {
        List<Customers> c = new ArrayList<>();
        String sql = "select * from Customers\n"
                + "order by role desc";
        try {
            PreparedStatement ps = getActiveConnection().prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                c.add(new Customers(
                        rs.getInt(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getString(4),
                        rs.getString(5),
                        rs.getString(6),
                        rs.getString(7),
                        rs.getBoolean(8)
                ));
            }
            return c;
        } catch (SQLException e) {
            status = "Error at sortByCustomer " + e.getMessage();
        }
        return c;
    }

    public boolean existedEmail(String email) {
        String sql = "SELECT [CustomerID]\n"
                + "      ,[FullName]\n"
                + "      ,[Email]\n"
                + "      ,[PhoneNumber]\n"
                + "      ,[Username]\n"
                + "      ,[Password]\n"
                + "      ,[Address]\n"
                + "      ,[Role]\n"
                + "  FROM [dbo].[Customers] WHERE Email = ?";
        try {
            PreparedStatement ps = getActiveConnection().prepareStatement(sql);
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return true;
            }
        } catch (SQLException e) {
            status = "Error at existedEmail " + e.getMessage();
        }
        return false;
    }

    public boolean existedPhoneNum(String phoneNum) {
        String sql = "SELECT [CustomerID]\n"
                + "      ,[FullName]\n"
                + "      ,[Email]\n"
                + "      ,[PhoneNumber]\n"
                + "      ,[Username]\n"
                + "      ,[Password]\n"
                + "      ,[Address]\n"
                + "      ,[Role]\n"
                + "  FROM [dbo].[Customers] WHERE PhoneNumber = ?";
        try {
            PreparedStatement ps = getActiveConnection().prepareStatement(sql);
            ps.setString(1, phoneNum);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return true;
            }
        } catch (SQLException e) {
            status = "Error at existedPhoneNum " + e.getMessage();
        }
        return false;
    }

    // List of -----
    public List<Products> manageProductsByAddmin() {
        List<Products> p = new ArrayList<>();
        String sql = "SELECT * FROM Products";
        try {
            PreparedStatement ps = getActiveConnection().prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                p.add(new Products(
                        rs.getInt(1),
                        rs.getInt(3),
                        rs.getInt(7),
                        rs.getString(2),
                        rs.getString(4),
                        rs.getString(6),
                        rs.getLong(5))
                );
            }
        } catch (SQLException e) {
            status = "Error at getAllProducts " + e.getMessage();
        }
        return p;
    }

    public List<Products> getAllProducts() {
        List<Products> p = new ArrayList<>();
        String sql = "SELECT * FROM Products where isContinue <> 1";
        try {
            PreparedStatement ps = getActiveConnection().prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                p.add(new Products(
                        rs.getInt(1),
                        rs.getInt(3),
                        rs.getInt(7),
                        rs.getString(2),
                        rs.getString(4),
                        rs.getString(6),
                        rs.getLong(5))
                );
            }
        } catch (SQLException e) {
            status = "Error at getAllProducts " + e.getMessage();
        }
        return p;
    }
    
    public List<Products> getTop3Products() {
        return getTopProducts(3);
    }

    public List<Products> getTopProducts(int limit) {
        List<Products> p = new ArrayList<>();
        String sql = "SELECT TOP (?) * FROM Products WHERE isContinue <> 1";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    p.add(new Products(
                            rs.getInt(1),
                            rs.getInt(3),
                            rs.getInt(7),
                            rs.getString(2),
                            rs.getString(4),
                            rs.getString(6),
                            rs.getLong(5)));
                }
            }
        } catch (SQLException e) {
            status = "Error at getTopProducts " + e.getMessage();
        }
        return p;
    }

    public Products getProductById(int id) {
        String sql = "SELECT ProductID, CategoryID, Quantity, ProductName, Description, Image, Price, "
                + "COALESCE(isContinue, 0) AS isContinue FROM Products WHERE ProductID = ?";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Products(
                            rs.getInt("ProductID"),
                            rs.getInt("CategoryID"),
                            rs.getInt("Quantity"),
                            rs.getString("ProductName"),
                            rs.getString("Description"),
                            rs.getString("Image"),
                            rs.getLong("Price"),
                            rs.getInt("isContinue"));
                }
            }
        } catch (SQLException e) {
            status = "Error at getProductById " + e.getMessage();
        }
        return null;
    }

    public List<Products> getProductByCategories(int cid) {
        List<Products> p = new ArrayList<>();
        String sql = "SELECT * FROM Products where CategoryID = ?";
        try {
            PreparedStatement ps = getActiveConnection().prepareStatement(sql);
            ps.setInt(1, cid);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                p.add(new Products(
                        rs.getInt(1),
                        rs.getInt(3),
                        rs.getInt(7),
                        rs.getString(2),
                        rs.getString(4),
                        rs.getString(6),
                        rs.getLong(5))
                );
            }
        } catch (SQLException e) {
            status = "Error at getProductByCategories " + e.getMessage();
        }
        return p;
    }

    public List<Categories> getAllCategories() {
        List<Categories> c = new ArrayList<>();
        String sql = "SELECT [CategoryID]\n"
                + "      ,[CategoryName]\n"
                + "  FROM [dbo].[Categories]";

        try {
            PreparedStatement ps = getActiveConnection().prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                c.add(new Categories(
                        rs.getInt(1),
                        rs.getString(2)
                ));
            }
        } catch (SQLException e) {
            status = "Error at getProductByCategories " + e.getMessage();
        }
        return c;
    }

    public List<Categories> getCategoryById(int id) {
        List<Categories> c = new ArrayList<>();
        String sql = "SELECT [CategoryID]\n"
                + "      ,[CategoryName]\n"
                + "  FROM [dbo].[Categories] where CategoryID = ? ";

        try {
            PreparedStatement ps = getActiveConnection().prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                c.add(new Categories(
                        rs.getInt(1),
                        rs.getString(2)
                ));
            }
        } catch (SQLException e) {
            status = "Error at getProductByCategories " + e.getMessage();
        }
        return c;
    }

    public List<Products> searchProduct(String key) {
        List<Products> p = new ArrayList<>();
        String sql = "SELECT * FROM Products WHERE [ProductName] LIKE '%" + key + "%'";
        try {
            PreparedStatement ps = getActiveConnection().prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                p.add(new Products(
                        rs.getInt(1),
                        rs.getInt(3),
                        rs.getInt(7),
                        rs.getString(2),
                        rs.getString(4),
                        rs.getString(6),
                        rs.getLong(5))
                );
            }
        } catch (SQLException e) {
            status = "Error at searchProduct " + e.getMessage();
        }
        return p;
    }

    public int addOrder(Customers c, Cart cart) {
        return addOrder(c, cart, "cash");
    }

    public int addOrder(Customers c, Cart cart, String paymentMethod) {
        ensureOrderPaymentColumns();
        LocalDate curDate = java.time.LocalDate.now();
        String date = curDate.toString();
        String method;
        if ("payos".equalsIgnoreCase(paymentMethod)) {
            method = "payos";
        } else if ("transfer".equalsIgnoreCase(paymentMethod)) {
            method = "transfer";
        } else {
            method = "cash";
        }
        int oid = -1;
        try {
            String sql = "INSERT INTO [dbo].[Orders]\n"
                    + "           ([CustomerID]\n"
                    + "           ,[date]\n"
                    + "           ,[totalmoney]\n"
                    + "           ,[PaymentMethod]\n"
                    + "           ,[PaymentStatus])\n"
                    + "     VALUES(?,?,?,?,?)";
            try (PreparedStatement ps = getActiveConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, c.getId());
                ps.setString(2, date);
                ps.setDouble(3, cart.getTotalMoney());
                ps.setString(4, method);
                ps.setString(5, "Pending");
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        oid = keys.getInt(1);
                    }
                }
            }

            if (oid <= 0) {
                String sql1 = "SELECT TOP 1 OrderID FROM Orders ORDER BY OrderID DESC";
                try (PreparedStatement ps1 = getActiveConnection().prepareStatement(sql1);
                        ResultSet rs = ps1.executeQuery()) {
                    if (rs.next()) {
                        oid = rs.getInt(1);
                    }
                }
            }

            if (oid > 0) {
                String sql2 = "INSERT INTO [dbo].[OrderDetails]\n"
                        + "           ([OrderID]\n"
                        + "           ,[ProductID]\n"
                        + "           ,[quantity]\n"
                        + "           ,[price])\n"
                        + "     VALUES(?,?,?,?)";
                String sql3 = "UPDATE Products SET quantity = quantity - ? WHERE ProductID = ?";
                for (Item i : cart.getItems()) {
                    try (PreparedStatement ps2 = getActiveConnection().prepareStatement(sql2)) {
                        ps2.setInt(1, oid);
                        ps2.setInt(2, i.getProduct().getId());
                        ps2.setInt(3, i.getQuantity());
                        ps2.setDouble(4, i.getPrice());
                        ps2.executeUpdate();
                    }

                    try (PreparedStatement ps3 = getActiveConnection().prepareStatement(sql3)) {
                        ps3.setInt(1, i.getQuantity());
                        ps3.setInt(2, i.getProduct().getId());
                        ps3.executeUpdate();
                    }
                }
            }
        } catch (SQLException e) {
            status = "Error at addOrder " + e.getMessage();
            return -1;
        }
        return oid;
    }

    // update - insert - detele
    public void updateProduct(int id, long price, int quantity, int cateID, int statusProduct) {
        String sql = "UPDATE [dbo].[Products]\n"
                + "   SET [Price] = ? ,[Quantity] = ?, [CategoryID] = ?, [isContinue] = ?"
                + " WHERE ProductID = ?";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setLong(1, price);
            ps.setInt(2, quantity);
            ps.setInt(3, cateID);
            ps.setInt(4, statusProduct);
            ps.setInt(5, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            status = "Error at updateProduct " + e.getMessage();
        }
    }

    public void updateProduct(int id, String name, String description, String image,
            long price, int quantity, int cateID, int statusProduct) {
        String sql = "UPDATE [dbo].[Products] "
                + "SET [ProductName] = ?, [Description] = ?, [Image] = ?, "
                + "[Price] = ?, [Quantity] = ?, [CategoryID] = ?, [isContinue] = ? "
                + "WHERE ProductID = ?";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, description);
            ps.setString(3, image);
            ps.setLong(4, price);
            ps.setInt(5, quantity);
            ps.setInt(6, cateID);
            ps.setInt(7, statusProduct);
            ps.setInt(8, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            status = "Error at updateProduct " + e.getMessage();
        }
    }

    public void deleteProduct(int id) {
        String deleteOrderDetailsSql = "DELETE FROM [dbo].[OrderDetails] WHERE ProductID = ?";
        String deleteOrdersSql = "DELETE FROM [dbo].[Orders] WHERE OrderID IN (SELECT OrderID FROM [dbo].[OrderDetails] WHERE ProductID = ?)";
        String deleteProductSql = "DELETE FROM [dbo].[Products] WHERE ProductID = ?";

        try {
            PreparedStatement psOrderDetails = getActiveConnection().prepareStatement(deleteOrderDetailsSql);
            psOrderDetails.setInt(1, id);
            psOrderDetails.executeUpdate();

            PreparedStatement psOrders = getActiveConnection().prepareStatement(deleteOrdersSql);
            psOrders.setInt(1, id);
            psOrders.executeUpdate();

            PreparedStatement psProduct = getActiveConnection().prepareStatement(deleteProductSql);
            psProduct.setInt(1, id);
            psProduct.executeUpdate();

        } catch (SQLException e) {
            status = "Error at deleteProduct: " + e.getMessage();
        }
    }

    public void addNewProduct(String name, int cateID, String des, long price, String image, int quantity) {
        String sql = "INSERT INTO [dbo].[Products]\n"
                + "           ([ProductName]\n"
                + "           ,[CategoryID]\n"
                + "           ,[Description]\n"
                + "           ,[Price]\n"
                + "           ,[Image]\n"
                + "           ,[Quantity])\n"
                + "     VALUES(?,?,?,?,?,?)";
        try {
            PreparedStatement ps = getActiveConnection().prepareStatement(sql);
            ps.setString(1, name);
            ps.setInt(2, cateID);
            ps.setString(3, des);
            ps.setLong(4, price);
            ps.setString(5, image);
            ps.setInt(6, quantity);
            ps.execute();
        } catch (SQLException e) {
            status = "Error at addNewProduct " + e.getMessage();
        }
    }

    public void deleteCustomers(int id) {
        String sql = "DELETE FROM [dbo].[Customers]\n"
                + "      WHERE CustomerID = ?";
        try {
            PreparedStatement ps = getActiveConnection().prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            status = "Error at deleteCustomers " + e.getMessage();
        }
    }

    public Customers getCustomersById(int id) {
        String sql = "SELECT * FROM [dbo].[Customers]\n"
                + "      WHERE CustomerID = ?";
        try {
            PreparedStatement ps = getActiveConnection().prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                return new Customers(
                        rs.getInt(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getString(4),
                        rs.getString(5),
                        rs.getString(6),
                        rs.getString(7),
                        rs.getBoolean(8)
                );
            }
        } catch (SQLException e) {
            status = "Error at getCustomersById " + e.getMessage();
        }
        return null;
    }

    public void updateCustomer(int id, String name, String email, String phone, String address, String user, String pass) {
        String sql = "UPDATE [dbo].[Customers]\n"
                + "   SET [FullName] = ?\n"
                + "      ,[Email] = ?\n"
                + "      ,[PhoneNumber] = ?\n"
                + "      ,[Username] = ?\n"
                + "      ,[Password] = ?\n"
                + "      ,[Address] = ?\n"
                + " WHERE CustomerID = ?";
        try {
            PreparedStatement ps = getActiveConnection().prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setString(4, user);
            ps.setString(5, pass);
            ps.setString(6, address);
            ps.setInt(7, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            status = "Error at updateCustomer " + e.getMessage();
        }
    }

    public void updateProfile(Customers c) {
        String sql = "UPDATE [dbo].[Customers]\n"
                + "   SET [FullName] = ?\n"
                + "      ,[Email] = ?\n"
                + "      ,[PhoneNumber] = ?\n"
                + "      ,[Address] = ?\n"
                + " WHERE CustomerID = ?";
        try {
            PreparedStatement ps = getActiveConnection().prepareStatement(sql);
            ps.setString(1, c.getFullName());
            ps.setString(2, c.getEmail());
            ps.setString(3, c.getPhoneNumber());
            ps.setString(4, c.getAddress());
            ps.setInt(5, c.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            status = "Error at updateProfile " + e.getMessage();
        }
    }

    public void changePass(Customers c) {
        String sql = "UPDATE [dbo].[Customers]\n"
                + "   SET [Password] = ?\n"
                + "   WHERE [Username] = ?";
        try {
            PreparedStatement ps = getActiveConnection().prepareStatement(sql);
            ps.setString(1, c.getPass());
            ps.setString(2, c.getUser());
            ps.executeUpdate();
        } catch (SQLException e) {
            status = "Error at changePass " + e.getMessage();
        }
    }

    public List<Products> getProductsByPage(int currentPage, int pageLimit, List<Products> allProducts) {
        Pagination pagination = new Pagination(allProducts.size(), pageLimit, currentPage);
        List<Products> productsOnPage = new ArrayList<>();

        for (int i = pagination.getStartItem(); i <= pagination.getLastItem() && i < allProducts.size(); i++) {
            productsOnPage.add(allProducts.get(i));
        }

        return productsOnPage;
    }

    public List<OrderHistory> getOrderHistoryByCustomerId(int customerId) {
        ensureOrderPaymentColumns();
        List<OrderHistory> orderHistoryList = new ArrayList<>();
        String sql = "SELECT o.OrderID AS orderId,\n"
                + "       o.date AS orderDate,\n"
                + "       o.totalmoney AS orderTotal,\n"
                + "       COALESCE(o.PaymentMethod, N'cash') AS paymentMethod,\n"
                + "       COALESCE(o.PaymentStatus, N'Pending') AS paymentStatus,\n"
                + "       c.CustomerID AS customerId,\n"
                + "       c.FullName AS customerName,\n"
                + "       c.Email AS customerEmail,\n"
                + "       od.quantity AS itemQuantity,\n"
                + "       od.price AS itemPrice,\n"
                + "       p.ProductID AS productId,\n"
                + "       p.ProductName AS productName,\n"
                + "       p.description AS productDescription,\n"
                + "       p.image AS productImage\n"
                + "FROM Orders o\n"
                + "JOIN Customers c ON o.CustomerID = c.CustomerID\n"
                + "JOIN OrderDetails od ON o.OrderID = od.OrderID\n"
                + "JOIN Products p ON od.ProductID = p.ProductID\n"
                + "WHERE c.CustomerID = ?\n"
                + "ORDER BY o.OrderID DESC;";

        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int orderId = rs.getInt("orderId");
                    String orderDate = rs.getString("orderDate");
                    long orderTotal = rs.getLong("orderTotal");
                    String paymentMethod = rs.getString("paymentMethod");
                    String paymentStatus = rs.getString("paymentStatus");

                    int productId = rs.getInt("productId");
                    String productName = rs.getString("productName");
                    String productDescription = rs.getString("productDescription");
                    String productImage = rs.getString("productImage");
                    int itemQuantity = rs.getInt("itemQuantity");
                    long itemPrice = rs.getLong("itemPrice");

                    Products product = new Products(productId, 0, itemQuantity, productName, productDescription, productImage, itemPrice);
                    OrderDetails orderDetail = new OrderDetails(null, product, itemQuantity, itemPrice);

                    OrderHistory orderHistory = orderHistoryList.stream()
                            .filter(oh -> oh.getOrderId() == orderId)
                            .findFirst()
                            .orElse(null);

                    if (orderHistory == null) {
                        List<OrderDetails> orderDetailsList = new ArrayList<>();
                        orderDetailsList.add(orderDetail);

                        Customers customer = new Customers(customerId, "", "", "", "", "", "", true);

                        orderHistory = new OrderHistory(orderId, customer, orderDate, orderTotal, orderDetailsList);
                        orderHistory.setPaymentMethod(paymentMethod);
                        orderHistory.setPaymentStatus(paymentStatus);
                        orderHistoryList.add(orderHistory);
                    } else {
                        orderHistory.getOrderDetailsList().add(orderDetail);
                    }
                }
            }
            return orderHistoryList;
        } catch (SQLException e) {
            System.out.println("Error fetching order history: " + e.getMessage());
        }
        return orderHistoryList;
    }

    public List<OrderHistory> getOrderHistory() {
        ensureOrderPaymentColumns();
        List<OrderHistory> orderHistoryList = new ArrayList<>();
        String sql = "SELECT o.OrderID AS orderId,\n"
                + "       o.date AS orderDate,\n"
                + "       o.totalmoney AS orderTotal,\n"
                + "       COALESCE(o.PaymentMethod, N'cash') AS paymentMethod,\n"
                + "       COALESCE(o.PaymentStatus, N'Pending') AS paymentStatus,\n"
                + "       c.CustomerID AS customerId,\n"
                + "       c.FullName AS customerName,\n"
                + "       c.Email AS customerEmail,\n"
                + "       od.quantity AS itemQuantity,\n"
                + "       od.price AS itemPrice,\n"
                + "       p.ProductID AS productId,\n"
                + "       p.ProductName AS productName,\n"
                + "       p.description AS productDescription,\n"
                + "       p.image AS productImage\n"
                + "FROM Orders o\n"
                + "JOIN Customers c ON o.CustomerID = c.CustomerID\n"
                + "JOIN OrderDetails od ON o.OrderID = od.OrderID\n"
                + "JOIN Products p ON od.ProductID = p.ProductID\n"
                + "ORDER BY o.OrderID DESC;";

        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int orderId = rs.getInt("orderId");
                String orderDate = rs.getString("orderDate");
                long orderTotal = rs.getLong("orderTotal");
                String paymentMethod = rs.getString("paymentMethod");
                String paymentStatus = rs.getString("paymentStatus");

                int customerId = rs.getInt("customerId");
                String customerName = rs.getString("customerName");

                int productId = rs.getInt("productId");
                String productName = rs.getString("productName");
                String productDescription = rs.getString("productDescription");
                String productImage = rs.getString("productImage");
                int itemQuantity = rs.getInt("itemQuantity");
                long itemPrice = rs.getLong("itemPrice");

                Products product = new Products(productId, 0, itemQuantity, productName, productDescription, productImage, itemPrice);
                OrderDetails orderDetail = new OrderDetails(null, product, itemQuantity, itemPrice);

                OrderHistory orderHistory = orderHistoryList.stream()
                        .filter(oh -> oh.getOrderId() == orderId)
                        .findFirst()
                        .orElse(null);

                if (orderHistory == null) {
                    List<OrderDetails> orderDetailsList = new ArrayList<>();
                    orderDetailsList.add(orderDetail);

                    Customers customer = new Customers(customerId, customerName, "", "", "", "", "", true);

                    orderHistory = new OrderHistory(orderId, customer, orderDate, orderTotal, orderDetailsList);
                    orderHistory.setPaymentMethod(paymentMethod);
                    orderHistory.setPaymentStatus(paymentStatus);
                    orderHistoryList.add(orderHistory);
                } else {
                    orderHistory.getOrderDetailsList().add(orderDetail);
                }
            }
            return orderHistoryList;
        } catch (SQLException e) {
            System.out.println("Error fetching order history: " + e.getMessage());
        }
        return orderHistoryList;
    }

    // Account management helpers for Admin
    public List<Customers> searchCustomers(String keyword, String roleFilter) {
        List<Customers> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT [CustomerID], [FullName], [Email], [PhoneNumber], [Username], [Password], [Address], [Role] "
                + "FROM [dbo].[Customers] WHERE 1=1 ");
        String kw = keyword == null ? "" : keyword.trim();
        if (!kw.isEmpty()) {
            sql.append("AND ([FullName] LIKE ? OR [Username] LIKE ? OR [Email] LIKE ? OR [PhoneNumber] LIKE ?) ");
        }
        if ("admin".equalsIgnoreCase(roleFilter)) {
            sql.append("AND [Role] = 1 ");
        } else if ("customer".equalsIgnoreCase(roleFilter)) {
            sql.append("AND [Role] = 0 ");
        }
        sql.append("ORDER BY [Role] DESC, [CustomerID] ASC");

        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql.toString())) {
            int idx = 1;
            if (!kw.isEmpty()) {
                String pattern = "%" + kw + "%";
                ps.setString(idx++, pattern);
                ps.setString(idx++, pattern);
                ps.setString(idx++, pattern);
                ps.setString(idx++, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Customers(
                            rs.getInt(1),
                            rs.getString(2),
                            rs.getString(3),
                            rs.getString(4),
                            rs.getString(5),
                            rs.getString(6),
                            rs.getString(7),
                            rs.getBoolean(8)));
                }
            }
        } catch (SQLException e) {
            status = "Error at searchCustomers " + e.getMessage();
        }
        return list;
    }

    public boolean addCustomerByAdmin(Customers c) {
        String sql = "INSERT INTO [dbo].[Customers] "
                + "([FullName], [Email], [PhoneNumber], [Username], [Password], [Address], [Role]) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setString(1, c.getFullName());
            ps.setString(2, c.getEmail());
            ps.setString(3, c.getPhoneNumber());
            ps.setString(4, c.getUser());
            ps.setString(5, c.getPass());
            ps.setString(6, c.getAddress());
            ps.setBoolean(7, c.isRole());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            status = "Error at addCustomerByAdmin " + e.getMessage();
            return false;
        }
    }

    public boolean updateCustomerByAdmin(int id, String name, String email, String phone,
            String address, String user, String pass, boolean role) {
        boolean updatePass = pass != null && !pass.trim().isEmpty();
        String sql = updatePass
                ? "UPDATE [dbo].[Customers] SET [FullName] = ?, [Email] = ?, [PhoneNumber] = ?, "
                  + "[Username] = ?, [Password] = ?, [Address] = ?, [Role] = ? WHERE CustomerID = ?"
                : "UPDATE [dbo].[Customers] SET [FullName] = ?, [Email] = ?, [PhoneNumber] = ?, "
                  + "[Username] = ?, [Address] = ?, [Role] = ? WHERE CustomerID = ?";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setString(4, user);
            if (updatePass) {
                ps.setString(5, pass.trim());
                ps.setString(6, address);
                ps.setBoolean(7, role);
                ps.setInt(8, id);
            } else {
                ps.setString(5, address);
                ps.setBoolean(6, role);
                ps.setInt(7, id);
            }
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            status = "Error at updateCustomerByAdmin " + e.getMessage();
            return false;
        }
    }

    private boolean existsColumnExcludeId(String columnName, String value, int excludeId) {
        String sql = "SELECT TOP 1 1 FROM [dbo].[Customers] WHERE [" + columnName + "] = ? AND CustomerID <> ?";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setString(1, value);
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            status = "Error at existsColumnExcludeId " + e.getMessage();
        }
        return false;
    }

    public boolean existedAccExcludeId(String username, int excludeId) {
        return existsColumnExcludeId("Username", username, excludeId);
    }

    public boolean existedEmailExcludeId(String email, int excludeId) {
        return existsColumnExcludeId("Email", email, excludeId);
    }

    public boolean existedPhoneExcludeId(String phone, int excludeId) {
        return existsColumnExcludeId("PhoneNumber", phone, excludeId);
    }

    public boolean hasOrders(int customerId) {
        String sql = "SELECT TOP 1 1 FROM [dbo].[Orders] WHERE CustomerID = ?";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            status = "Error at hasOrders " + e.getMessage();
        }
        return false;
    }

    public boolean deleteCustomerSafe(int id) {
        String sql = "DELETE FROM [dbo].[Customers] WHERE CustomerID = ?";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            status = "Error at deleteCustomerSafe " + e.getMessage();
            return false;
        }
    }

    // Featured products management
    private void ensureFeaturedColumn() {
        if (featuredColumnChecked) {
            return;
        }
        String checkSql = "SELECT COL_LENGTH('dbo.Products', 'isFeatured')";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(checkSql);
                ResultSet rs = ps.executeQuery()) {
            if (rs.next() && rs.getObject(1) == null) {
                String alterSql = "ALTER TABLE [dbo].[Products] ADD [isFeatured] [bit] NOT NULL DEFAULT 0";
                try (Statement st = getActiveConnection().createStatement()) {
                    st.execute(alterSql);
                }
            }
            featuredColumnChecked = true;
        } catch (SQLException e) {
            status = "Error at ensureFeaturedColumn " + e.getMessage();
        }
    }

    public List<Products> getFeaturedProducts() {
        ensureFeaturedColumn();
        List<Products> list = new ArrayList<>();
        String sql = "SELECT ProductID, CategoryID, Quantity, ProductName, Description, Image, Price, "
                + "COALESCE(isContinue, 0) AS isContinue, COALESCE(isFeatured, 0) AS isFeatured "
                + "FROM [dbo].[Products] "
                + "WHERE (isContinue IS NULL OR isContinue <> 1) AND isFeatured = 1 "
                + "ORDER BY ProductID ASC";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Products prod = new Products(
                        rs.getInt("ProductID"),
                        rs.getInt("CategoryID"),
                        rs.getInt("Quantity"),
                        rs.getString("ProductName"),
                        rs.getString("Description"),
                        rs.getString("Image"),
                        rs.getLong("Price"),
                        rs.getInt("isContinue"));
                prod.setFeatured(rs.getBoolean("isFeatured"));
                list.add(prod);
            }
        } catch (SQLException e) {
            status = "Error at getFeaturedProducts " + e.getMessage();
        }
        return list;
    }

    public List<Products> getAllProductsWithFeatured() {
        ensureFeaturedColumn();
        List<Products> list = new ArrayList<>();
        String sql = "SELECT ProductID, CategoryID, Quantity, ProductName, Description, Image, Price, "
                + "COALESCE(isContinue, 0) AS isContinue, COALESCE(isFeatured, 0) AS isFeatured "
                + "FROM [dbo].[Products] "
                + "ORDER BY isFeatured DESC, ProductID ASC";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Products prod = new Products(
                        rs.getInt("ProductID"),
                        rs.getInt("CategoryID"),
                        rs.getInt("Quantity"),
                        rs.getString("ProductName"),
                        rs.getString("Description"),
                        rs.getString("Image"),
                        rs.getLong("Price"),
                        rs.getInt("isContinue"));
                prod.setFeatured(rs.getBoolean("isFeatured"));
                list.add(prod);
            }
        } catch (SQLException e) {
            status = "Error at getAllProductsWithFeatured " + e.getMessage();
        }
        return list;
    }

    public synchronized boolean updateFeaturedProducts(List<Integer> featuredIds) {
        ensureFeaturedColumn();
        Connection conn = null;
        try {
            conn = getActiveConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement resetPs = conn.prepareStatement("UPDATE [dbo].[Products] SET isFeatured = 0")) {
                resetPs.executeUpdate();
            }

            if (featuredIds != null && !featuredIds.isEmpty()) {
                try (PreparedStatement setPs = conn.prepareStatement(
                        "UPDATE [dbo].[Products] SET isFeatured = 1 WHERE ProductID = ?")) {
                    for (Integer pid : featuredIds) {
                        if (pid != null) {
                            setPs.setInt(1, pid);
                            setPs.addBatch();
                        }
                    }
                    setPs.executeBatch();
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            status = "Error at updateFeaturedProducts " + e.getMessage();
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
            }
        }
    }

    // Order payment confirmation management (Admin & Gateway)
    private void ensureOrderPaymentColumns() {
        if (orderColumnsChecked) {
            return;
        }
        String checkSql = "SELECT COL_LENGTH('dbo.Orders', 'PaymentMethod'), COL_LENGTH('dbo.Orders', 'PaymentStatus'), COL_LENGTH('dbo.Orders', 'PayOSOrderCode')";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(checkSql);
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                if (rs.getObject(1) == null) {
                    try (Statement st = getActiveConnection().createStatement()) {
                        st.execute("ALTER TABLE [dbo].[Orders] ADD [PaymentMethod] [nvarchar](50) NOT NULL DEFAULT N'cash'");
                    }
                }
                if (rs.getObject(2) == null) {
                    try (Statement st = getActiveConnection().createStatement()) {
                        st.execute("ALTER TABLE [dbo].[Orders] ADD [PaymentStatus] [nvarchar](50) NOT NULL DEFAULT N'Pending'");
                    }
                }
                if (rs.getObject(3) == null) {
                    try (Statement st = getActiveConnection().createStatement()) {
                        st.execute("ALTER TABLE [dbo].[Orders] ADD [PayOSOrderCode] [bigint] NULL");
                    }
                }
            }
            orderColumnsChecked = true;
        } catch (SQLException e) {
            status = "Error at ensureOrderPaymentColumns " + e.getMessage();
        }
    }

    public boolean savePayOSOrderCode(int orderId, long payosOrderCode) {
        ensureOrderPaymentColumns();
        String sql = "UPDATE [dbo].[Orders] SET [PayOSOrderCode] = ? WHERE [OrderID] = ?";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setLong(1, payosOrderCode);
            ps.setInt(2, orderId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            status = "Error at savePayOSOrderCode " + e.getMessage();
            return false;
        }
    }

    public OrderPaymentInfo getOrderPaymentInfoByPayOSCode(long payosOrderCode) {
        ensureOrderPaymentColumns();
        String sql = "SELECT OrderID, CustomerID, totalmoney, COALESCE(PaymentMethod, N'cash') AS PaymentMethod, "
                + "COALESCE(PaymentStatus, N'Pending') AS PaymentStatus, PayOSOrderCode "
                + "FROM [dbo].[Orders] WHERE [PayOSOrderCode] = ?";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setLong(1, payosOrderCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    long codeVal = rs.getLong("PayOSOrderCode");
                    Long codeObj = rs.wasNull() ? null : codeVal;
                    return new OrderPaymentInfo(
                            rs.getInt("OrderID"),
                            rs.getInt("CustomerID"),
                            rs.getLong("totalmoney"),
                            rs.getString("PaymentMethod"),
                            rs.getString("PaymentStatus"),
                            codeObj
                    );
                }
            }
        } catch (SQLException e) {
            status = "Error at getOrderPaymentInfoByPayOSCode " + e.getMessage();
        }
        return null;
    }

    public OrderPaymentInfo getOrderPaymentInfoById(int orderId) {
        ensureOrderPaymentColumns();
        String sql = "SELECT OrderID, CustomerID, totalmoney, COALESCE(PaymentMethod, N'cash') AS PaymentMethod, "
                + "COALESCE(PaymentStatus, N'Pending') AS PaymentStatus, PayOSOrderCode "
                + "FROM [dbo].[Orders] WHERE [OrderID] = ?";
        try (PreparedStatement ps = getActiveConnection().prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    long codeVal = rs.getLong("PayOSOrderCode");
                    Long codeObj = rs.wasNull() ? null : codeVal;
                    return new OrderPaymentInfo(
                            rs.getInt("OrderID"),
                            rs.getInt("CustomerID"),
                            rs.getLong("totalmoney"),
                            rs.getString("PaymentMethod"),
                            rs.getString("PaymentStatus"),
                            codeObj
                    );
                }
            }
        } catch (SQLException e) {
            status = "Error at getOrderPaymentInfoById " + e.getMessage();
        }
        return null;
    }

    public synchronized boolean updateOrderPaymentStatus(int orderId, String newStatus) {
        ensureOrderPaymentColumns();
        if (!"Paid".equals(newStatus) && !"Cancelled".equals(newStatus) && !"Pending".equals(newStatus)) {
            return false;
        }
        Connection conn = null;
        try {
            conn = getActiveConnection();
            conn.setAutoCommit(false);

            String currentStatus = null;
            try (PreparedStatement checkPs = conn.prepareStatement(
                    "SELECT COALESCE(PaymentStatus, N'Pending') FROM [dbo].[Orders] WHERE OrderID = ?")) {
                checkPs.setInt(1, orderId);
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (rs.next()) {
                        currentStatus = rs.getString(1);
                    } else {
                        conn.rollback();
                        return false;
                    }
                }
            }

            try (PreparedStatement updPs = conn.prepareStatement(
                    "UPDATE [dbo].[Orders] SET [PaymentStatus] = ? WHERE OrderID = ?")) {
                updPs.setString(1, newStatus);
                updPs.setInt(2, orderId);
                updPs.executeUpdate();
            }

            // Restore stock if cancelling a non-cancelled order
            if ("Cancelled".equals(newStatus) && !"Cancelled".equalsIgnoreCase(currentStatus)) {
                String itemsSql = "SELECT ProductID, quantity FROM [dbo].[OrderDetails] WHERE OrderID = ?";
                try (PreparedStatement itemsPs = conn.prepareStatement(itemsSql)) {
                    itemsPs.setInt(1, orderId);
                    try (ResultSet rs = itemsPs.executeQuery();
                            PreparedStatement restockPs = conn.prepareStatement(
                                    "UPDATE [dbo].[Products] SET Quantity = Quantity + ? WHERE ProductID = ?")) {
                        while (rs.next()) {
                            restockPs.setInt(1, rs.getInt("quantity"));
                            restockPs.setInt(2, rs.getInt("ProductID"));
                            restockPs.addBatch();
                        }
                        restockPs.executeBatch();
                    }
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            status = "Error at updateOrderPaymentStatus " + e.getMessage();
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
            }
        }
    }

}

package dal;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.CategorySales;
import model.DailySales;
import model.ProductSales;
import model.SalesSummary;

/**
 * Data access object for sales reporting and analytics.
 */
public class SalesDAO extends DBContext {

    private void setDateParam(PreparedStatement ps, int index, String dateStr) throws Exception {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            ps.setNull(index, Types.DATE);
        } else {
            ps.setDate(index, Date.valueOf(dateStr.trim()));
        }
    }

    /**
     * Fetches summary KPIs across orders and order details for the optional date range.
     */
    public SalesSummary getSalesSummary(String fromDate, String toDate) {
        long totalRevenue = 0;
        int totalOrders = 0;
        int totalItemsSold = 0;

        String orderSql = "SELECT COUNT(*) AS totalOrders, "
                + "COALESCE(SUM(CAST(totalmoney AS BIGINT)), 0) AS totalRevenue "
                + "FROM [dbo].[Orders] "
                + "WHERE COALESCE(PaymentStatus, N'Paid') = N'Paid' "
                + "AND (? IS NULL OR [date] >= ?) AND (? IS NULL OR [date] <= ?)";

        String itemSql = "SELECT COALESCE(SUM(od.quantity), 0) AS totalItemsSold "
                + "FROM [dbo].[OrderDetails] od "
                + "JOIN [dbo].[Orders] o ON od.OrderID = o.OrderID "
                + "WHERE COALESCE(o.PaymentStatus, N'Paid') = N'Paid' "
                + "AND (? IS NULL OR o.[date] >= ?) AND (? IS NULL OR o.[date] <= ?)";

        try (Connection conn = getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(orderSql)) {
                setDateParam(ps, 1, fromDate);
                setDateParam(ps, 2, fromDate);
                setDateParam(ps, 3, toDate);
                setDateParam(ps, 4, toDate);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        totalOrders = rs.getInt("totalOrders");
                        totalRevenue = rs.getLong("totalRevenue");
                    }
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(itemSql)) {
                setDateParam(ps, 1, fromDate);
                setDateParam(ps, 2, fromDate);
                setDateParam(ps, 3, toDate);
                setDateParam(ps, 4, toDate);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        totalItemsSold = rs.getInt("totalItemsSold");
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        long avgOrderValue = totalOrders > 0 ? totalRevenue / totalOrders : 0;
        return new SalesSummary(totalRevenue, totalOrders, totalItemsSold, avgOrderValue);
    }

    /**
     * Fetches daily sales grouped by order date in ascending chronological order.
     */
    public List<DailySales> getDailySales(String fromDate, String toDate) {
        List<DailySales> list = new ArrayList<>();
        String sql = "SELECT CONVERT(varchar(10), o.[date], 23) AS orderDate, "
                + "COUNT(*) AS orderCount, "
                + "COALESCE(SUM(odAgg.itemsQty), 0) AS itemsSold, "
                + "COALESCE(SUM(CAST(o.totalmoney AS BIGINT)), 0) AS revenue "
                + "FROM [dbo].[Orders] o "
                + "LEFT JOIN ("
                + "    SELECT OrderID, SUM(quantity) AS itemsQty "
                + "    FROM [dbo].[OrderDetails] "
                + "    GROUP BY OrderID"
                + ") odAgg ON o.OrderID = odAgg.OrderID "
                + "WHERE COALESCE(o.PaymentStatus, N'Paid') = N'Paid' "
                + "AND (? IS NULL OR o.[date] >= ?) AND (? IS NULL OR o.[date] <= ?) "
                + "GROUP BY o.[date] "
                + "ORDER BY o.[date] ASC";

        try (Connection conn = getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            setDateParam(ps, 1, fromDate);
            setDateParam(ps, 2, fromDate);
            setDateParam(ps, 3, toDate);
            setDateParam(ps, 4, toDate);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new DailySales(
                            rs.getString("orderDate"),
                            rs.getInt("orderCount"),
                            rs.getInt("itemsSold"),
                            rs.getLong("revenue")));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Fetches aggregated sales grouped by product category.
     */
    public List<CategorySales> getCategorySales(String fromDate, String toDate) {
        List<CategorySales> list = new ArrayList<>();
        String sql = "SELECT c.CategoryID, LTRIM(RTRIM(c.CategoryName)) AS categoryName, "
                + "COALESCE(SUM(sales.qty), 0) AS quantitySold, "
                + "COALESCE(SUM(sales.lineTotal), 0) AS revenue "
                + "FROM [dbo].[Categories] c "
                + "LEFT JOIN [dbo].[Products] p ON c.CategoryID = p.CategoryID "
                + "LEFT JOIN ("
                + "    SELECT od.ProductID, od.quantity AS qty, "
                + "           CAST(od.quantity AS BIGINT) * CAST(od.price AS BIGINT) AS lineTotal "
                + "    FROM [dbo].[OrderDetails] od "
                + "    JOIN [dbo].[Orders] o ON od.OrderID = o.OrderID "
                + "    WHERE COALESCE(o.PaymentStatus, N'Paid') = N'Paid' "
                + "    AND (? IS NULL OR o.[date] >= ?) AND (? IS NULL OR o.[date] <= ?)"
                + ") sales ON p.ProductID = sales.ProductID "
                + "GROUP BY c.CategoryID, LTRIM(RTRIM(c.CategoryName)) "
                + "ORDER BY revenue DESC, c.CategoryID ASC";

        try (Connection conn = getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            setDateParam(ps, 1, fromDate);
            setDateParam(ps, 2, fromDate);
            setDateParam(ps, 3, toDate);
            setDateParam(ps, 4, toDate);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new CategorySales(
                            rs.getInt("CategoryID"),
                            rs.getString("categoryName"),
                            rs.getInt("quantitySold"),
                            rs.getLong("revenue")));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Fetches product-level sales ranked by revenue and quantity sold.
     */
    public List<ProductSales> getProductSales(String fromDate, String toDate) {
        List<ProductSales> list = new ArrayList<>();
        String sql = "SELECT p.ProductID, p.ProductName, "
                + "LTRIM(RTRIM(c.CategoryName)) AS categoryName, "
                + "p.Image, p.Quantity AS currentStock, "
                + "SUM(od.quantity) AS quantitySold, "
                + "SUM(CAST(od.quantity AS BIGINT) * CAST(od.price AS BIGINT)) AS revenue "
                + "FROM [dbo].[OrderDetails] od "
                + "JOIN [dbo].[Orders] o ON od.OrderID = o.OrderID "
                + "JOIN [dbo].[Products] p ON od.ProductID = p.ProductID "
                + "JOIN [dbo].[Categories] c ON p.CategoryID = c.CategoryID "
                + "WHERE COALESCE(o.PaymentStatus, N'Paid') = N'Paid' "
                + "AND (? IS NULL OR o.[date] >= ?) AND (? IS NULL OR o.[date] <= ?) "
                + "GROUP BY p.ProductID, p.ProductName, LTRIM(RTRIM(c.CategoryName)), p.Image, p.Quantity "
                + "ORDER BY revenue DESC, quantitySold DESC";

        try (Connection conn = getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            setDateParam(ps, 1, fromDate);
            setDateParam(ps, 2, fromDate);
            setDateParam(ps, 3, toDate);
            setDateParam(ps, 4, toDate);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new ProductSales(
                            rs.getInt("ProductID"),
                            rs.getString("ProductName"),
                            rs.getString("categoryName"),
                            rs.getString("Image"),
                            rs.getInt("quantitySold"),
                            rs.getLong("revenue"),
                            rs.getInt("currentStock")));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}

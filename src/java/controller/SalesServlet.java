package controller;

import dal.SalesDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import model.CategorySales;
import model.DailySales;
import model.ProductSales;
import model.SalesSummary;

/**
 * Handles sales analytics and date-range filtering for admins.
 */
@WebServlet(name = "SalesServlet", urlPatterns = {"/sales"})
public class SalesServlet extends HttpServlet {

    private String parseValidDate(String raw, List<String> errors, String label) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(raw.trim()).toString();
        } catch (DateTimeParseException e) {
            errors.add("Invalid " + label + " date format.");
            return null;
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String preset = request.getParameter("preset");
        String fromParam = request.getParameter("fromDate");
        String toParam = request.getParameter("toDate");

        List<String> errors = new java.util.ArrayList<>();
        String fromDate = null;
        String toDate = null;
        LocalDate today = LocalDate.now();

        if ("today".equalsIgnoreCase(preset)) {
            fromDate = today.toString();
            toDate = today.toString();
        } else if ("7days".equalsIgnoreCase(preset)) {
            fromDate = today.minusDays(6).toString();
            toDate = today.toString();
        } else if ("month".equalsIgnoreCase(preset)) {
            fromDate = today.withDayOfMonth(1).toString();
            toDate = today.toString();
        } else if ("year".equalsIgnoreCase(preset)) {
            fromDate = today.withDayOfYear(1).toString();
            toDate = today.toString();
        } else if ("all".equalsIgnoreCase(preset)) {
            fromDate = null;
            toDate = null;
        } else {
            preset = "";
            fromDate = parseValidDate(fromParam, errors, "from");
            toDate = parseValidDate(toParam, errors, "to");
        }

        if (fromDate != null && toDate != null && fromDate.compareTo(toDate) > 0) {
            String tmp = fromDate;
            fromDate = toDate;
            toDate = tmp;
        }

        SalesDAO salesDAO = new SalesDAO();
        SalesSummary summary = salesDAO.getSalesSummary(fromDate, toDate);
        List<DailySales> dailySales = salesDAO.getDailySales(fromDate, toDate);
        List<CategorySales> categorySales = salesDAO.getCategorySales(fromDate, toDate);
        List<ProductSales> productSales = salesDAO.getProductSales(fromDate, toDate);

        if (!errors.isEmpty()) {
            request.setAttribute("errorMsg", String.join(" ", errors));
        }
        request.setAttribute("summary", summary);
        request.setAttribute("dailySales", dailySales);
        request.setAttribute("categorySales", categorySales);
        request.setAttribute("productSales", productSales);
        request.setAttribute("fromDate", fromDate == null ? "" : fromDate);
        request.setAttribute("toDate", toDate == null ? "" : toDate);
        request.setAttribute("preset", preset);

        request.getRequestDispatcher("Views/manageSales.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}

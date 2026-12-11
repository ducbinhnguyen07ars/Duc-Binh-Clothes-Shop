package controller;

import dal.DAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import model.Products;

/**
 * Allows admins to select and save featured products displayed on the home page.
 */
@WebServlet(name = "ManageFeaturedServlet", urlPatterns = {"/featured"})
public class ManageFeaturedServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Products> products = DAO.INSTANCE.getAllProductsWithFeatured();
        request.setAttribute("products", products);
        request.getRequestDispatcher("Views/manageFeatured.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        String[] rawIds = request.getParameterValues("featuredIds");
        List<Integer> ids = new ArrayList<>();
        if (rawIds != null) {
            for (String raw : rawIds) {
                try {
                    ids.add(Integer.parseInt(raw.trim()));
                } catch (NumberFormatException ignored) {
                }
            }
        }

        boolean ok = DAO.INSTANCE.updateFeaturedProducts(ids);
        if (ok) {
            session.setAttribute("featuredSuccess",
                    "Đã cập nhật " + ids.size() + " sản phẩm nổi bật hiển thị trên trang chủ.");
        } else {
            session.setAttribute("featuredError",
                    "Không thể cập nhật sản phẩm nổi bật: " + DAO.INSTANCE.getStatus());
        }

        if ("home".equalsIgnoreCase(request.getParameter("redirect"))) {
            response.sendRedirect("home");
        } else {
            response.sendRedirect("featured");
        }
    }
}

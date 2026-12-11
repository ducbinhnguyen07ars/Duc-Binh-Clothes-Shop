/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

package controller;

import dal.DAO;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import model.Customers;
import model.Pagination;
import model.Products;

/**
 *
 * @author Admin
 */
@WebServlet(name="ClothesController", urlPatterns={"/clothes"})
public class ClothesController extends HttpServlet {
   @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        session.setAttribute("listC", DAO.INSTANCE.getAllCategories());
        Customers customer = (Customers) session.getAttribute("account");
        List<Products> p = null;
        if (customer != null && customer.isRole() == true) {
            p = DAO.INSTANCE.manageProductsByAddmin();
        } else  {
            p = DAO.INSTANCE.getAllProducts();
        }
        int pageLimit = 10;
        int cp = 1;
        String cpRaw = request.getParameter("cp");
        if (cpRaw != null && !cpRaw.trim().isEmpty()) {
            try {
                cp = Integer.parseInt(cpRaw.trim());
            } catch (NumberFormatException ignored) {
                cp = 1;
            }
        } else if (session.getAttribute("page") instanceof Pagination) {
            cp = ((Pagination) session.getAttribute("page")).getCurrentPage();
        }

        Pagination page = new Pagination(p.size(), pageLimit, Math.max(1, cp));
        if (page.getTotalPage() > 0 && page.getCurrentPage() > page.getTotalPage()) {
            page = new Pagination(p.size(), pageLimit, page.getTotalPage());
        }
        session.setAttribute("page", page);
        request.setAttribute("products", DAO.INSTANCE.getProductsByPage(page.getCurrentPage(), page.getPageLimit(), p));

        request.getRequestDispatcher("Views/clothes.jsp").forward(request, response);

    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        session.setAttribute("listC", DAO.INSTANCE.getAllCategories());
        doGet(request, response);
    }

}

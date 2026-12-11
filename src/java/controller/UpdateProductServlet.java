/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import dal.DAO;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import model.Categories;
import model.Products;

/**
 *
 * @author Admin
 */
public class UpdateProductServlet extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        try ( PrintWriter out = response.getWriter()) {
            /* TODO output your page here. You may use following sample code. */
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Servlet UpdateProductServlet</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet UpdateProductServlet at " + request.getContextPath() + "</h1>");
            out.println("</body>");
            out.println("</html>");
        }
    }

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /**
     * Handles the HTTP <code>GET</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pidRaw = request.getParameter("pid");
        if (pidRaw == null || pidRaw.trim().isEmpty()) {
            response.sendRedirect("clothes?cp=1");
            return;
        }
        try {
            int id = Integer.parseInt(pidRaw.trim());
            Products p = DAO.INSTANCE.getProductById(id);
            if (p == null) {
                response.sendRedirect("clothes?cp=1");
                return;
            }
            request.setAttribute("update", p);
            List<Categories> lcate = DAO.INSTANCE.getAllCategories();
            request.setAttribute("listCate", lcate);
            request.getRequestDispatcher("Views/update.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendRedirect("clothes?cp=1");
        }
    }

    /**
     * Handles the HTTP <code>POST</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String idRaw = request.getParameter("id");
        String name = request.getParameter("name");
        String des = request.getParameter("des");
        String image = request.getParameter("image");
        String priceRaw = request.getParameter("price");
        String quantityRaw = request.getParameter("quantity");
        String cateIDRaw = request.getParameter("cateID");
        String statusRaw = request.getParameter("status");
        try {
            int id = Integer.parseInt(idRaw);
            int quantity = Math.max(0, Integer.parseInt(quantityRaw));
            int cateID = Integer.parseInt(cateIDRaw);
            long price = Long.parseLong(priceRaw);
            int status = Integer.parseInt(statusRaw);

            Products existing = DAO.INSTANCE.getProductById(id);
            if (existing != null) {
                String finalName = (name == null || name.trim().isEmpty()) ? existing.getName() : name.trim();
                String finalDes = (des == null) ? existing.getDescription() : des.trim();
                String finalImage = (image == null || image.trim().isEmpty()) ? existing.getImage() : image.trim();
                DAO.INSTANCE.updateProduct(id, finalName, finalDes, finalImage, price, quantity, cateID, status);
            }
        } catch (NumberFormatException e) {
            System.out.println(e);
        }
        response.sendRedirect("clothes?cp=1");
    }

    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}

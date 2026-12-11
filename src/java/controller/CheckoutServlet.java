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
import jakarta.servlet.http.HttpSession;
import model.Cart;
import model.Customers;
import service.PayOSConfig;
import service.PayOSService;

/**
 *
 * @author Admin
 */
public class CheckoutServlet extends HttpServlet {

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
            out.println("<title>Servlet CheckoutServlet</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet CheckoutServlet at " + request.getContextPath() + "</h1>");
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
        processRequest(request, response);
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
        HttpSession session = request.getSession(true);

        Customers account = (Customers) session.getAttribute("account");
        Cart cart = (Cart) session.getAttribute("cart");

        // The customer must be logged in and the cart must contain products.
        if (account == null) {
            response.sendRedirect("login");
            return;
        }
        if (cart == null || cart.getItems() == null || cart.getItems().isEmpty()) {
            response.sendRedirect("cart");
            return;
        }

        String paymentMethod = request.getParameter("paymentMethod");
        boolean isPayOS = "payos".equalsIgnoreCase(paymentMethod) || "transfer".equalsIgnoreCase(paymentMethod);
        String normalizedMethod = isPayOS ? "payos" : "cash";

        long totalAmount = Math.round(cart.getTotalMoney());
        if (isPayOS && totalAmount < 2000L) {
            session.setAttribute("checkoutError", "Thanh toán qua PayOS yêu cầu giá trị đơn hàng tối thiểu 2.000đ.");
            response.sendRedirect("cart");
            return;
        }

        DAO.INSTANCE.setStatus("OK");
        int orderId = DAO.INSTANCE.addOrder(account, cart, normalizedMethod);

        // DAO.addOrder records SQL errors in its status field.
        if (orderId <= 0 || !"OK".equalsIgnoreCase(DAO.INSTANCE.getStatus())) {
            session.setAttribute("checkoutError",
                    "Không thể hoàn tất đơn hàng. Vui lòng thử lại. Chi tiết: " + DAO.INSTANCE.getStatus());
            response.sendRedirect("cart");
            return;
        }

        if (isPayOS) {
            long orderCode = (System.currentTimeMillis() / 1000L) * 1000L + (orderId % 1000L);
            if (!DAO.INSTANCE.savePayOSOrderCode(orderId, orderCode)) {
                DAO.INSTANCE.updateOrderPaymentStatus(orderId, "Cancelled");
                session.setAttribute("checkoutError", "Không thể lưu mã giao dịch PayOS cho đơn hàng.");
                response.sendRedirect("cart");
                return;
            }

            try {
                String baseUrl = buildBaseUrl(request);
                String returnUrl = baseUrl + "/payos-return";
                String cancelUrl = baseUrl + "/payos-cancel";
                PayOSService.PaymentLinkResult linkResult = PayOSService.createPaymentLink(
                        orderCode, totalAmount, "Thanh toan DH " + orderId, returnUrl, cancelUrl);

                session.setAttribute("lastOrderId", orderId);
                session.setAttribute("lastOrderTotal", (double) totalAmount);
                session.setAttribute("lastPaymentMethod", "payos");
                session.removeAttribute("cart");
                session.setAttribute("size", 0);

                response.sendRedirect(linkResult.getCheckoutUrl());
                return;
            } catch (Exception ex) {
                DAO.INSTANCE.updateOrderPaymentStatus(orderId, "Cancelled");
                session.setAttribute("checkoutError",
                        "Không thể kết nối cổng thanh toán PayOS: " + ex.getMessage());
                response.sendRedirect("cart");
                return;
            }
        }

        session.setAttribute("lastOrderId", orderId);
        session.setAttribute("lastPaymentMethod", "cash");
        session.setAttribute("lastOrderTotal", cart.getTotalMoney());
        session.setAttribute("lastOrderStatus", "Pending");
        session.setAttribute("paymentSuccess", true);
        session.removeAttribute("cart");
        session.setAttribute("size", 0);

        response.sendRedirect("Views/payment-success.jsp");
    }

    private String buildBaseUrl(HttpServletRequest request) {
        String configuredBaseUrl = PayOSConfig.getBaseUrl();
        if (configuredBaseUrl != null && !configuredBaseUrl.isEmpty()) {
            return configuredBaseUrl;
        }

        String forwardedProto = request.getHeader("X-Forwarded-Proto");
        String scheme = (forwardedProto != null && !forwardedProto.trim().isEmpty())
                ? forwardedProto.split(",")[0].trim()
                : request.getScheme();

        String forwardedHost = request.getHeader("X-Forwarded-Host");
        String hostPart;
        if (forwardedHost != null && !forwardedHost.trim().isEmpty()) {
            hostPart = forwardedHost.split(",")[0].trim();
        } else {
            int port = request.getServerPort();
            boolean defaultPort = ("http".equalsIgnoreCase(scheme) && port == 80)
                    || ("https".equalsIgnoreCase(scheme) && port == 443);
            hostPart = request.getServerName() + (defaultPort ? "" : ":" + port);
        }
        return scheme + "://" + hostPart + request.getContextPath();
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

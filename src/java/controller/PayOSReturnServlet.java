package controller;

import dal.DAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import model.OrderPaymentInfo;
import service.PayOSService;

/**
 * Handles browser redirect back from PayOS (both returnUrl and cancelUrl)
 * and verifies authoritative payment status server-to-server.
 */
@WebServlet(name = "PayOSReturnServlet", urlPatterns = {"/payos-return", "/payos-cancel"})
public class PayOSReturnServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String orderCodeRaw = request.getParameter("orderCode");
        if (orderCodeRaw == null || orderCodeRaw.trim().isEmpty()) {
            response.sendRedirect("orderhistory");
            return;
        }

        long orderCode;
        try {
            orderCode = Long.parseLong(orderCodeRaw.trim());
        } catch (NumberFormatException e) {
            response.sendRedirect("orderhistory");
            return;
        }

        OrderPaymentInfo order = DAO.INSTANCE.getOrderPaymentInfoByPayOSCode(orderCode);
        if (order == null) {
            response.sendRedirect("orderhistory");
            return;
        }

        String dbStatus = order.getPaymentStatus() == null ? "Pending" : order.getPaymentStatus();
        String finalStatus = dbStatus;

        String gatewayStatus = null;
        try {
            PayOSService.PaymentStatusResult ps = PayOSService.getPaymentStatus(orderCode);
            gatewayStatus = ps.getStatus();
        } catch (Exception ignored) {
            // Fall back to DB / URL intent if PayOS lookup temporarily fails.
        }

        boolean isCancelPath = "/payos-cancel".equals(request.getServletPath())
                || "true".equalsIgnoreCase(request.getParameter("cancel"));

        if ("PAID".equalsIgnoreCase(gatewayStatus)) {
            if ("Pending".equalsIgnoreCase(dbStatus)) {
                DAO.INSTANCE.updateOrderPaymentStatus(order.getOrderId(), "Paid");
            }
            finalStatus = "Paid";
        } else if (!"Paid".equalsIgnoreCase(dbStatus)
                && (isCancelPath
                || "CANCELLED".equalsIgnoreCase(gatewayStatus)
                || "EXPIRED".equalsIgnoreCase(gatewayStatus))) {
            if ("Pending".equalsIgnoreCase(dbStatus)) {
                DAO.INSTANCE.updateOrderPaymentStatus(order.getOrderId(), "Cancelled");
            }
            finalStatus = "Cancelled";
        }

        HttpSession session = request.getSession(true);
        session.setAttribute("lastOrderId", order.getOrderId());
        session.setAttribute("lastOrderTotal", (double) order.getTotalMoney());
        session.setAttribute("lastPaymentMethod", "payos");
        session.setAttribute("lastOrderStatus", finalStatus);
        session.setAttribute("paymentSuccess", true);

        response.sendRedirect("Views/payment-success.jsp");
    }
}

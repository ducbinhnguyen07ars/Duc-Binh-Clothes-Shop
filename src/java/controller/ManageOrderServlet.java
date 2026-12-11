package controller;

import dal.DAO;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;
import model.Customers;
import model.OrderHistory;

/**
 * Admin-only order management and payment confirmation controller.
 */
@WebServlet(name = "ManageOrderServlet", urlPatterns = {"/manageorder"})
public class ManageOrderServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String statusFilter = request.getParameter("status");
        if (statusFilter == null || statusFilter.trim().isEmpty()) {
            statusFilter = "all";
        } else {
            statusFilter = statusFilter.trim();
        }

        List<OrderHistory> allOrders = DAO.INSTANCE.getOrderHistory();
        int pendingCount = 0;
        int paidCount = 0;
        int cancelledCount = 0;
        List<OrderHistory> filtered = new ArrayList<>();

        for (OrderHistory oh : allOrders) {
            String st = oh.getPaymentStatus() == null ? "Pending" : oh.getPaymentStatus();
            if ("Paid".equalsIgnoreCase(st)) {
                paidCount++;
            } else if ("Cancelled".equalsIgnoreCase(st)) {
                cancelledCount++;
            } else {
                pendingCount++;
            }
            if ("all".equalsIgnoreCase(statusFilter) || st.equalsIgnoreCase(statusFilter)) {
                filtered.add(oh);
            }
        }

        request.setAttribute("list", filtered);
        request.setAttribute("statusFilter", statusFilter);
        request.setAttribute("totalOrders", allOrders.size());
        request.setAttribute("pendingCount", pendingCount);
        request.setAttribute("paidCount", paidCount);
        request.setAttribute("cancelledCount", cancelledCount);
        request.getRequestDispatcher("Views/manageorder.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Customers currentUser = (Customers) session.getAttribute("account");
        if (currentUser == null || !currentUser.isRole()) {
            request.setAttribute("ms", "Chỉ quản trị viên mới có quyền xác nhận thanh toán đơn hàng!");
            request.getRequestDispatcher("Views/errormanage.jsp").forward(request, response);
            return;
        }

        String orderIdRaw = request.getParameter("orderId");
        String action = request.getParameter("action");
        String statusFilter = request.getParameter("statusFilter");

        try {
            int orderId = Integer.parseInt(orderIdRaw);
            String targetStatus = null;
            if ("confirm".equalsIgnoreCase(action)) {
                targetStatus = "Paid";
            } else if ("cancel".equalsIgnoreCase(action)) {
                targetStatus = "Cancelled";
            }

            if (targetStatus != null && DAO.INSTANCE.updateOrderPaymentStatus(orderId, targetStatus)) {
                session.setAttribute("orderSuccess",
                        "Paid".equals(targetStatus)
                                ? "Đã xác nhận thanh toán cho đơn hàng #" + orderId + "."
                                : "Đã hủy đơn hàng #" + orderId + " và hoàn lại tồn kho.");
            } else {
                session.setAttribute("orderError", "Không thể cập nhật trạng thái đơn hàng #" + orderId + ".");
            }
        } catch (NumberFormatException e) {
            session.setAttribute("orderError", "Mã đơn hàng không hợp lệ.");
        }

        String redirectUrl = "manageorder";
        if (statusFilter != null && !statusFilter.trim().isEmpty() && !"all".equalsIgnoreCase(statusFilter)) {
            redirectUrl += "?status=" + statusFilter.trim();
        }
        response.sendRedirect(redirectUrl);
    }
}

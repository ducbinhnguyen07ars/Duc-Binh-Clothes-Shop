package controller;

import dal.DAO;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Customers;

/**
 * Safely deletes a customer account after verifying ownership and order history.
 */
public class DeleteCustomerServlet extends HttpServlet {

    private void handleDelete(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession();
        Customers currentAdmin = (Customers) session.getAttribute("account");
        String idRaw = request.getParameter("cusID");

        try {
            int id = Integer.parseInt(idRaw);
            if (currentAdmin != null && currentAdmin.getId() == id) {
                session.setAttribute("accError", "Bạn không thể xóa chính tài khoản đang đăng nhập.");
                response.sendRedirect("managerAcc");
                return;
            }
            if (DAO.INSTANCE.hasOrders(id)) {
                session.setAttribute("accError",
                        "Không thể xóa tài khoản này vì khách hàng đã có lịch sử đơn hàng trong hệ thống.");
                response.sendRedirect("managerAcc");
                return;
            }
            if (DAO.INSTANCE.deleteCustomerSafe(id)) {
                session.setAttribute("accSuccess", "Đã xóa tài khoản thành công.");
            } else {
                session.setAttribute("accError", "Không thể xóa tài khoản: " + DAO.INSTANCE.getStatus());
            }
        } catch (NumberFormatException e) {
            session.setAttribute("accError", "Mã tài khoản không hợp lệ.");
        }
        response.sendRedirect("managerAcc");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        handleDelete(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        handleDelete(request, response);
    }
}

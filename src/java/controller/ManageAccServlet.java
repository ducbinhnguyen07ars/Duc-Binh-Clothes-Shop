package controller;

import dal.DAO;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import model.Customers;

/**
 * Admin controller for searching, creating, and updating user accounts.
 */
public class ManageAccServlet extends HttpServlet {

    private String trimParam(HttpServletRequest request, String name) {
        String val = request.getParameter(name);
        return val == null ? "" : val.trim();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String keyword = trimParam(request, "keyword");
        String roleFilter = trimParam(request, "roleFilter");
        if (roleFilter.isEmpty()) {
            roleFilter = "all";
        }

        List<Customers> allAccounts = DAO.INSTANCE.sortByCustomer();
        int totalAdmins = 0;
        for (Customers item : allAccounts) {
            if (item.isRole()) {
                totalAdmins++;
            }
        }
        int totalAccounts = allAccounts.size();
        int totalCustomers = totalAccounts - totalAdmins;

        List<Customers> filtered = DAO.INSTANCE.searchCustomers(keyword, roleFilter);
        request.setAttribute("listCus", filtered);
        request.setAttribute("keyword", keyword);
        request.setAttribute("roleFilter", roleFilter);
        request.setAttribute("totalAccounts", totalAccounts);
        request.setAttribute("totalAdmins", totalAdmins);
        request.setAttribute("totalCustomers", totalCustomers);

        String idRaw = request.getParameter("cusID");
        if (idRaw != null && !idRaw.trim().isEmpty()) {
            try {
                int id = Integer.parseInt(idRaw.trim());
                Customers cus = DAO.INSTANCE.getCustomersById(id);
                if (cus != null) {
                    request.setAttribute("updateCus", cus);
                } else {
                    request.getSession().setAttribute("accError", "Không tìm thấy tài khoản cần sửa.");
                }
            } catch (NumberFormatException ignored) {
            }
        }
        request.getRequestDispatcher("Views/manageAcc.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Customers currentAdmin = (Customers) session.getAttribute("account");

        String action = trimParam(request, "action");
        if (action.isEmpty()) {
            action = "update";
        }

        String name = trimParam(request, "name");
        String email = trimParam(request, "email");
        String phone = trimParam(request, "phone");
        String address = trimParam(request, "address");
        String user = trimParam(request, "user");
        String pass = trimParam(request, "pass");
        boolean role = "1".equals(request.getParameter("role"));

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || address.isEmpty() || user.isEmpty()) {
            session.setAttribute("accError", "Vui lòng nhập đầy đủ họ tên, email, số điện thoại, địa chỉ và tên đăng nhập.");
            response.sendRedirect("managerAcc");
            return;
        }

        if ("create".equalsIgnoreCase(action)) {
            if (pass.isEmpty()) {
                session.setAttribute("accError", "Vui lòng nhập mật khẩu cho tài khoản mới.");
                response.sendRedirect("managerAcc");
                return;
            }
            if (DAO.INSTANCE.existedAcc(user)) {
                session.setAttribute("accError", "Tên đăng nhập đã tồn tại!");
                response.sendRedirect("managerAcc");
                return;
            }
            if (DAO.INSTANCE.existedEmail(email)) {
                session.setAttribute("accError", "Email đã được sử dụng!");
                response.sendRedirect("managerAcc");
                return;
            }
            if (DAO.INSTANCE.existedPhoneNum(phone)) {
                session.setAttribute("accError", "Số điện thoại đã được sử dụng!");
                response.sendRedirect("managerAcc");
                return;
            }

            Customers newAccount = new Customers(0, name, email, phone, user, pass, address, role);
            if (DAO.INSTANCE.addCustomerByAdmin(newAccount)) {
                session.setAttribute("accSuccess", "Đã tạo tài khoản \"" + user + "\" thành công.");
            } else {
                session.setAttribute("accError", "Không thể tạo tài khoản: " + DAO.INSTANCE.getStatus());
            }
            response.sendRedirect("managerAcc");
            return;
        }

        // Update existing account
        String idRaw = trimParam(request, "id");
        int id;
        try {
            id = Integer.parseInt(idRaw);
        } catch (NumberFormatException e) {
            session.setAttribute("accError", "Vui lòng chọn một tài khoản để cập nhật hoặc chuyển sang chế độ Thêm mới.");
            response.sendRedirect("managerAcc");
            return;
        }

        if (currentAdmin != null && currentAdmin.getId() == id && !role) {
            session.setAttribute("accError", "Bạn không thể tự hạ quyền quản trị của chính tài khoản đang đăng nhập.");
            response.sendRedirect("managerAcc?cusID=" + id);
            return;
        }

        if (DAO.INSTANCE.existedAccExcludeId(user, id)) {
            session.setAttribute("accError", "Tên đăng nhập đã thuộc về tài khoản khác!");
            response.sendRedirect("managerAcc?cusID=" + id);
            return;
        }
        if (DAO.INSTANCE.existedEmailExcludeId(email, id)) {
            session.setAttribute("accError", "Email đã thuộc về tài khoản khác!");
            response.sendRedirect("managerAcc?cusID=" + id);
            return;
        }
        if (DAO.INSTANCE.existedPhoneExcludeId(phone, id)) {
            session.setAttribute("accError", "Số điện thoại đã thuộc về tài khoản khác!");
            response.sendRedirect("managerAcc?cusID=" + id);
            return;
        }

        boolean ok = DAO.INSTANCE.updateCustomerByAdmin(id, name, email, phone, address, user, pass, role);
        if (ok) {
            if (currentAdmin != null && currentAdmin.getId() == id) {
                Customers refreshed = DAO.INSTANCE.getCustomersById(id);
                if (refreshed != null) {
                    session.setAttribute("account", refreshed);
                }
            }
            session.setAttribute("accSuccess", "Cập nhật tài khoản \"" + user + "\" thành công.");
        } else {
            session.setAttribute("accError", "Cập nhật thất bại: " + DAO.INSTANCE.getStatus());
        }
        response.sendRedirect("managerAcc");
    }
}

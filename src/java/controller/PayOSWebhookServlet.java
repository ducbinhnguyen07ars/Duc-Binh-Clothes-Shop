package controller;

import dal.DAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import model.OrderPaymentInfo;
import service.PayOSService;
import service.SimpleJson;

/**
 * Receives asynchronous payment webhook notifications from PayOS.
 */
@WebServlet(name = "PayOSWebhookServlet", urlPatterns = {"/api/payos-webhook"})
public class PayOSWebhookServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        try {
            String rawBody = new String(request.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            Map<String, Object> payload = SimpleJson.parseObject(rawBody);

            if (!PayOSService.verifyWebhookSignature(payload)) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write("{\"success\":false,\"message\":\"Invalid signature\"}");
                return;
            }

            Map<String, Object> data = SimpleJson.getObject(payload, "data");
            Long orderCode = SimpleJson.getLong(data, "orderCode");
            Long paidAmount = SimpleJson.getLong(data, "amount");
            String code = SimpleJson.getString(data, "code");

            if (orderCode == null) {
                response.setStatus(HttpServletResponse.SC_OK);
                response.getWriter().write("{\"success\":true,\"message\":\"Ignored missing orderCode\"}");
                return;
            }

            OrderPaymentInfo order = DAO.INSTANCE.getOrderPaymentInfoByPayOSCode(orderCode);
            if (order == null) {
                // Acknowledge PayOS dashboard webhook verification requests (e.g. orderCode=123).
                response.setStatus(HttpServletResponse.SC_OK);
                response.getWriter().write("{\"success\":true,\"message\":\"Webhook test acknowledged\"}");
                return;
            }

            if ("00".equals(code)
                    && "Pending".equalsIgnoreCase(order.getPaymentStatus())
                    && paidAmount != null
                    && paidAmount >= order.getTotalMoney()) {
                DAO.INSTANCE.updateOrderPaymentStatus(order.getOrderId(), "Paid");
            }

            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write("{\"success\":true}");
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"success\":false,\"message\":\"Invalid payload\"}");
        }
    }
}

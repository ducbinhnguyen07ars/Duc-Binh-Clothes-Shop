package model;

/**
 * Summary of an order's payment metadata for gateway verification and reconciliation.
 */
public class OrderPaymentInfo {

    private int orderId;
    private int customerId;
    private long totalMoney;
    private String paymentMethod;
    private String paymentStatus;
    private Long payosOrderCode;

    public OrderPaymentInfo() {
    }

    public OrderPaymentInfo(int orderId, int customerId, long totalMoney,
            String paymentMethod, String paymentStatus, Long payosOrderCode) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.totalMoney = totalMoney;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
        this.payosOrderCode = payosOrderCode;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public long getTotalMoney() {
        return totalMoney;
    }

    public void setTotalMoney(long totalMoney) {
        this.totalMoney = totalMoney;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public Long getPayosOrderCode() {
        return payosOrderCode;
    }

    public void setPayosOrderCode(Long payosOrderCode) {
        this.payosOrderCode = payosOrderCode;
    }
}

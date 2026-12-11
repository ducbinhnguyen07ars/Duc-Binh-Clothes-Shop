package model;

/**
 * Summary KPIs for sales reporting.
 */
public class SalesSummary {

    private long totalRevenue;
    private int totalOrders;
    private int totalItemsSold;
    private long averageOrderValue;

    public SalesSummary() {
    }

    public SalesSummary(long totalRevenue, int totalOrders, int totalItemsSold, long averageOrderValue) {
        this.totalRevenue = totalRevenue;
        this.totalOrders = totalOrders;
        this.totalItemsSold = totalItemsSold;
        this.averageOrderValue = averageOrderValue;
    }

    public long getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(long totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public int getTotalOrders() {
        return totalOrders;
    }

    public void setTotalOrders(int totalOrders) {
        this.totalOrders = totalOrders;
    }

    public int getTotalItemsSold() {
        return totalItemsSold;
    }

    public void setTotalItemsSold(int totalItemsSold) {
        this.totalItemsSold = totalItemsSold;
    }

    public long getAverageOrderValue() {
        return averageOrderValue;
    }

    public void setAverageOrderValue(long averageOrderValue) {
        this.averageOrderValue = averageOrderValue;
    }
}

package model;

/**
 * Daily aggregated sales metrics.
 */
public class DailySales {

    private String date;
    private int orderCount;
    private int itemsSold;
    private long revenue;

    public DailySales() {
    }

    public DailySales(String date, int orderCount, int itemsSold, long revenue) {
        this.date = date;
        this.orderCount = orderCount;
        this.itemsSold = itemsSold;
        this.revenue = revenue;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public int getOrderCount() {
        return orderCount;
    }

    public void setOrderCount(int orderCount) {
        this.orderCount = orderCount;
    }

    public int getItemsSold() {
        return itemsSold;
    }

    public void setItemsSold(int itemsSold) {
        this.itemsSold = itemsSold;
    }

    public long getRevenue() {
        return revenue;
    }

    public void setRevenue(long revenue) {
        this.revenue = revenue;
    }
}

package model;

/**
 * Aggregated sales metrics grouped by category.
 */
public class CategorySales {

    private int categoryId;
    private String categoryName;
    private int quantitySold;
    private long revenue;

    public CategorySales() {
    }

    public CategorySales(int categoryId, String categoryName, int quantitySold, long revenue) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.quantitySold = quantitySold;
        this.revenue = revenue;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public int getQuantitySold() {
        return quantitySold;
    }

    public void setQuantitySold(int quantitySold) {
        this.quantitySold = quantitySold;
    }

    public long getRevenue() {
        return revenue;
    }

    public void setRevenue(long revenue) {
        this.revenue = revenue;
    }
}

package model;

/**
 * Aggregated sales metrics grouped by product.
 */
public class ProductSales {

    private int productId;
    private String productName;
    private String categoryName;
    private String image;
    private int quantitySold;
    private long revenue;
    private int currentStock;

    public ProductSales() {
    }

    public ProductSales(int productId, String productName, String categoryName, String image,
            int quantitySold, long revenue, int currentStock) {
        this.productId = productId;
        this.productName = productName;
        this.categoryName = categoryName;
        this.image = image;
        this.quantitySold = quantitySold;
        this.revenue = revenue;
        this.currentStock = currentStock;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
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

    public int getCurrentStock() {
        return currentStock;
    }

    public void setCurrentStock(int currentStock) {
        this.currentStock = currentStock;
    }
}

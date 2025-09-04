package MTS;

public class Product {
    private int productId;          // Assigned by DB
    private final String productName;
    private final String productUrl;
    private final int companyId;    // Links product to company

    // Constructor before DB insert (productId unknown)
    public Product(String productName, String productUrl, int companyId) {
        this.productId = 0; // Will be set after DB insert
        this.productName = productName;
        this.productUrl = productUrl;
        this.companyId = companyId;
    }

    // Getter and Setter for productId
    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {  // Only field that can change
        this.productId = productId;
    }

    // Getters for immutable fields
    public String getProductName() {
        return productName;
    }

    public String getProductUrl() {
        return productUrl;
    }

    public int getCompanyId() {
        return companyId;
    }

   
}


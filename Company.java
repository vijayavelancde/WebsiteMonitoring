package MTS;

public class Company {
    private int companyId;          // Assigned by DB, non-final
    private final String companyName;
    private final int userId;       // Links company to user

    // Constructor before DB insert (companyId unknown yet)
    public Company(String companyName, int userId) {
        this.companyId = 0; // Will be set after DB insert
        this.companyName = companyName;
        this.userId = userId;
    }
    public Company(int companyId, String companyName, int userId) {
        this.companyId = companyId;
        this.companyName = companyName;
        this.userId = userId;
    }

    // Getter and Setter for companyId
    public int getCompanyId() {
        return companyId;
    }

    public void setCompanyId(int companyId) {  // Only this field can change
        this.companyId = companyId;
    }

    // Getters for immutable fields
    public String getCompanyName() {
        return companyName;
    }

    public int getUserId() {
        return userId;
    }

    
    
}


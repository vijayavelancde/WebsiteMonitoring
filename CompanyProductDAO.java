package MTS;


import java.sql.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import jakarta.mail.Authenticator;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.*;
import jakarta.mail.internet.*;


import java.net.HttpURLConnection;
import java.net.URL;
import java.sql.*;

public class CompanyProductDAO {
    private static final String URL = "jdbc:mysql://localhost:3306/websitecheck";
    private static final String USER = "root";
    private static final String PASS = "Nalevayajiv@1225";
    
    private static final String EMAIL_FROM = "vijaytest101.k@gmail.com";
	private static final String EMAIL_PASS = "dgygbkpushihfcpq";
    
    private static final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);


    // ------------------ COMPANY OPERATIONS ------------------

    // Insert company and return generated companyId
    public int insertCompany(Company company) {
        String sql = "INSERT INTO Company (company_name, user_id) VALUES (?, ?)";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, company.getCompanyName());
            ps.setInt(2, company.getUserId());

            int rows = ps.executeUpdate();
            if (rows == 0) throw new SQLException("Creating company failed, no rows affected.");

            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int companyId = generatedKeys.getInt(1);
                    company.setCompanyId(companyId);; // update object
                    return companyId;
                } else {
                    throw new SQLException("Creating company failed, no ID obtained.");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    // Fetch all companies of a user
    public List<Company> getCompaniesByUser(int userId) {
        List<Company> companies = new ArrayList<>();
        String sql = "SELECT * FROM Company WHERE user_id = ?";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                companies.add(new Company(
                        rs.getInt("company_id"),
                        rs.getString("company_name"),
                        rs.getInt("user_id")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return companies;
    }
    
    public String getCompanyNameByUserId(int userId) {
	    String companyName = null;
	    try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
	        String sql = "SELECT company_name FROM company WHERE user_id = ?";
	        PreparedStatement ps = conn.prepareStatement(sql);
	        ps.setInt(1, userId);
	        ResultSet rs = ps.executeQuery();

	        if (rs.next()) {
	            companyName = rs.getString("company_name");
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return companyName;
	}
    
    public int getUserIdByEmail(String email) {
		int userId = -1;
		String sql = "SELECT id FROM Userdata WHERE Email = ?";
		try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
				PreparedStatement ps = conn.prepareStatement(sql)) {

			ps.setString(1, email);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				userId = rs.getInt("id");
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}
		return userId;
	}

    // ------------------ PRODUCT OPERATIONS ------------------

   

    // Fetch all products of a company
    public List<Product> getProductsByCompany(int companyId) {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM Product WHERE company_id = ?";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, companyId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Product product = new Product(
                        rs.getString("Product_Name"),
                        rs.getString("Product_Url"),
                        rs.getInt("Company_Id")
                );
                product.setProductId(rs.getInt("Product_Id")); // set DB-generated ID
                products.add(product);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return products;
    }
    
    public  void startStatusScheduler() {
        scheduler.scheduleAtFixedRate(() -> {
            try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
                String fetchSQL = "SELECT Product_Id, Product_Url,Product_Name FROM Product";
                try (PreparedStatement stmt = conn.prepareStatement(fetchSQL);
                     ResultSet rs = stmt.executeQuery()) {

                    while (rs.next()) {
                        int productId = rs.getInt("Product_Id");
                        String productUrl = rs.getString("Product_Url");
                        String productname = rs.getString("Product_Name");
                        logProductStatus(conn, productId, productUrl,productname);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, 0, 2, TimeUnit.SECONDS); // Run every 2 minutes
    }
  
    private  void logProductStatus(Connection conn, int productId, String url,String productname) {
        try {
            String status;
            int responseCode;
            String email = "vijayavelan121@gmail.com";
            
            Serviceclass service = new Serviceclass();

            HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.connect();

            responseCode = connection.getResponseCode();
            status = (responseCode == 200) ? "UP" : "DOWN";

            String insertLogSQL = "INSERT INTO ProductStatusLog(Product_Id, Status, Response_Code) VALUES(?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(insertLogSQL)) {
                stmt.setInt(1, productId);
                stmt.setString(2, status);
                stmt.setInt(3, responseCode);
                stmt.executeUpdate();
                //System.out.println("Logged status for Product ID " + productId + ": " + status);
            }
            
            if ("DOWN".equals(status)) {
            	service.sendProductDownAlert(productId, productname, url, responseCode,email);
            }

        } catch (Exception e) {
            try {
                String insertLogSQL = "INSERT INTO ProductStatusLog(Product_Id, Status, Response_Code) VALUES(?, ?, ?)";
                try (PreparedStatement stmt = conn.prepareStatement(insertLogSQL)) {
                    stmt.setInt(1, productId);
                    stmt.setString(2, "DOWN");
                    stmt.setInt(3, -1);
                    stmt.executeUpdate();
                    //System.out.println("Failed to reach " + url + ". Logged as DOWN.");
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }


    public static void displayProductsByCompany(int companyId, String companyName) {
        String sql =
        		"SELECT p.product_name, p.product_url, l.status, l.checked_at " +
        			    "FROM Product p " +
        			    "LEFT JOIN ProductStatusLog l ON p.Product_Id = l.Product_Id " +
        			    "AND l.checked_at = (" +
        			    "    SELECT MAX(checked_at) " +
        			    "    FROM ProductStatusLog " +
        			    "    WHERE Product_Id = p.Product_Id" +
        			    ") " +
        			    "WHERE p.Company_Id = ? " +
        			    "ORDER BY p.product_name";
        

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, companyId);
            ResultSet rs = ps.executeQuery();

            // Header
            System.out.println("\nCompany Name: " + companyName);
            System.out.println("---------------------------------------------------------------------------------------------------------------------------");
            System.out.printf("%-25s %-50s %-10s %-20s\n", "Product Name", "Product URL", "Status", "Checked At");
            System.out.println("---------------------------------------------------------------------------------------------------------------------------");

            // Data rows
            while (rs.next()) {
                String productName = rs.getString("Product_Name");
                String productUrl = rs.getString("Product_Url");
                String status = rs.getString("Status") == null ? "N/A" : rs.getString("Status");
                String checkedAt = rs.getTimestamp("Checked_At") == null ? "N/A" : rs.getTimestamp("Checked_At").toString();

                System.out.printf("%-25s %-50s %-10s %-20s\n", productName, productUrl, status, checkedAt);
            }

            System.out.println("---------------------------------------------------------------------------------------------------------------------------");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    
    public void addProduct(int companyId, int userId, String productName, String productUrl) {
        // Fetch company name for this user
    	UserLogin user = new UserLogin();
        String companyName = user.getCompanyNameByUserId(userId);
        if (companyName == null) {
            System.out.println("❌ No company found for this user.");
            return;
        }

       // String status = checkWebsiteStatus(productUrl);

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
            String sql = "INSERT INTO Product (Company_Id, Product_Name, product_url ) VALUES ( ?,?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, companyId);
            ps.setString(2, productName);
            ps.setString(3, productUrl);
     
            ps.executeUpdate();

            System.out.println("✅ Product added successfully!");
         //   System.out.println("📌 New Product: " + productName + " (" + productUrl + ")");

            // Display updated product list
          //  displayProductsByCompany(companyName);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public static void displayProductStatusById(int productId) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
            String sql = """
                SELECT p.product_name, p.product_url, l.status, l.checked_at
                FROM Product p
                LEFT JOIN ProductStatusLog l
                    ON p.Product_Id = l.Product_Id
                   AND l.checked_at = (
                       SELECT MAX(checked_at)
                       FROM ProductStatusLog
                       WHERE Product_Id = p.Product_Id
                   )
                WHERE p.Product_Id = ?
            """;

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, productId);
            ResultSet rs = ps.executeQuery();

            System.out.println("\n----------------------------------------------------------------------------------------------------------------");
            System.out.printf("%-20s %-30s %-8s %-20s\n", "Product Name", "Product URL", "Status", "Last Checked");
            System.out.println("----------------------------------------------------------------------------------------------------------------");

            if (rs.next()) {
                System.out.printf("%-20s %-30s %-8s %-20s\n",
                        rs.getString("Product_Name"),
                        rs.getString("Product_Url"),
                        rs.getString("Status") != null ? rs.getString("Status") : "N/A",
                        rs.getTimestamp("Checked_At") != null ? rs.getTimestamp("checked_at") : "N/A"
                );
            } else {
                System.out.println("No product found with ID: " + productId);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    
    
}

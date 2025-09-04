package MTS;

import java.sql.*;
import java.util.*;
import jakarta.mail.*;
import jakarta.mail.internet.*;

public class UserLogin {

	private static final String URL = "jdbc:mysql://localhost:3306/websitecheck";
	private static final String USER = "root";
	private static final String PASS = "Nalevayajiv@1225";

	private static final String EMAIL_FROM = "vijaytest101.k@gmail.com";
	private static final String EMAIL_PASS = "dgygbkpushihfcpq";

	private String generatedOtp;

	// Generate OTP
	public String generateOtp() {
		Random random = new Random();
		int otp = 100000 + random.nextInt(900000);
		generatedOtp = String.valueOf(otp);
		return generatedOtp;
	}

	// Validate OTP
	public boolean validateOtp(String inputOtp) {
		return inputOtp.equals(generatedOtp);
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
	    
	// Create user in DB
	 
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
	public void createUser(String username, String email, String password) {
		String sql = "INSERT INTO Userdata (User_Name, Email, Password) VALUES (?, ?, ?)";

		try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
				PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setString(1, username);
			stmt.setString(2, email);
			stmt.setString(3, password);

			int rows = stmt.executeUpdate();
			if (rows > 0) {
				System.out.println("User created successfully!");
			} else {
				System.out.println("Failed to create user.");
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}


	public static void showUserMenu(int userId, int companyId, String companyName) {
	    Scanner sc = new Scanner(System.in);
	    CompanyProductDAO dao = new CompanyProductDAO();

	    while (true) {
	        System.out.println("\n1. Add new product");
	        System.out.println("2. View my products");
	        System.out.println("3. Display all product statuses");
	        System.out.println("4. Display a specific product's status");
	        System.out.print("Choose: ");

	        int choice = sc.nextInt();
	        sc.nextLine(); // consume newline

	        switch (choice) {
	            case 1:
	                System.out.print("Enter product name: ");
	                String productName = sc.nextLine();
	                System.out.print("Enter product URL: ");
	                String productUrl = sc.nextLine();

	                dao.addProduct(companyId, userId, productName, productUrl);
	                
	                break;

	            case 2:
	                List<Product> products = dao.getProductsByCompany(companyId);
	                System.out.println("\nProducts for company: " + companyName);
	                for (Product p : products) {
	                    System.out.println(p.getProductId() + "- " + p.getProductName() + " | " + p.getProductUrl());
	                }
	                break;

	            case 3:
	                CompanyProductDAO.displayProductsByCompany(companyId, companyName);
	                break;
                
	            case 4:
	            	System.out.println("Please find the productID of the product for which you want to check the status in the list below");
	            	List<Product> products_1 = dao.getProductsByCompany(companyId);
	                System.out.println("\nProducts for company: " + companyName);
	                for (Product p : products_1) {
	                    System.out.println(p.getProductId() + "- " + p.getProductName());
	                }
	                int userchoice = sc.nextInt();
	            	CompanyProductDAO.displayProductStatusById(userchoice);
	            	break;
	            case 5:
	                System.out.println("Logging out...");
	                return; // exit the menu

	            default:
	                System.out.println("Invalid choice. Please try again.");
	        }
	    }
	}

	
	// SignUp flow
	public void signUp(Scanner sc) {
		System.out.print("Enter your username: ");
		String username = sc.nextLine();

		System.out.print("Enter your email: ");
		String email = sc.nextLine();
         
		String otp = generateOtp();  // sets generatedOtp in this object

		// 2️⃣ Send OTP via Serviceclass
		Serviceclass service = new Serviceclass();
		service.sendOtp(email, otp);

		System.out.print("Enter the OTP sent to your email: ");
		String inputOtp = sc.nextLine();

		if (validateOtp(inputOtp)) {
			System.out.println("OTP validated successfully!");
			System.out.print("Create your password: ");
			String password = sc.nextLine();
			createUser(username, email, password);
			CompanyProductDAO dao = new CompanyProductDAO();
			
			int userId = getUserIdByEmail(email);
			System.out.print("Enter your company name: ");
			String companyName = sc.nextLine();

			Company company = new Company(companyName, userId);
			int companyId = dao.insertCompany(company);
			String companyname = company.getCompanyName();

			System.out.print("How many products do you want to add? ");
			int n = sc.nextInt();
			sc.nextLine(); // consume newline
			for (int i = 0; i < n; i++) {
				System.out.print("Enter product name: ");
				String productName = sc.nextLine();
				System.out.print("Enter product URL: ");
				String productUrl = sc.nextLine();
				
				dao.addProduct(companyId ,userId, productName, productUrl);

		
			}

			// Display products
			List<Product> products = dao.getProductsByCompany(companyId);
			System.out.println("Products added for company " + companyName + ":");
			for (Product p : products) {
				System.out.println(p.getProductName() + " - " + p.getProductUrl());
			}
			dao.startStatusScheduler();
			showUserMenu(userId,companyId,companyname);
		} else {
			System.out.println("Invalid OTP. Please try again.");
		}
	}

	// Login method
	public  void login(Scanner sc) {
		try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
			System.out.print("Enter Email address: ");
			String Email = sc.nextLine();
			System.out.print("Enter Password: ");
			String password = sc.nextLine();

			String query = "SELECT * FROM Userdata WHERE Email = ? AND password = ?";
			PreparedStatement ps = conn.prepareStatement(query);
			ps.setString(1, Email);
			ps.setString(2, password);
			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				int userId = rs.getInt("id");
				String username = rs.getString("User_Name");
				System.out.println("Login Successful! Welcome, " + rs.getString("User_Name"));
			
				CompanyProductDAO dao = new CompanyProductDAO();
				List<Company> companies = dao.getCompaniesByUser(userId);
				if (companies.isEmpty()) {
					System.out.println("No company found for this user.");
					return;
				}

				Company company = companies.get(0);
				int companyId = company.getCompanyId();
				String companyname = company.getCompanyName();
                
				dao.startStatusScheduler();
				// Post-login menu
				showUserMenu(userId,companyId,companyname);

		} else {
				System.out.println("Invalid credentials.");
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	// Main method
	public static void main(String[] args) {
		Scanner sc = new Scanner(System.in);
		UserLogin userLogin = new UserLogin();

		while (true) {
			System.out.println("\n1. Sign Up");
			System.out.println("2. Login");
			System.out.println("3. Exit");
			System.out.print("Choose: ");
			int choice = sc.nextInt();
			sc.nextLine(); // consume newline

			switch (choice) {
			case 1:
				userLogin.signUp(sc);
				break;
			case 2:
				userLogin.login(sc);
				break;
			case 3:
				System.exit(0);
			default:
				System.out.println("Invalid choice.");
			}
		}
	}
}

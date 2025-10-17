import java.sql.*;
import java.util.Scanner;

public class ProductCRUD {
    // Database credentials
    static final String URL = "jdbc:mysql://localhost:3306/company"; // Replace 'company' with your DB name
    static final String USER = "root";
    static final String PASSWORD = "your_password";

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Connection con = null;

        try {
            // Step 1: Load JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Step 2: Establish Connection
            con = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println(" Connected to Database Successfully!");

            // Step 3: Disable Auto-Commit for Transaction Handling
            con.setAutoCommit(false);

            int choice;
            do {
                System.out.println("\n=== PRODUCT MANAGEMENT MENU ===");
                System.out.println("1. Insert Product");
                System.out.println("2. Display All Products");
                System.out.println("3. Update Product");
                System.out.println("4. Delete Product");
                System.out.println("5. Exit");
                System.out.print("Enter your choice: ");
                choice = sc.nextInt();

                switch (choice) {
                    case 1:
                        insertProduct(con, sc);
                        break;
                    case 2:
                        displayProducts(con);
                        break;
                    case 3:
                        updateProduct(con, sc);
                        break;
                    case 4:
                        deleteProduct(con, sc);
                        break;
                    case 5:
                        System.out.println("Exiting...");
                        break;
                    default:
                        System.out.println(" Invalid choice! Try again.");
                }

            } while (choice != 5);

        } catch (Exception e) {
            System.out.println(" Error: " + e.getMessage());
        } finally {
            try {
                if (con != null)
                    con.close();
                System.out.println(" Database connection closed.");
            } catch (SQLException e) {
                System.out.println("Error closing connection: " + e.getMessage());
            }
            sc.close();
        }
    }

    // ---------------- CREATE ----------------
    private static void insertProduct(Connection con, Scanner sc) {
        try {
            System.out.print("Enter Product ID: ");
            int id = sc.nextInt();
            sc.nextLine(); // consume newline
            System.out.print("Enter Product Name: ");
            String name = sc.nextLine();
            System.out.print("Enter Price: ");
            double price = sc.nextDouble();
            System.out.print("Enter Quantity: ");
            int qty = sc.nextInt();

            String query = "INSERT INTO Product (ProductID, ProductName, Price, Quantity) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setDouble(3, price);
            ps.setInt(4, qty);

            ps.executeUpdate();
            con.commit();
            System.out.println(" Product Inserted Successfully!");

        } catch (SQLException e) {
            try {
                con.rollback();
                System.out.println(" Insert Failed! Transaction Rolled Back.");
            } catch (SQLException ex) {
                System.out.println("Rollback Error: " + ex.getMessage());
            }
        }
    }

    // ---------------- READ ----------------
    private static void displayProducts(Connection con) {
        try {
            String query = "SELECT * FROM Product";
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            System.out.println("\n--- Product List ---");
            System.out.println("ID\tName\t\tPrice\tQuantity");
            System.out.println("--------------------------------------");

            while (rs.next()) {
                System.out.println(rs.getInt("ProductID") + "\t" +
                        rs.getString("ProductName") + "\t\t" +
                        rs.getDouble("Price") + "\t" +
                        rs.getInt("Quantity"));
            }
        } catch (SQLException e) {
            System.out.println(" Error fetching data: " + e.getMessage());
        }
    }

    // ---------------- UPDATE ----------------
    private static void updateProduct(Connection con, Scanner sc) {
        try {
            System.out.print("Enter Product ID to Update: ");
            int id = sc.nextInt();
            sc.nextLine();
            System.out.print("Enter New Product Name: ");
            String name = sc.nextLine();
            System.out.print("Enter New Price: ");
            double price = sc.nextDouble();
            System.out.print("Enter New Quantity: ");
            int qty = sc.nextInt();

            String query = "UPDATE Product SET ProductName=?, Price=?, Quantity=? WHERE ProductID=?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, name);
            ps.setDouble(2, price);
            ps.setInt(3, qty);
            ps.setInt(4, id);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                con.commit();
                System.out.println(" Product Updated Successfully!");
            } else {
                System.out.println(" No Product Found with that ID!");
            }

        } catch (SQLException e) {
            try {
                con.rollback();
                System.out.println(" Update Failed! Transaction Rolled Back.");
            } catch (SQLException ex) {
                System.out.println("Rollback Error: " + ex.getMessage());
            }
        }
    }

    // ---------------- DELETE ----------------
    private static void deleteProduct(Connection con, Scanner sc) {
        try {
            System.out.print("Enter Product ID to Delete: ");
            int id = sc.nextInt();

            String query = "DELETE FROM Product WHERE ProductID=?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, id);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                con.commit();
                System.out.println(" Product Deleted Successfully!");
            } else {
                System.out.println(" No Product Found with that ID!");
            }

        } catch (SQLException e) {
            try {
                con.rollback();
                System.out.println(" Delete Failed! Transaction Rolled Back.");
            } catch (SQLException ex) {
                System.out.println("Rollback Error: " + ex.getMessage());
            }
        }
    }
}
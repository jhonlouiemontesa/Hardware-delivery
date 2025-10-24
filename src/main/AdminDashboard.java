package Main;

import CONFIG.dbConnect;
import java.util.Scanner;
import java.util.List;
import java.util.Map;
import java.sql.SQLException;

public class AdminDashboard {

    private final Scanner sc;
    private final dbConnect con;

    // Constructor to receive the necessary objects (Scanner and DB connection)
    public AdminDashboard(Scanner sc, dbConnect con) {
        this.sc = sc;
        this.con = con;
    }

    // --- VIEW FUNCTIONS (Hardware System) ---
    
    private void viewUsers() {
        // Updated to use tbl_user as used in main.java
        String query = "SELECT u_id, u_name, u_email, u_type, u_status FROM tbl_user";
        String[] headers = {"ID", "Name", "Email", "Type", "Status"};
        String[] columns = {"u_id", "u_name", "u_email", "u_type", "u_status"};
        con.viewRecords(query, headers, columns);
    }
    
    private void viewHardwareInventory() {
        String query = "SELECT h_id, h_name, h_price, h_stock, CASE WHEN h_stock > 0 THEN 'In Stock' ELSE 'Out of Stock' END AS status FROM tbl_hardware";
        String[] headers = {"Item ID", "Name", "Price", "Stock", "Status"};
        String[] columns = {"h_id", "h_name", "h_price", "h_stock", "status"};
        con.viewRecords(query, headers, columns);
    }

    private void viewAllOrders() {
        // Views all orders, showing the customer name and hardware item
        String query = "SELECT o.o_id, u.u_name AS customer_name, h.h_name AS hardware_item, o.o_quantity, o.o_date, o.o_status "
                + "FROM tbl_orders o "
                + "JOIN tbl_user u ON o.u_id = u.u_id "
                + "JOIN tbl_hardware h ON o.h_id = h.h_id";
        String[] headers = {"Order ID", "Customer", "Item", "Quantity", "Order Date", "Status"};
        String[] columns = {"o_id", "customer_name", "hardware_item", "o_quantity", "o_date", "o_status"};
        con.viewRecords(query, headers, columns);
    }

    // --- PRIVATE HANDLER METHODS ---

    private void handleAccountApproval() {
        viewUsers();
        int userId = 0;
        try {
            System.out.print("Enter User ID to Approve: ");
            String idsStr = sc.nextLine();
            userId = Integer.parseInt(idsStr);
            
            // Updated to use tbl_user
            String sql = "UPDATE tbl_user SET u_status = ? WHERE u_id = ?";
            con.updateRecord(sql, "Approved", userId);
            con.commitDB();
            System.out.println("✅ User ID " + userId + " has been Approved.");
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid ID format. Please enter a number.");
        }
    }

    private void handleHardwareManagement() {
        int hardwareOpt = 0;
        
        while (hardwareOpt < 1 || hardwareOpt > 5) {
            try {
                System.out.println("\n--- HARDWARE MANAGEMENT ---");
                System.out.println("1. Add Hardware | 2. View Inventory | 3. Update Item | 4. Delete Item | 5. Back");
                System.out.print("Enter choice: ");
                hardwareOpt = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("❌ Invalid input. Please enter a number.");
                hardwareOpt = 0;
            }
        }
        
        try {
            switch (hardwareOpt) {
                case 1: // Add Hardware
                    System.out.print("Enter Hardware Name: ");
                    String name = sc.nextLine().trim();
                    System.out.print("Enter Price (e.g., 99.99): ");
                    double price = Double.parseDouble(sc.nextLine());
                    System.out.print("Enter Stock Quantity: ");
                    int stock = Integer.parseInt(sc.nextLine());
                    
                    String addSql = "INSERT INTO tbl_hardware (h_name, h_price, h_stock) VALUES (?, ?, ?)";
                    con.addRecord(addSql, name, price, stock);
                    con.commitDB();
                    System.out.println("✅ Hardware item added successfully!");
                    break;
                case 2: // View Inventory
                    viewHardwareInventory();
                    break;
                case 3: // Update Item (Update Price and Stock)
                    viewHardwareInventory();
                    System.out.print("Enter Hardware ID to Update: ");
                    int hid = Integer.parseInt(sc.nextLine());
                    System.out.print("Enter New Price: ");
                    double newPrice = Double.parseDouble(sc.nextLine());
                    System.out.print("Enter New Stock: ");
                    int newStock = Integer.parseInt(sc.nextLine());
                    
                    String upSql = "UPDATE tbl_hardware SET h_price = ?, h_stock = ? WHERE h_id = ?";
                    con.updateRecord(upSql, newPrice, newStock, hid);
                    con.commitDB();
                    System.out.println("✅ Hardware item updated successfully!");
                    break;
                case 4: // Delete Item
                    viewHardwareInventory();
                    System.out.print("Enter Hardware ID to Delete: ");
                    int delHid = Integer.parseInt(sc.nextLine());
                    
                    String delSql = "DELETE FROM tbl_hardware WHERE h_id = ?";
                    con.deleteRecord(delSql, delHid);
                    con.commitDB();
                    System.out.println("✅ Hardware item deleted successfully!");
                    break;
                case 5: // Back
                    break;
                default:
                    System.out.println("Invalid hardware option.");
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid input: Price or Stock must be a number.");
        }
    }

    // --- MAIN EXECUTION METHOD ---

    public void start() {
        int adminOpt = 0;

        while (adminOpt != 4) {
            try {
                System.out.println("\n===== 👑 HARDWARE ADMIN DASHBOARD 👑 =====");
                System.out.println("1. Approve User Accounts | 2. Manage Hardware Inventory | 3. View All Orders | 4. Log Out");
                System.out.print("Enter choice: ");
                
                String choiceStr = sc.nextLine();
                adminOpt = Integer.parseInt(choiceStr);
            } catch (NumberFormatException e) {
                System.out.println("❌ Invalid input. Please enter a number.");
                adminOpt = 0;
                continue;
            }

            switch (adminOpt) {
                case 1:
                    handleAccountApproval();
                    break;
                case 2:
                    handleHardwareManagement();
                    break;
                case 3:
                    viewAllOrders();
                    break;
                case 4:
                    System.out.println("Logging out from Admin Dashboard...");
                    break;
                default:
                    System.out.println("❌ Invalid admin option.");
            }
        }
    }
}

package Main;

import CONFIG.dbConnect;
import java.util.Scanner;
import java.util.List;
import java.util.Map;
import java.time.LocalDate;

public class StaffDashboard {

    private final Scanner sc;
    private final dbConnect con;
    private final int staffId; // The logged-in staff/employee ID

    // Constructor to receive the necessary objects
    public StaffDashboard(Scanner sc, dbConnect con, int staffId) {
        this.sc = sc;
        this.con = con;
        this.staffId = staffId;
    }
    
    // ------------------------------------
    // --- UTILITY METHODS ----------------
    // ------------------------------------
    
    /**
     * Displays all available hardware items in the inventory.
     */
    private void viewHardwareInventory() {
        System.out.println("\n--- HARDWARE INVENTORY ---");
        String query = "SELECT h_id, h_name, h_price, h_stock, CASE WHEN h_stock > 0 THEN 'In Stock' ELSE 'Out of Stock' END AS status FROM tbl_hardware";
        String[] headers = {"Item ID", "Name", "Price", "Stock", "Status"};
        String[] columns = {"h_id", "h_name", "h_price", "h_stock", "status"};
        con.viewRecords(query, headers, columns);
    }
    
    /**
     * Displays all orders currently marked as 'Pending' (for delivery staff).
     */
    private void viewPendingOrders() {
        System.out.println("\n--- PENDING ORDERS ---");
        // Joins orders with user and hardware tables for detailed view
        String query = "SELECT o.o_id, u.u_name AS customer_name, h.h_name AS item_name, o.o_quantity, o.o_date, o.o_status " +
                       "FROM tbl_orders o " +
                       "JOIN tbl_user u ON o.u_id = u.u_id " +
                       "JOIN tbl_hardware h ON o.h_id = h.h_id " +
                       "WHERE o.o_status = 'Pending'";
                       
        String[] headers = {"Order ID", "Customer", "Item Name", "Quantity", "Date Placed", "Status"};
        String[] columns = {"o_id", "customer_name", "item_name", "o_quantity", "o_date", "o_status"};
        con.viewRecords(query, headers, columns);
    }

    // ------------------------------------
    // --- HANDLER METHOD -----------------
    // ------------------------------------
    
    /**
     * Handles the process of marking a pending order as delivered.
     */
    private void handleMarkOrderDelivered() {
        viewPendingOrders();
        
        int orderId = -1;

        try {
            System.out.print("Enter Order ID to Mark as Delivered: ");
            orderId = Integer.parseInt(sc.nextLine());
            
            // Check if the order ID exists and is currently pending
            String checkQuery = "SELECT o_status FROM tbl_orders WHERE o_id = ?";
            List<Map<String, Object>> result = con.fetchRecords(checkQuery, orderId);
            
            if (result.isEmpty()) {
                System.out.println("❌ Order ID " + orderId + " not found.");
                return;
            }
            
            String currentStatus = (String) result.get(0).get("o_status");
            
            if (!"Pending".equalsIgnoreCase(currentStatus)) {
                System.out.println("⚠️ Order ID " + orderId + " is already marked as: " + currentStatus + ". Cannot mark as Delivered.");
                return;
            }

            // Update the status to Delivered
            String updateSql = "UPDATE tbl_orders SET o_status = ? WHERE o_id = ?";
            con.updateRecord(updateSql, "Delivered", orderId);
            con.commitDB();
            
            System.out.println("✅ Order ID " + orderId + " has been successfully marked as Delivered.");
            
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid input. Please enter a valid number for the Order ID.");
        }
    }

    // ------------------------------------
    // --- MAIN EXECUTION METHOD ----------
    // ------------------------------------

    public void start() {
        int staffOpt = 0;
        
        while (staffOpt != 4) {
            try {
                System.out.println("\n===== 🚚 STAFF/DELIVERY DASHBOARD (ID: " + staffId + ") 🚚 =====");
                System.out.println("1. View Hardware Inventory | 2. View Pending Orders | 3. Mark Order as Delivered | 4. Log Out");
                System.out.print("Enter choice: ");
                
                String choiceStr = sc.nextLine();
                staffOpt = Integer.parseInt(choiceStr);
            } catch (NumberFormatException e) {
                System.out.println("❌ Invalid input. Please enter a number from the menu.");
                staffOpt = 0;
                continue;
            }

            switch (staffOpt) {
                case 1:
                    viewHardwareInventory();
                    break;
                case 2:
                    viewPendingOrders();
                    break;
                case 3:
                    handleMarkOrderDelivered();
                    break;
                case 4:
                    System.out.println("Logging out from Staff Dashboard...");
                    break;
                default:
                    System.out.println("❌ Invalid option.");
            }
        }
    }
}

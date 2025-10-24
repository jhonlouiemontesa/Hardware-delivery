package Main;

import CONFIG.dbConnect;
import java.util.Scanner;
import java.util.List;
import java.util.Map;
import java.time.LocalDate;

public class CustomerDashboard {

    private final Scanner sc;
    private final dbConnect con;
    private final int customerId; // The logged-in user's ID

    // Constructor to receive the necessary objects
    public CustomerDashboard(Scanner sc, dbConnect con, int customerId) {
        this.sc = sc;
        this.con = con;
        this.customerId = customerId;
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
     * Displays the current customer's order history.
     */
    private void viewMyOrders() {
        System.out.println("\n--- YOUR ORDERS ---");
        // Joins orders with hardware table to show the name of the item ordered
        String query = "SELECT o.o_id, h.h_name AS item_name, o.o_quantity, o.o_date, o.o_status, h.h_price * o.o_quantity AS total_price " +
                        "FROM tbl_orders o " +
                        "JOIN tbl_hardware h ON o.h_id = h.h_id " +
                        "WHERE o.u_id = ?";
        String[] headers = {"Order ID", "Item", "Quantity", "Date", "Status", "Total Price"};
        String[] columns = {"o_id", "item_name", "o_quantity", "o_date", "o_status", "total_price"};
        con.viewRecords(query, headers, columns, customerId); // Filtered by customerId
    }

    // ------------------------------------
    // --- HANDLER METHODS ----------------
    // ------------------------------------
    
    /**
     * Handles the process of placing a new hardware order, including stock validation.
     */
    private void handlePlaceOrder() {
        viewHardwareInventory(); // Show available items first

        int itemId = -1;
        int quantity = -1;
        
        try {
            System.out.print("Enter Item ID to order: ");
            itemId = Integer.parseInt(sc.nextLine());
            
            System.out.print("Enter Quantity: ");
            quantity = Integer.parseInt(sc.nextLine());
            
            if (quantity <= 0) {
                System.out.println("❌ Order quantity must be greater than zero.");
                return;
            }

            // 1. Check if the item exists and get current stock
            String stockQuery = "SELECT h_stock FROM tbl_hardware WHERE h_id = ?";
            List<Map<String, Object>> result = con.fetchRecords(stockQuery, itemId);
            
            if (result.isEmpty()) {
                System.out.println("❌ Item ID " + itemId + " not found in inventory.");
                return;
            }
            
            // Defensive casting to int to handle different Number types (Integer, Long, etc.)
            Object stockValue = result.get(0).get("h_stock");
            int currentStock;
            
            if (stockValue instanceof Number) {
                currentStock = ((Number) stockValue).intValue();
            } else {
                System.out.println("❌ Internal Error: Could not retrieve valid stock quantity from database.");
                return;
            }

            if (quantity > currentStock) {
                System.out.println("❌ Insufficient stock! Available stock for item ID " + itemId + ": " + currentStock);
                return;
            }
            
            // 2. Place the order
            String orderDate = LocalDate.now().toString(); // Get today's date
            String orderSql = "INSERT INTO tbl_orders (u_id, h_id, o_quantity, o_date, o_status) VALUES (?, ?, ?, ?, ?)";
            con.addRecord(orderSql, customerId, itemId, quantity, orderDate, "Pending");
            
            // 3. Update the stock
            int newStock = currentStock - quantity;
            String stockUpdateSql = "UPDATE tbl_hardware SET h_stock = ? WHERE h_id = ?";
            con.updateRecord(stockUpdateSql, newStock, itemId);
            
            // Commit both order and stock update together
            con.commitDB();
            
            System.out.println("✅ Order placed successfully! (Status: Pending) - Stock updated.");
            
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid input. Please enter a valid number for Item ID and Quantity.");
        }
    }

    // ------------------------------------
    // --- MAIN EXECUTION METHOD ----------
    // ------------------------------------

    public void start() {
        int custOpt = 0;
        
        while (custOpt != 4) {
            try {
                System.out.println("\n===== 🛒 CUSTOMER DASHBOARD (ID: " + customerId + ") 🛒 =====");
                System.out.println("1. View Hardware Inventory | 2. Place New Order | 3. View My Orders | 4. Log Out");
                System.out.print("Enter choice: ");
                
                String choiceStr = sc.nextLine();
                custOpt = Integer.parseInt(choiceStr);
            } catch (NumberFormatException e) {
                System.out.println("❌ Invalid input. Please enter a number from the menu.");
                custOpt = 0;
                continue;
            }

            switch (custOpt) {
                case 1:
                    viewHardwareInventory();
                    break;
                case 2: // Place New Order
                    handlePlaceOrder();
                    break;
                case 3:
                    viewMyOrders();
                    break;
                case 4:
                    System.out.println("Logging out from Customer Dashboard...");
                    break;
                default:
                    System.out.println("❌ Invalid option.");
            }
        }
    }
}

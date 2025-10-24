package Main;

import CONFIG.dbConnect;
import java.util.Scanner;
import java.util.List;
import java.util.Map;
import Main.AdminDashboard;
import Main.CustomerDashboard;
import Main.StaffDashboard;
import java.sql.SQLException;

public class main {

    public static void main(String[] args) {
        // Initialize DB Connection and Scanner
        dbConnect con = new dbConnect();
        Scanner sc = new Scanner(System.in);
        
        // Removed the problematic line that caused "java.lang.UnsupportedOperationException: Not supported yet."
        // con.initializeConnection();

        boolean isRunning = true; // Use boolean flag for cleaner loop control

        try {
            while (isRunning) {
                System.out.println("\n===== HARDWARE DELIVERY SYSTEM MENU =====");
                System.out.println("Welcome to Hardware Delivery System");
                System.out.println("1. Login");
                System.out.println("2. Register");
                System.out.println("3. Exit");
                System.out.print("Enter choice: ");

                int choice;
                try {
                    String choiceStr = sc.nextLine();
                    choice = Integer.parseInt(choiceStr);
                } catch (NumberFormatException e) {
                    System.out.println("❌ Invalid input. Please enter a number.");
                    continue;
                }

                switch (choice) {
                    case 1: // LOGIN
                        String em, pas;
                        System.out.print("Enter email: ");
                        em = sc.nextLine().trim();
                        
                        System.out.print("Enter Password: ");
                        pas = sc.nextLine().trim(); 

                        // --- SECURE LOGIN LOGIC (using tbl_user) ---
                        String qry = "SELECT u_id, u_type, u_status, u_pass FROM tbl_user WHERE u_email = ?";
                        List<Map<String, Object>> result = con.fetchRecords(qry, em);
                        
                        if (result.isEmpty()) {
                            System.out.println("❌ INVALID CREDENTIALS (Email not found)");
                        } else {
                            Map<String, Object> user = result.get(0);
                            
                            // Check for null before calling toString()
                            String storedHashedPassword = (user.get("u_pass") != null) ? user.get("u_pass").toString() : "";

                            String inputHashedPassword = dbConnect.hashPassword(pas); 
                            
                            if (inputHashedPassword != null && inputHashedPassword.equals(storedHashedPassword)) {
                                String stat = user.get("u_status").toString();
                                String type = user.get("u_type").toString();
                                int userId = ((Number) user.get("u_id")).intValue();

                                if (stat.equals("Pending")) {
                                    System.out.println("⚠️ Account is Pending, Contact the Admin!");
                                } else {
                                    System.out.println("✅ LOGIN SUCCESS! Welcome, " + type + "!");
                                    
                                    // DELEGATION TO DASHBOARD CLASSES
                                    if (type.equals("Admin")) {
                                        new AdminDashboard(sc, con).start();
                                    } else if (type.equals("Employee")) {
                                        // StaffDashboard handles the Employee role
                                        new StaffDashboard(sc, con, userId).start(); 
                                    } else if (type.equals("Customer")) {
                                        new CustomerDashboard(sc, con, userId).start();
                                    }
                                }
                            } else {
                                System.out.println("❌ INVALID CREDENTIALS (Incorrect password)");
                            }
                        }
                        break;

                    case 2: // REGISTRATION
                        System.out.print("Enter user name: ");
                        String name = sc.nextLine().trim();
                        // Assuming u_contact field exists based on previous logic, prompt added.
                        System.out.print("Enter user contact: ");
                        String contact = sc.nextLine().trim(); 
                        
                        System.out.print("Enter user email: ");
                        String email = sc.nextLine().trim();
                        
                        System.out.print("Enter user Type (1 - Admin/2 - Employee/3 - Customer): ");
                        int typeInt;
                        try {
                            typeInt = Integer.parseInt(sc.nextLine());
                        } catch (NumberFormatException e) {
                            System.out.println("❌ Invalid input for user type. Please enter 1, 2, or 3.");
                            break;
                        }
                        
                        // Basic validation for user type input
                        if (typeInt < 1 || typeInt > 3) {
                            System.out.println("❌ Invalid user type selected. Must be 1, 2, or 3.");
                            break;
                        }

                        String tp = (typeInt == 1) ? "Admin" : (typeInt == 2) ? "Employee" : "Customer";
                        
                        System.out.print("Enter Password: ");
                        String pass = sc.nextLine().trim();
                        
                        String hashedPasswordToStore = dbConnect.hashPassword(pass);
                        
                        if (hashedPasswordToStore == null) {
                            System.out.println("❌ Registration failed due to password hashing error.");
                            break;
                        }

                        // Insert record into tbl_user
                        String regSql = "INSERT INTO tbl_user (u_name, u_contact, u_email, u_type, u_status, u_pass) VALUES (?, ?, ?, ?, ?, ?)";
                        con.addRecord(regSql, name, contact, email, tp, "Pending", hashedPasswordToStore);
                        con.commitDB();
                        System.out.println("✅ Registration successful! (Status: Pending - Await admin approval)");
                        break;

                    case 3:
                        System.out.println("👋 Thank you for using Hardware Delivery System. Exiting...");
                        isRunning = false; // Set flag to exit loop gracefully
                        break;

                    default:
                        System.out.println("❌ Invalid choice.");
                }
                
                // Allow users to return to main menu unless they chose to exit
                if(isRunning) {
                    System.out.print("\nDo you want to return to the Main Menu? (Y/N): ");
                    String contInput = sc.nextLine();
                    if (contInput.isEmpty() || !contInput.toUpperCase().startsWith("Y")) {
                        isRunning = false;
                    }
                }
            } // End of while loop

        } catch (Exception e) {
            System.err.println("An unexpected error occurred during main execution: " + e.getMessage());
            e.printStackTrace(); // Print stack trace for debugging unexpected errors
        } finally {
            // Final guaranteed cleanup of all resources
            System.out.println("Closing resources. Goodbye.");
            sc.close();
            con.closeDB(); 
        }
    }
}

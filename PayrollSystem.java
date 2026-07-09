import java.io.FileWriter;
import java.io.IOException;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class PayrollSystem {
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n===== EMPLOYEE PAYROLL MANAGEMENT SYSTEM =====");
            System.out.println("1. Add New Employee");
            System.out.println("2. Update Salary Details");
            System.out.println("3. Generate & Export Payslip"); 
            System.out.println("4. View All Employees (Find ID)");
            System.out.println("5. Search Employee by Name"); 
            System.out.println("6. Delete Employee Record"); 
            System.out.println("7. Exit");
            System.out.print("Enter your choice: ");
            
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    addEmployee();
                    break;
                case 2:
                    updateSalary();
                    break;
                case 3:
                    generatePayslip();
                    break;
                case 4:
                    viewAllEmployees();
                    break;
                case 5:
                    searchEmployee();
                    break;
                case 6:
                    deleteEmployee();
                    break;
                case 7:
                    System.out.println("Exiting System. Thank you!");
                    System.exit(0);
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        }
    }

    // 1. Add Employee
    private static void addEmployee() {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return;

        System.out.print("Enter Employee Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Designation: ");
        String designation = scanner.nextLine();
        System.out.print("Enter Mobile Number: ");
        String mobile = scanner.nextLine();
        System.out.print("Enter Email ID: ");
        String email = scanner.nextLine();
        System.out.print("Enter Basic Salary: ");
        double basicSalary = scanner.nextDouble();

        String sql = "{call add_employee_with_salary(?, ?, ?, ?, ?)}";

        try (CallableStatement stmt = conn.prepareCall(sql)) {
            stmt.setString(1, name);
            stmt.setString(2, designation);
            stmt.setString(3, mobile);
            stmt.setString(4, email);
            stmt.setDouble(5, basicSalary);

            stmt.execute();
            System.out.println("Employee and Payroll record added successfully!");
        } catch (SQLException e) {
            System.out.println("Error adding employee!");
            e.printStackTrace();
        }
    }

    // 2. Update Salary
    private static void updateSalary() {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return;

        System.out.print("Enter Employee ID: ");
        int empId = scanner.nextInt();
        System.out.print("Enter New Basic Salary: ");
        double newBasic = scanner.nextDouble();

        String sql = "{call update_employee_salary(?, ?)}";

        try (CallableStatement stmt = conn.prepareCall(sql)) {
            stmt.setInt(1, empId);
            stmt.setDouble(2, newBasic);

            stmt.execute();
            System.out.println("Salary details updated and recalculated successfully!");
        } catch (SQLException e) {
            System.out.println("Error updating salary!");
            e.printStackTrace();
        }
    }

    // 3. Generate Payslip & Export to File
    private static void generatePayslip() {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return;

        System.out.print("Enter Employee ID: ");
        int empId = scanner.nextInt();

        String sql = "SELECT e.emp_id, e.name, e.designation, p.basic_salary, p.hra, p.da, p.pf, p.net_salary " +
                     "FROM employees e JOIN payroll p ON e.emp_id = p.emp_id WHERE e.emp_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, empId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String name = rs.getString("name");
                
                StringBuilder payslip = new StringBuilder();
                payslip.append("\n=========================================\n");
                payslip.append("            EMPLOYEE PAYSLIP             \n");
                payslip.append("=========================================\n");
                payslip.append(String.format("Employee ID   : %d\n", rs.getInt("emp_id")));
                payslip.append(String.format("Name          : %s\n", name));
                payslip.append(String.format("Designation   : %s\n", rs.getString("designation")));
                payslip.append("-----------------------------------------\n");
                payslip.append(String.format("Basic Salary  : $%.2f\n", rs.getDouble("basic_salary")));
                payslip.append(String.format("HRA Allowance : $%.2f\n", rs.getDouble("hra")));
                payslip.append(String.format("DA Allowance  : $%.2f\n", rs.getDouble("da")));
                payslip.append(String.format("PF Deduction  : $%.2f\n", rs.getDouble("pf")));
                payslip.append("-----------------------------------------\n");
                payslip.append(String.format("NET SALARY    : $%.2f\n", rs.getDouble("net_salary")));
                payslip.append("=========================================\n");

    
                System.out.print(payslip.toString());

               
                String fileName = name + "id" + empId + "_payslip.txt";
                try (FileWriter writer = new FileWriter(fileName)) {
                    writer.write(payslip.toString());
                    System.out.println("Payslip exported successfully as: " + fileName);
                } catch (IOException e) {
                    System.out.println("Warning: Could not export payslip to file.");
                }

            } else {
                System.out.println("Employee ID not found!");
            }
        } catch (SQLException e) {
            System.out.println("Error generating payslip!");
            e.printStackTrace();
        }
    }

    // 4. View All Employees
    private static void viewAllEmployees() {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return;

        String sql = "SELECT emp_id, name, designation, email FROM employees";

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            System.out.println("\n=======================================================");
            System.out.println("ID\t| Name\t\t| Designation\t| Email");
            System.out.println("=======================================================");
            
            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                System.out.printf("%d\t| %s\t| %s\t| %s\n", 
                    rs.getInt("emp_id"), 
                    rs.getString("name"), 
                    rs.getString("designation"),
                    rs.getString("email"));
            }
            
            if (!hasData) {
                System.out.println("No employees found in the database!");
            }
            System.out.println("=======================================================");

        } catch (SQLException e) {
            System.out.println("Error fetching employee list!");
            e.printStackTrace();
        }
    }

    
    private static void searchEmployee() {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return;

        System.out.print("Enter Employee Name to search: ");
        String searchName = scanner.nextLine();

        
        String sql = "SELECT emp_id, name, designation, mobile, email FROM employees WHERE name LIKE ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + searchName + "%");
            ResultSet rs = stmt.executeQuery();

            System.out.println("\n--- Search Results ---");
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("ID: %d | Name: %s | Designation: %s | Mobile: %s | Email: %s\n",
                    rs.getInt("emp_id"), rs.getString("name"), rs.getString("designation"),
                    rs.getString("mobile"), rs.getString("email"));
            }
            if (!found) {
                System.out.println("No employee found with this name!");
            }
        } catch (SQLException e) {
            System.out.println("Error searching employee!");
            e.printStackTrace();
        }
    }

    
    private static void deleteEmployee() {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return;

        System.out.print("Enter Employee ID to delete: ");
        int empId = scanner.nextInt();
        scanner.nextLine(); // consume newline

        System.out.print("Are you sure you want to delete this employee? (yes/no): ");
        String confirm = scanner.nextLine();

        if (confirm.equalsIgnoreCase("yes")) {
            try {
                
                String deletePayroll = "DELETE FROM payroll WHERE emp_id = ?";
                String deleteEmployee = "DELETE FROM employees WHERE emp_id = ?";

                try (PreparedStatement stmt1 = conn.prepareStatement(deletePayroll)) {
                    stmt1.setInt(1, empId);
                    stmt1.executeUpdate();
                }

                try (PreparedStatement stmt2 = conn.prepareStatement(deleteEmployee)) {
                    stmt2.setInt(1, empId);
                    int rows = stmt2.executeUpdate();
                    
                    if (rows > 0) {
                        System.out.println("Employee record deleted successfully from system!");
                    } else {
                        System.out.println("Employee ID not found.");
                    }
                }
            } catch (SQLException e) {
                System.out.println("Error deleting employee record!");
                e.printStackTrace();
            }
        } else {
            System.out.println("Deletion cancelled.");
        }
    }
}
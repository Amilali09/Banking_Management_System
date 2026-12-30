import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class users {
    Connection conn;
    Scanner scn;
    public users(Connection conn, Scanner scn) {
        this.conn = conn;
        this.scn = scn;
        // Implementation for users class
    }

    public void register(Connection conn, Scanner scn,Accounts account) {
        // Implementation for user registration
        scn.nextLine(); // Consume the newline character
        System.out.print("Enter your name: ");
        String name = scn.nextLine();
        System.out.print("Enter your email: ");
        String email = scn.next();
        System.out.print("Enter your password: ");
        String password = scn.next();
        if(userExists(email)) {
            System.out.println("User with this email already exists. Please try again.");
            return;
        }
        String registerQuery = "INSERT INTO users (full_name, email, password) VALUES (?, ?, ?)";
        try{
        PreparedStatement pstmt = conn.prepareStatement(registerQuery);
        pstmt.setString(1, name);
        pstmt.setString(2, email);
        pstmt.setString(3, password);
        int rowsAffected = pstmt.executeUpdate();
        if (rowsAffected > 0) {
            System.out.println("User registered successfully!");
            account.open_Account(email);
        } else {
            System.out.println("User registration failed. Please try again.");
        }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public String login(Connection conn, Scanner scn) {
        // Implementation for user login
        scn.nextLine();
        System.out.print("Enter your email: ");
        String email = scn.next();
        System.out.print("Enter your password: ");
        String password = scn.next();
        String loginQuery = "SELECT * FROM users WHERE email = ? AND password = ?";
        try{
            PreparedStatement pstmt = conn.prepareStatement(loginQuery);
            pstmt.setString(1, email);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();
            if(rs.next()) {
                System.out.println("Login successful!");
                return email;
            } else {
                System.out.println("Invalid email or password. Please try again.");
                return null;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    private boolean userExists(String email) {
        String checkUserQuery = "SELECT * FROM users WHERE email = ?";
        try{
            PreparedStatement pstmt = conn.prepareStatement(checkUserQuery);
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            return rs.next(); // Returns true if a user with the given email exists
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}

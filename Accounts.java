import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class Accounts {
    Connection conn;
    Scanner scn;

    public Accounts(Connection conn, Scanner scn) {
        this.conn = conn;
        this.scn = scn;
        // Implementation for users class
    }

    public long open_Account(String email) {
        // Generate a random 10-digit account number
        if (!account_Exists(get_AccountNumber(email))) {
            String insertQuery = "INSERT INTO accounts (account_number,full_name, email, balance,security_pin) VALUES (?, ?, ?, ?, ?)";
            scn.nextLine(); // Consume the newline character
            System.out.print("Enter your full name: ");
            String fullName = scn.nextLine();
            System.out.print("Enter a security pin (4 digits): ");
            String securityPin = scn.nextLine();
            System.out.print("Enter initial deposit amount: ");
            double balance = scn.nextDouble();
            try {
                long accountNumber = generate_AccountNumber();
                PreparedStatement pstmt = conn.prepareStatement(insertQuery);
                pstmt.setLong(1, accountNumber);
                pstmt.setString(2, fullName);
                pstmt.setString(3, email);
                pstmt.setDouble(4, balance);
                pstmt.setString(5, securityPin);
                int rowsAffected = pstmt.executeUpdate();
                if (rowsAffected > 0) {
                    System.out.println("Account created successfully!");
                    System.out.println("Your account number is: " + accountNumber);
                    return accountNumber;
                } else {
                    System.out.println("Account creation failed. Please try again.");
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } else {
            System.out.println("An account already exists for this email.");
        }
        return 0;
    }

    public long get_AccountNumber(String email) {
        // Retrieve the account number associated with the given email from the database
        String query = "SELECT account_number FROM accounts WHERE email = ?";
        try {
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getLong("account_number");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public long generate_AccountNumber() {
        // Generate a random 10-digit account number
        try {
            PreparedStatement pstmt = conn.prepareStatement("SELECT MAX(account_number) FROM accounts");
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getLong(1) + 1;
            } else {
                return 1000700L; // Starting account number if no accounts exist
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public boolean account_Exists(long accountNumber) {
        // Check if the account number exists in the database
        String checkQuery = "SELECT * FROM accounts WHERE account_number = ?";
        try {
            PreparedStatement pstmt = conn.prepareStatement(checkQuery);
            pstmt.setLong(1, accountNumber);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
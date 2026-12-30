import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class AccountManager {
    Connection conn;
    Scanner scn;

    public AccountManager(Connection conn, Scanner scn) {
        this.conn = conn;
        this.scn = scn;
        // Implementation for users class
    }

    public void Credit_Money(Long Account_number) {
        // Implementation for crediting money to an account
        scn.nextLine(); // Consume the newline character
        System.out.print("Enter the amount to credit: ");
        double amount = scn.nextDouble();
        try {
            conn.setAutoCommit(false);
            if (Account_number != 0) {
                PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM accounts WHERE account_number = ?");
                pstmt.setLong(1, Account_number);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    // Double currentBalance = rs.getDouble("balance");
                    String Credit_Query = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";
                    PreparedStatement pstmt2 = conn.prepareStatement(Credit_Query);
                    pstmt2.setDouble(1, amount);
                    pstmt2.setLong(2, Account_number);
                    int rowsAffected = pstmt2.executeUpdate();
                    if (rowsAffected > 0) {
                        System.out.println("Rs " + amount + " credited successfully!");
                        conn.commit();
                        conn.setAutoCommit(true);
                        return;
                    } else {
                        conn.rollback();
                        System.out.println("Invalid security pin. Transaction failed.");
                        conn.setAutoCommit(true);
                    }
                } else {
                    System.out.println("Account not found. Transaction failed.");
                }
            } else {
                System.out.println("Invalid account number. Transaction failed.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void Debit_Money(Long Account_number) {
        // Implementation for Debiting money from an account
        scn.nextLine(); // Consume the newline character
        System.out.print("Enter the amount to debit: ");
        double amount = scn.nextDouble();
        System.out.print("Enter your security pin: ");
        String securityPin = scn.next();
        try {
            conn.setAutoCommit(false);
            if (Account_number != 0) {
                PreparedStatement pstmt = conn
                        .prepareStatement("SELECT * FROM accounts WHERE account_number = ? AND security_pin = ?");
                pstmt.setLong(1, Account_number);
                pstmt.setString(2, securityPin);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    Double currentBalance = rs.getDouble("balance");
                    if (amount <= currentBalance) {
                        String Credit_Query = "UPDATE accounts SET balance = balance - ? WHERE account_number = ? AND security_pin = ?";
                        PreparedStatement pstmt2 = conn.prepareStatement(Credit_Query);
                        pstmt2.setDouble(1, amount);
                        pstmt2.setLong(2, Account_number);
                        pstmt2.setString(3, securityPin);
                        int rowsAffected = pstmt2.executeUpdate();
                        if (rowsAffected > 0) {
                            System.out.println("Rs " + amount + " debited successfully!");
                            conn.commit();
                            conn.setAutoCommit(true);
                            return;
                        } else {
                            conn.rollback();
                            System.out.println("Invalid security pin. Transaction failed.");
                            conn.setAutoCommit(true);
                        }
                    } else {
                        System.out.println("Insufficient balance. Transaction failed.");
                    }
                } else {
                    System.out.println("Account not found. Transaction failed.");
                }
            } else {
                System.out.println("Invalid account number. Transaction failed.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void Check_Balance(Long accountNumber) {
        // Implementation for checking balance of an account
        scn.nextLine();
        System.out.print("Enter your security pin: ");
        String securityPin = scn.next();
        try {
            conn.setAutoCommit(false);
            PreparedStatement pstmt = conn
                    .prepareStatement("SELECT balance FROM accounts WHERE account_number = ? AND security_pin = ?");
            pstmt.setLong(1, accountNumber);
            pstmt.setString(2, securityPin);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Double currentBalance = rs.getDouble("balance");
                System.out.println("Your current balance is: Rs " + currentBalance);
                conn.commit();
                conn.setAutoCommit(true);
                return;
            } else {
                System.out.println("Account not found. Transaction failed.");
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void Transfer_Money(Long Sender_Account_Number) {
        // Implementation for transferring money from one account to another
        scn.nextLine(); // Consume the newline character
        System.out.print("Enter security pin: for account number " + Sender_Account_Number + ": ");
        String securityPin = scn.next();
        System.out.print("Enter the recipient's account number: ");
        Long Reciever_Account_Number = scn.nextLong();
        System.out.print("Enter the amount to transfer: ");
        Double amount = scn.nextDouble();
        try {
            conn.setAutoCommit(false);
            PreparedStatement pstmt = conn
                    .prepareStatement("SELECT * FROM accounts WHERE account_number = ? AND security_pin = ?");
            pstmt.setLong(1, Sender_Account_Number);
            pstmt.setString(2, securityPin);
            ResultSet rs = pstmt.executeQuery();
            PreparedStatement pstmt2 = conn.prepareStatement("SELECT * FROM accounts WHERE account_number = ?");
            pstmt2.setLong(1, Reciever_Account_Number);
            ResultSet rs2 = pstmt2.executeQuery();
            String Receiver_Full_Name = null;
            if (rs2.next()) {
                Receiver_Full_Name = rs2.getString("full_name");
            }
            if (rs.next()) {
                // Proceed with the transfer logic
                Double currentBalance = rs.getDouble("balance");
                if (amount <= currentBalance) {
                    String debitQuery = "UPDATE accounts SET balance = balance - ? WHERE account_number = ?";
                    String creditQuery = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";
                    PreparedStatement debitStmt = conn.prepareStatement(debitQuery);
                    PreparedStatement creditStmt = conn.prepareStatement(creditQuery);
                    debitStmt.setDouble(1, amount);
                    debitStmt.setLong(2, Sender_Account_Number);
                    creditStmt.setDouble(1, amount);
                    creditStmt.setLong(2, Reciever_Account_Number);
                    int rowsAffectedSender = debitStmt.executeUpdate();
                    int rowsAffectedReceiver = creditStmt.executeUpdate();
                    Thread.sleep(1000); // Sleep for 1 second to simulate processing time
                    if (rowsAffectedSender > 0 && rowsAffectedReceiver > 0) {
                        System.out.println("Rs " + amount + " transferred successfully from account no. - '"+ Sender_Account_Number + "' (" + rs.getString("full_name") + ")" + " to account no. - '" + Reciever_Account_Number + "' (" + Receiver_Full_Name + ")");
                        conn.commit();
                        conn.setAutoCommit(true);
                        return;
                    } else {
                        conn.rollback();
                        System.out.println("Transfer failed. Please check the recipient's account number.");
                        conn.setAutoCommit(true);
                    }
                } else {
                    System.out.println("Insufficient balance. Transfer failed.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Transfer failed. Please check the recipient's account number.");
            e.printStackTrace();
        } catch (InterruptedException e) {
            System.out.println("Transfer interrupted. Please try again.");
            e.printStackTrace();
        }
    }
}

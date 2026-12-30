import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Scanner;

public class BankingApp {
    // Banking Management System
    // Enter your database connection details before use
    private static final String url = "";
    private static final String username = "";
    private static final String password = "";

    public static void main(String[] args) throws ClassNotFoundException, SQLException {
        Scanner scn = new Scanner(System.in);
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        try {
            Connection conn = DriverManager.getConnection(url, username, password);
            users user = new users(conn, scn);
            AccountManager accountManager = new AccountManager(conn, scn);
            Accounts account = new Accounts(conn, scn);
            String Email;
            long Account_Number;
            while (true) {
                System.out.println("Welcome to the Banking System");
                System.out.println("1. Create Account");
                System.out.println("2. Login");
                System.out.println("3. Exit");
                System.out.print("Enter your choice: ");
                int choice = scn.nextInt();
                switch (choice) {
                    case 1:
                        user.register(conn, scn, account);
                        break;
                    case 2:
                        Email = user.login(conn, scn);
                        if (Email != null) {
                            System.out.println("Welcome, " + Email);
                            if (account.account_Exists(account.get_AccountNumber(Email))) {
                                Account_Number = account.get_AccountNumber(Email);
                                int choice2 = 0;
                                while (choice2 != 5) {
                                    System.out.println("1. Deposit");
                                    System.out.println("2. Withdraw");
                                    System.out.println("3. Check Balance");
                                    System.out.println("4. Transfer Funds");
                                    System.out.println("5. Logout");
                                    System.out.print("Enter your choice: ");
                                    choice2 = scn.nextInt();
                                    switch (choice2) {
                                        case 1:
                                            accountManager.Credit_Money(Account_Number);
                                            break;
                                        case 2:
                                            accountManager.Debit_Money(Account_Number);
                                            break;
                                        case 3:
                                            accountManager.Check_Balance(Account_Number);
                                            break;
                                        case 4:
                                            accountManager.Transfer_Money(Account_Number);
                                            break;
                                        case 5:
                                            System.out.println("Logging out...");
                                            break;
                                        default:
                                            System.out.println("Invalid choice. Please try again.");
                                            break;
                                    }
                                }
                            } else {
                                System.out.println("No account found for this user. Please create an account first.");
                            }
                        }
                        break;
                    case 3:
                        System.out.println("Thank you for using the Banking System.");
                        System.exit(0);
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

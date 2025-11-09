import java.sql.*;
import java.util.Scanner;

public class TransitionHandling {
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/account";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "0000";

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (Exception e) {
            System.out.println("Driver load error: " + e.getMessage());
        }

        try (Connection connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
             Scanner input = new Scanner(System.in)) {

            connection.setAutoCommit(false);

            String debitQuery = "UPDATE transition_account SET balance = balance - ? WHERE account_number = ?";
            String creditQuery = "UPDATE transition_account SET balance = balance + ? WHERE account_number = ?";

            PreparedStatement debitStmt = connection.prepareStatement(debitQuery);
            PreparedStatement creditStmt = connection.prepareStatement(creditQuery);

            System.out.print("Enter amount to transfer: ");
            double amount = input.nextDouble();

            System.out.print("Enter your (sender) account number: ");
            int senderAccount = input.nextInt();

            System.out.print("Enter receiver account number: ");
            int receiverAccount = input.nextInt();

            // Check balance before transaction
            double currentBalance = getCurrentBalance(connection, senderAccount);

            if (currentBalance == 0) {
                System.out.println("Transaction failed ❌ - No balance available.");
                connection.rollback();
                return;
            }

            if (amount > currentBalance) {
                System.out.println("Transaction failed ❌ - Insufficient balance.");
                connection.rollback();
                return;
            }

            debitStmt.setDouble(1, amount);
            debitStmt.setInt(2, senderAccount);
            creditStmt.setDouble(1, amount);
            creditStmt.setInt(2, receiverAccount);

            int debitRows = debitStmt.executeUpdate();
            int creditRows = creditStmt.executeUpdate();

            if (debitRows > 0 && creditRows > 0) {
                connection.commit();
                System.out.println("✅ Transaction successful!");
            } else {
                connection.rollback();
                System.out.println("❌ Transaction failed (no rows updated).");
            }

        } catch (Exception e) {
            System.out.println("Transaction error: " + e.getMessage());
        }
    }

    private static double getCurrentBalance(Connection connection, int accountNumber) {
        String query = "SELECT balance FROM transition_account WHERE account_number = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, accountNumber);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                double balance = rs.getDouble("balance");
                System.out.println("Current balance: " + balance);
                return balance;
            } else {
                System.out.println("Account not found!");
                return 0;
            }
        } catch (SQLException e) {
            System.out.println("Balance check error: " + e.getMessage());
            return 0;
        }
    }
}

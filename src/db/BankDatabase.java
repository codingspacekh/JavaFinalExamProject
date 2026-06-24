package db;

import model.Account;
import model.Transaction;
import model.TransactionType;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * SQLite-backed database holding the "accounts" and "transactions" tables.
 */
public class BankDatabase {

    private static final Path DATA_DIR = Paths.get("data");
    private static final Path DB_FILE = DATA_DIR.resolve("bank.db");

    private final Connection connection;

    public BankDatabase() {
        try {
            Files.createDirectories(DATA_DIR);
        } catch (IOException e) {
            throw new RuntimeException("Unable to create data directory", e);
        }
        try {
            connection = DriverManager.getConnection("jdbc:sqlite:" + DB_FILE);
            createSchema();
        } catch (SQLException e) {
            throw new RuntimeException("Unable to open database", e);
        }
        if (countAccounts() == 0) {
            seedDefaultAccounts();
        }
    }

    private void createSchema() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS accounts (
                        account_number TEXT PRIMARY KEY,
                        password TEXT NOT NULL,
                        account_name TEXT NOT NULL,
                        balance REAL NOT NULL
                    )
                    """);
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS transactions (
                        transaction_id TEXT PRIMARY KEY,
                        account_number TEXT NOT NULL,
                        type TEXT NOT NULL,
                        amount REAL NOT NULL,
                        balance_after REAL NOT NULL,
                        related_account_number TEXT,
                        timestamp TEXT NOT NULL,
                        FOREIGN KEY (account_number) REFERENCES accounts(account_number)
                    )
                    """);
        }
    }

    public Account findAccount(String accountNumber) {
        String sql = "SELECT account_number, password, account_name, balance FROM accounts WHERE account_number = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, accountNumber);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Account(rs.getString("account_number"), rs.getString("password"),
                        rs.getString("account_name"), rs.getDouble("balance"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Unable to read account", e);
        }
    }

    public void saveAccount(Account account) {
        String sql = """
                INSERT INTO accounts (account_number, password, account_name, balance)
                VALUES (?, ?, ?, ?)
                ON CONFLICT(account_number) DO UPDATE SET
                    password = excluded.password,
                    account_name = excluded.account_name,
                    balance = excluded.balance
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, account.getAccountNumber());
            statement.setString(2, account.getPassword());
            statement.setString(3, account.getAccountName());
            statement.setDouble(4, account.getBalance());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Unable to save account", e);
        }
    }

    public void addTransaction(Transaction transaction) {
        String sql = """
                INSERT INTO transactions
                    (transaction_id, account_number, type, amount, balance_after, related_account_number, timestamp)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, transaction.getTransactionId());
            statement.setString(2, transaction.getAccountNumber());
            statement.setString(3, transaction.getType().name());
            statement.setDouble(4, transaction.getAmount());
            statement.setDouble(5, transaction.getBalanceAfter());
            statement.setString(6, transaction.getRelatedAccountNumber());
            statement.setString(7, transaction.getTimestamp().toString());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Unable to save transaction", e);
        }
    }

    public List<Transaction> getTransactionHistory(String accountNumber) {
        String sql = """
                SELECT transaction_id, account_number, type, amount, balance_after, related_account_number, timestamp
                FROM transactions
                WHERE account_number = ?
                ORDER BY timestamp
                """;
        List<Transaction> result = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, accountNumber);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    result.add(new Transaction(
                            rs.getString("transaction_id"),
                            rs.getString("account_number"),
                            TransactionType.valueOf(rs.getString("type")),
                            rs.getDouble("amount"),
                            rs.getDouble("balance_after"),
                            rs.getString("related_account_number"),
                            LocalDateTime.parse(rs.getString("timestamp"))));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Unable to read transactions", e);
        }
        return result;
    }

    private int countAccounts() {
        String sql = "SELECT COUNT(*) FROM accounts";
        try (Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new RuntimeException("Unable to count accounts", e);
        }
    }

    private void seedDefaultAccounts() {
        saveAccount(new Account("100000001", "111111", "Alice Tan", 1000.00));
        saveAccount(new Account("100000002", "222222", "Bob Lee", 500.00));
    }
}

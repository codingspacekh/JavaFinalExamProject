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
            // TODO: Handle find account by accountNumber
            // Step1: set the accountNumber to the statement
            statement.setString(1, accountNumber);
            try (ResultSet rs = statement.executeQuery())  {
                if (!rs.next()) {
                    return null;
                }
                return new Account(
                            rs.getString("account_number"),
                            rs.getString("password"),
                            rs.getString("account_name"),
                            rs.getDouble("balance")
                        );
            }
            // Step2: try to get the ResultSet by execute the query
            //      Step2.a: check if there is no next result, if yes then return null
            //      Step2.b: return the account object from the result set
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
        // TODO: handle save account
        // Step1: try the PreparedStatement of the above SQL
        //      Step1.a: set the data to the statement in order: accountNumber, password, accountName, balance
        //      Step1.b: execute the update on statement
        // Step2: catch the SQLException
        //      Step2.a: throw the RuntimeException: unable to save account
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, account.getAccountNumber());
            statement.setString(2, account.getPassword());
            statement.setString(3, account.getAccountName());
            statement.setDouble(4, account.getBalance());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Unable to save account");
        }
    }

    public void addTransaction(Transaction transaction) {
        String sql = """
                INSERT INTO transactions
                    (transaction_id, account_number, type, amount, balance_after, related_account_number, timestamp)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        // TODO: Handle add transaction
        // Step1: try the PreparedStatement of the above SQL
        //      Step1.a: set the data to the statement in order: transactionId, accountUmber, transactionType, amount, balanceAfter, relatedAccountNumber, timestamp
        //      Step1.b: execute the update on statement
        // Step2: catch the SQLException
        //      Step2.a: throw the RuntimeException: unable to save transaction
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
        // TODO: Handle transaction history
        // Step0: Prepared a result list
        List<Transaction> result = new ArrayList<>();
        // Step1: try the PreparedStatement of the above SQL
        //      Step1.a: set the data to the statement in order: accountNumber
        //      Step1.b: try to get the result set by executing the statement
        //          // Loop through the result set to add each result to the result list
        //          Step1.a.i: while there is next result
        //          Step1.a.ii: get the data from the result set by its field name and add it to the result list
        //
        // Step2: catch the SQLException
        //      Step2.a: throw the RuntimeException: unable to save account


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
        saveAccount(new Account("100000001", "111111", "John Doe", 1000.00));
        saveAccount(new Account("100000002", "222222", "Jane Doe", 500.00));
    }
}

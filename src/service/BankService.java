package service;

import db.BankDatabase;
import model.Account;
import model.Transaction;
import model.TransactionType;

import java.time.LocalDateTime;
import java.util.UUID;

public class BankService {

    private final BankDatabase database;

    public BankService(BankDatabase database) {
        this.database = database;
    }

    public Account login(String accountNumber, String password) {
        Account account = database.findAccount(accountNumber);
        if (account == null || !account.getPassword().equals(password)) {
            throw new BankException("Invalid account number or password.");
        }
        return account;
    }

    public void deposit(Account account, double amount) {
        validateAmount(amount);
        account.setBalance(account.getBalance() + amount);
        database.saveAccount(account);
        recordTransaction(account.getAccountNumber(), TransactionType.DEPOSIT, amount, account.getBalance(), null);
    }

    public void withdraw(Account account, double amount) {
        validateAmount(amount);
        if (amount > account.getBalance()) {
            throw new BankException("Insufficient funds.");
        }
        account.setBalance(account.getBalance() - amount);
        database.saveAccount(account);
        recordTransaction(account.getAccountNumber(), TransactionType.WITHDRAW, amount, account.getBalance(), null);
    }

    public void transfer(Account from, String toAccountNumber, double amount) {
        validateAmount(amount);
        if (toAccountNumber.equals(from.getAccountNumber())) {
            throw new BankException("Cannot transfer to the same account.");
        }
        Account to = database.findAccount(toAccountNumber);
        if (to == null) {
            throw new BankException("Destination account not found.");
        }
        if (amount > from.getBalance()) {
            throw new BankException("Insufficient funds.");
        }
        from.setBalance(from.getBalance() - amount);
        to.setBalance(to.getBalance() + amount);
        database.saveAccount(from);
        database.saveAccount(to);
        recordTransaction(from.getAccountNumber(), TransactionType.TRANSFER_OUT, amount, from.getBalance(), toAccountNumber);
        recordTransaction(to.getAccountNumber(), TransactionType.TRANSFER_IN, amount, to.getBalance(), from.getAccountNumber());
    }

    private void validateAmount(double amount) {
        if (amount <= 0) {
            throw new BankException("Amount must be greater than zero.");
        }
    }

    private void recordTransaction(String accountNumber, TransactionType type, double amount,
                                    double balanceAfter, String relatedAccountNumber) {
        Transaction transaction = new Transaction(UUID.randomUUID().toString(), accountNumber, type,
                amount, balanceAfter, relatedAccountNumber, LocalDateTime.now());
        database.addTransaction(transaction);
    }
}

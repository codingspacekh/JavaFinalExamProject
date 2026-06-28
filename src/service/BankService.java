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
    public Account login(String accountNumber, String password) {
        // TODO: Handle login
        // Step1: find the account object from the given account number and password
        Account account = database.findAccount(accountNumber);
        // Step2: check if the account is null or password is not matched then throw the bank exception
        // "Invalid account number or password"
        if (account == null || !account.getPassword().equals(password)) {
            throw new BankException("Invalid account number or password");
        }
        // Step3: update return null to return account
//        return null;
        return account;
    }


    public void deposit(Account account, double amount) {
        // TODO: Handle deposit
        // Step1: validate the given amount
        validateAmount(amount);
        // Step2: update the balance of the given account
        account.setBalance(account.getBalance() + amount);
        // Step3: save the account into the database
        database.saveAccount(account);
        // Step4: record transaction
        recordTransaction(account.getAccountNumber(), TransactionType.DEPOSIT, amount, account.getBalance(), null);
    }

    public void withdraw(Account account, double amount) {
        // TODO: Handle withdraw
        // Step1: validate the amount
        validateAmount(amount);
        // Step2: check whether the withdrawal amount is greater than the balance in the account
        //      if yes then throw the BankException: Insufficient balance
        if (amount > account.getBalance()) {
            throw new BankException("in sufficient balance");
        }
        // Step3: deduct the amount from the balance
        account.setBalance(account.getBalance() - amount);
        // Step4: save the account into the database
        database.saveAccount(account);
        // Step5: record transaction
        recordTransaction(account.getAccountNumber(), TransactionType.WITHDRAW, amount, account.getBalance(), null);

    }

    public void transfer(Account from, String toAccountNumber, double amount) {
        // TODO: Transfer money to another account
        // Step1: validate the amount
        validateAmount(amount);
        // Step2: check whether the money is transferred to the same account number if yes
        //      then throw the BankException: Cannot transfer to the same account
        if (toAccountNumber.equals(from.getAccountNumber())) {
            throw new BankException("Cannot transfer to the same account");
        }
        // Step3: get the toAccount from the toAccountNumber
        Account toAccount = database.findAccount(toAccountNumber);
        // Step4: check if the toAccount is null, if yes
        //      then throw the BankException: Destination account not found
        if (toAccount == null) {
            throw new BankException("Destination account not found");
        }
        // Step5: check if the amount to be transferred is greater than the balance of the from account, if yes
        //      then throw the BankException: Insufficient funds
        if (amount > from.getBalance()) {
            throw new BankException("Insufficient funds");
        }
        // Step6: deduct the transfer amount from the balance of original account
        from.setBalance(from.getBalance() - amount);
        database.saveAccount(from);
        // Step7: add the transfer amount to the destination account
        toAccount.setBalance(toAccount.getBalance() + amount);
        database.saveAccount(toAccount);
        // Step8: record the transaction from the original account
        recordTransaction(from.getAccountNumber(), TransactionType.TRANSFER_OUT, amount, from.getBalance(), toAccountNumber);
        // Step9: record the transaction to the destination account
        recordTransaction(toAccountNumber, TransactionType.TRANSFER_IN, amount, toAccount.getBalance(), from.getAccountNumber());

    }
}

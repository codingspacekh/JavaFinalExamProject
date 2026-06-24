package model;

public class Account {

    private final String accountNumber;
    private String password;
    private String accountName;
    private double balance;

    public Account(String accountNumber, String password, String accountName, double balance) {
        this.accountNumber = accountNumber;
        this.password = password;
        this.accountName = accountName;
        this.balance = balance;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getAccountName() {
        return accountName;
    }

    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }
}

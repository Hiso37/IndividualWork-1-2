package BankingSystem.core;


import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/*
 Абстрактний базовий рахунок.
 Підтримує: валюту, повну історію транзакцій, статус active/closed.
*/

public abstract class BankAccount implements Serializable, Transactable {

    private static final long serialVersionUID = 1L;

    protected String   accountId;
    protected Client   client;
    protected double   balance;
    protected Currency currency;
    protected boolean  active = true;

    protected static double bankFunds = 0;

    private final List<Transaction> history = new ArrayList<>();

    public BankAccount(Client client, double initialDeposit,
                       String accountId, Currency currency) {
        if (initialDeposit < 0)
            throw new BankException("Initial deposit cannot be negative");
        this.client    = client;
        this.balance   = initialDeposit;
        this.accountId = accountId;
        this.currency  = currency;
        if (initialDeposit > 0)
            record(TransactionType.DEPOSIT, initialDeposit, "Initial deposit");
    }

    // Спільні операції

    @Override
    public void deposit(double amount) {
        checkActive();
        if (amount <= 0) throw new BankException("Deposit must be positive");
        balance += amount;
        record(TransactionType.DEPOSIT, amount, "Deposit");
        notify(String.format("[%s] + %.2f %s deposited | Balance: %.2f",
                accountId, amount, currency.getCode(), balance));
    }

    @Override
    public void transfer(BankAccount target, double amount) {
        checkActive();
        if (target == null) throw new BankException("Target account is null");
        if (amount <= 0)    throw new BankException("Amount must be positive");

        double fee   = amount * getTransferFeeRate();
        double total = amount + fee;
        if (total > balance) throw new BankException("Insufficient funds for transfer");

        this.balance   -= total;
        target.balance += amount;
        bankFunds      += fee;

        record(TransactionType.TRANSFER_OUT, total,
                String.format("→ %s (fee %.2f)", target.accountId, fee));
        target.record(TransactionType.TRANSFER_IN, amount,
                "← " + this.accountId);

        notify(String.format("[%s] → %s | %.2f %s (fee %.2f)",
                accountId, target.accountId, amount, currency.getCode(), fee));
    }

    public void closeAccount() {
        if (balance > 0)
            throw new BankException("Withdraw remaining balance before closing");
        active = false;
        notify("[" + accountId + "] Account closed.");
    }

    // Абстрактні методи

    public abstract void applyMonthlyFee();
    public abstract void applyInterest();
    protected abstract double getTransferFeeRate();

    // Допоміжні

    protected void checkActive() {
        if (!active) throw new BankException("Account " + accountId + " is closed");
    }

    protected void record(TransactionType type, double amount, String note) {
        history.add(new Transaction(type, amount, balance, currency, note));
    }

    protected void notify(String msg) {
        client.addNotification(NotificationType.TRANSACTION, msg);
    }

    // Геттери

    public double   getBalance()   { return balance; }
    public String   getAccountId() { return accountId; }
    public Client   getClient()    { return client; }
    public Currency getCurrency()  { return currency; }
    public boolean  isActive()     { return active; }
    public String   getOwnerName() { return client.getFullName(); }

    public List<Transaction> getHistory() {
        return Collections.unmodifiableList(history);
    }

    public static double getBankFunds()            { return bankFunds; }
    public static void   setBankFunds(double funds){ bankFunds = funds; }

    @Override
    public String toString() {
        return String.format("[%s] %-22s | %10.2f %s | %s | %s",
                accountId, client.getFullName(), balance,
                currency.getCode(), getClass().getSimpleName(),
                active ? "ACTIVE" : "CLOSED");
    }
}

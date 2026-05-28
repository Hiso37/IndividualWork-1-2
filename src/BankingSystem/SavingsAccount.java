package BankingSystem.core;


public class SavingsAccount extends BankAccount {

    private static final long serialVersionUID = 1L;

    private static double interestRate  = 0.05;  // 5% річних
    private static final double WITHDRAW_FEE = 0.015;
    private static final double TRANSFER_FEE = 0.010;
    private static final double MONTHLY_FEE  = 3.0;

    public SavingsAccount(Client client, double initialDeposit,
                          String accountId, Currency currency) {
        super(client, initialDeposit, accountId, currency);
    }

    @Override
    public void withdraw(double amount) {
        checkActive();
        if (amount <= 0) throw new BankException("Withdraw must be positive");
        double fee   = amount * WITHDRAW_FEE;
        double total = amount + fee;
        if (total > balance) throw new BankException("Insufficient funds");
        balance   -= total;
        bankFunds += fee;
        record(TransactionType.WITHDRAWAL, total,
                String.format("Withdraw %.2f (fee %.2f)", amount, fee));
        notify(String.format("[%s] - %.2f %s | Balance: %.2f",
                accountId, total, currency.getCode(), balance));
    }

    @Override
    public void applyMonthlyFee() {
        checkActive();
        if (MONTHLY_FEE > balance)
            throw new BankException("Insufficient balance for monthly fee");
        balance   -= MONTHLY_FEE;
        bankFunds += MONTHLY_FEE;
        record(TransactionType.FEE, MONTHLY_FEE, "Monthly service fee");
    }

    @Override
    public void applyInterest() {
        checkActive();
        double interest = balance * interestRate / 12;
        if (interest > bankFunds)
            throw new BankException("Bank has no funds to pay interest");
        balance   += interest;
        bankFunds -= interest;
        record(TransactionType.INTEREST, interest,
                String.format("Interest %.0f%%/yr", interestRate * 100));
    }

    @Override
    protected double getTransferFeeRate() { return TRANSFER_FEE; }

    public static void setInterestRate(double rate) {
        if (rate < 0) throw new BankException("Rate cannot be negative");
        interestRate = rate;
    }
}

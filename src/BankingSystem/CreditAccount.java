package BankingSystem.core;


public class CreditAccount extends BankAccount {

    private static final long serialVersionUID = 1L;

    private final double creditLimit;
    private static double debtInterestRate = 0.18;
    private static final double WITHDRAW_FEE = 0.025;
    private static final double TRANSFER_FEE = 0.015;
    private static final double MONTHLY_FEE  = 8.0;

    public CreditAccount(Client client, double initialDeposit,
                         String accountId, Currency currency, double creditLimit) {
        super(client, initialDeposit, accountId, currency);
        if (creditLimit < 0) throw new BankException("Credit limit cannot be negative");
        this.creditLimit = creditLimit;
    }

    @Override
    public void withdraw(double amount) {
        checkActive();
        if (amount <= 0) throw new BankException("Withdraw must be positive");
        double fee   = amount * WITHDRAW_FEE;
        double total = amount + fee;
        if (total > balance + creditLimit)
            throw new BankException("Exceeds credit limit of " + creditLimit);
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
        if (MONTHLY_FEE > balance + creditLimit)
            throw new BankException("Cannot apply monthly fee — limit reached");
        balance   -= MONTHLY_FEE;
        bankFunds += MONTHLY_FEE;
        record(TransactionType.FEE, MONTHLY_FEE, "Monthly service fee");
    }

    @Override
    public void applyInterest() {
        checkActive();
        if (balance >= 0) return;
        double debt     = Math.abs(balance);
        double interest = debt * debtInterestRate / 12;
        balance   -= interest;
        bankFunds += interest;
        record(TransactionType.FEE, interest,
                String.format("Debt interest %.0f%%/yr on %.2f", debtInterestRate * 100, debt));
        notify(String.format("[%s] Debt interest charged: %.2f %s",
                accountId, interest, currency.getCode()));
    }

    @Override
    protected double getTransferFeeRate() { return TRANSFER_FEE; }

    public double getCreditLimit() { return creditLimit; }

    public static void setDebtInterestRate(double rate) {
        if (rate < 0) throw new BankException("Rate cannot be negative");
        debtInterestRate = rate;
    }
}

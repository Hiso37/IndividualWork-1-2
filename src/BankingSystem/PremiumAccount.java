package BankingSystem.core;


public class PremiumAccount extends BankAccount {

    private static final long serialVersionUID = 1L;

    private final String personalManager;
    private static double interestRate  = 0.08;
    private static final double TRANSFER_FEE = 0.005;
    private static final double MONTHLY_FEE  = 15.0;
    private static final double MIN_BALANCE  = 1000.0;

    public PremiumAccount(Client client, double initialDeposit,
                          String accountId, Currency currency,
                          String personalManager) {
        super(client, initialDeposit, accountId, currency);
        if (initialDeposit < MIN_BALANCE)
            throw new BankException(
                    "Premium requires minimum deposit of " + MIN_BALANCE);
        this.personalManager = personalManager;
    }

    @Override
    public void withdraw(double amount) {
        checkActive();
        if (amount <= 0) throw new BankException("Withdraw must be positive");
        if (balance - amount < MIN_BALANCE)
            throw new BankException(
                    "Premium must maintain minimum balance of " + MIN_BALANCE);
        balance -= amount;
        record(TransactionType.WITHDRAWAL, amount, "Withdraw (no fee — premium)");
        notify(String.format("[%s] - %.2f %s | Balance: %.2f",
                accountId, amount, currency.getCode(), balance));
    }

    @Override
    public void applyMonthlyFee() {
        checkActive();
        if (balance - MONTHLY_FEE < MIN_BALANCE)
            throw new BankException("Insufficient balance for monthly fee");
        balance   -= MONTHLY_FEE;
        bankFunds += MONTHLY_FEE;
        record(TransactionType.FEE, MONTHLY_FEE, "Monthly premium fee");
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
                String.format("Premium interest %.0f%%/yr", interestRate * 100));
    }

    @Override
    protected double getTransferFeeRate() { return TRANSFER_FEE; }

    public String getPersonalManager() { return personalManager; }

    public static void setInterestRate(double rate) {
        if (rate < 0) throw new BankException("Rate cannot be negative");
        interestRate = rate;
    }
}

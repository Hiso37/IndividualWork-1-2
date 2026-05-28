package BankingSystem.core;


import java.io.Serializable;
import java.time.LocalDate;

/*
Абстрактний клас кредиту.
Підкласи: MortgageLoan, ZeroInterestLoan.
*/

public abstract class Loan implements Serializable {

    private static final long serialVersionUID = 1L;

    protected final String      loanId;
    protected final Client      client;
    protected final BankAccount linkedAccount;
    protected final double      principal;         // сума кредиту
    protected       double      remainingDebt;
    protected       double      interestRate;      // річна ставка
    protected final int         termMonths;
    protected final LocalDate   startDate;
    protected       boolean     active = true;

    public Loan(String loanId, Client client, BankAccount linkedAccount,
                double principal, double interestRate, int termMonths) {
        if (principal <= 0)    throw new BankException("Principal must be positive");
        if (termMonths <= 0)   throw new BankException("Term must be positive");
        if (interestRate < 0)  throw new BankException("Rate cannot be negative");

        this.loanId         = loanId;
        this.client         = client;
        this.linkedAccount  = linkedAccount;
        this.principal      = principal;
        this.remainingDebt  = principal;
        this.interestRate   = interestRate;
        this.termMonths     = termMonths;
        this.startDate      = LocalDate.now();

        // Зараховуємо кошти на рахунок клієнта
        linkedAccount.deposit(principal);
        linkedAccount.getClient().addNotification(NotificationType.LOAN,
                String.format("[%s] Loan disbursed: %.2f | Rate: %.1f%% | Term: %d mo.",
                        loanId, principal, interestRate * 100, termMonths));
    }

    // Щомісячний платіж

    public abstract double calculateMonthlyPayment();

    public void makePayment(double amount) {
        if (!active) throw new BankException("Loan " + loanId + " is already repaid");
        if (amount <= 0) throw new BankException("Payment must be positive");
        if (amount > linkedAccount.getBalance())
            throw new BankException("Insufficient balance for loan payment");

        linkedAccount.withdraw(amount);
        remainingDebt = Math.max(0, remainingDebt - amount);

        client.addNotification(NotificationType.LOAN,
                String.format("[%s] Payment: %.2f | Remaining debt: %.2f",
                        loanId, amount, remainingDebt));

        if (remainingDebt == 0) {
            active = false;
            client.updateCreditScore(+30);   // підвищуємо рейтинг при погашенні
            client.addNotification(NotificationType.LOAN,
                    "[" + loanId + "] Loan fully repaid! Credit score +30.");
        }
    }

    // Геттери

    public String    getLoanId()       { return loanId; }
    public double    getPrincipal()    { return principal; }
    public double    getRemainingDebt(){ return remainingDebt; }
    public double    getInterestRate() { return interestRate; }
    public int       getTermMonths()   { return termMonths; }
    public boolean   isActive()        { return active; }
    public LocalDate getStartDate()    { return startDate; }

    @Override
    public String toString() {
        return String.format("[%s] %s | principal=%.2f | debt=%.2f | rate=%.1f%% | %d mo | %s",
                loanId, getClass().getSimpleName(), principal, remainingDebt,
                interestRate * 100, termMonths, active ? "ACTIVE" : "REPAID");
    }
}

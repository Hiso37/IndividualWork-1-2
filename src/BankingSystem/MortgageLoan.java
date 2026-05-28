package BankingSystem.core;


/*
 Іпотечний кредит.
 Вимоги: кредитний рейтинг ≥ 650, вік 21–65, зайнятість.
 Ставка: 7% річних. Термін до 360 місяців (30 років).
 Розрахунок платежу: формула ануїтету.
*/

public class MortgageLoan extends Loan {

    private static final long serialVersionUID = 1L;
    private static final double DEFAULT_RATE = 0.07;
    private static final int    MAX_TERM     = 360;

    private final String propertyAddress;

    public MortgageLoan(String loanId, Client client, BankAccount linkedAccount,
                        double principal, int termMonths, String propertyAddress) {
        super(loanId, client, linkedAccount, principal, DEFAULT_RATE, termMonths);

        if (!client.isEligibleForMortgage())
            throw new BankException(
                    "Client is not eligible for mortgage " +
                            "(requires score ≥ 650, age 21–65, employed)");

        if (termMonths > MAX_TERM)
            throw new BankException("Mortgage term cannot exceed " + MAX_TERM + " months");

        this.propertyAddress = propertyAddress;
    }

    /*
     Ануїтетний платіж: M = P * [r(1+r)^n] / [(1+r)^n - 1]
     де r = місячна ставка, n = кількість місяців
    */

    @Override
    public double calculateMonthlyPayment() {
        double r  = interestRate / 12;
        double pn = Math.pow(1 + r, termMonths);
        return principal * r * pn / (pn - 1);
    }

    public String getPropertyAddress() { return propertyAddress; }

    @Override
    public String toString() {
        return super.toString() + String.format(
                " | property='%s' | monthly=%.2f", propertyAddress, calculateMonthlyPayment());
    }
}

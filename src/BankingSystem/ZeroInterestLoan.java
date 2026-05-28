package BankingSystem.core;


/*
 Безвідсотковий кредит:
 Вимоги: кредитний рейтинг ≥ 720, мінімум 2 рахунки в банку.
 Ставка: 0%. Максимальна сума: 50 000. Термін до 36 місяців.
*/

public class ZeroInterestLoan extends Loan {

    private static final long   serialVersionUID = 1L;
    private static final double MAX_AMOUNT       = 50_000.0;
    private static final int    MAX_TERM         = 36;
    private static final String PURPOSE_MIN_LEN  = "10";

    private final String purpose;

    public ZeroInterestLoan(String loanId, Client client, BankAccount linkedAccount,
                            double principal, int termMonths, String purpose) {
        super(loanId, client, linkedAccount, principal, 0.0, termMonths);

        if (!client.isEligibleForZeroInterestLoan())
            throw new BankException(
                    "Client is not eligible for zero-interest loan " +
                            "(requires score ≥ 720 and ≥ 2 accounts)");

        if (principal > MAX_AMOUNT)
            throw new BankException(
                    "Zero-interest loan cannot exceed " + MAX_AMOUNT);

        if (termMonths > MAX_TERM)
            throw new BankException(
                    "Zero-interest loan term cannot exceed " + MAX_TERM + " months");

        if (purpose == null || purpose.length() < 10)
            throw new BankException("Please provide a purpose (min 10 chars)");

        this.purpose = purpose;
    }

    // Рівномірний платіж: сума / термін (ставка 0%)


    @Override
    public double calculateMonthlyPayment() {
        return principal / termMonths;
    }

    public String getPurpose() { return purpose; }

    @Override
    public String toString() {
        return super.toString() + String.format(
                " | purpose='%s' | monthly=%.2f", purpose, calculateMonthlyPayment());
    }
}

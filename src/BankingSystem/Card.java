package BankingSystem.core;


import java.io.Serializable;
import java.time.YearMonth;
import java.util.Random;

/*
 Банківська картка.
 Номер картки генерується за алгоритмом Луна (Luhn / ISO 7812).
 PIN зберігається як хеш.
 Підтримує: CVV, термін дії, денний/місячний ліміт, статус.
*/

public class Card implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum Status   { ACTIVE, BLOCKED, EXPIRED }
    public enum CardType { DEBIT, CREDIT, VIRTUAL }

    private final String      cardNumber;
    private final String      cvv;
    private final YearMonth   expiryDate;
    private final CardType    cardType;
    private final BankAccount linkedAccount;
    private final String      cardholderName;

    private Status status = Status.ACTIVE;
    private double dailyLimit;
    private double monthlyLimit;
    private double usedToday     = 0;
    private double usedThisMonth = 0;
    private int    pinHash;

    private static final Random RNG = new Random();

    public Card(BankAccount linkedAccount, CardType cardType,
                double dailyLimit, double monthlyLimit, String pin) {
        this.linkedAccount  = linkedAccount;
        this.cardType       = cardType;
        this.cardholderName = linkedAccount.getOwnerName().toUpperCase();
        this.cardNumber     = generateLuhnNumber(cardType);
        this.cvv            = String.format("%03d", RNG.nextInt(1000));
        this.expiryDate     = YearMonth.now().plusYears(4);
        this.dailyLimit     = dailyLimit;
        this.monthlyLimit   = monthlyLimit;
        setPin(pin);
    }

    // Luhn-генерація номера картки

    private String generateLuhnNumber(CardType type) {
        int[] d = new int[16];
        d[0] = (type == CardType.CREDIT) ? 5 : 4;   // 4=Visa-like, 5=MC-like
        for (int i = 1; i < 15; i++) d[i] = RNG.nextInt(10);
        d[15] = luhnCheck(d);
        StringBuilder sb = new StringBuilder();
        for (int x : d) sb.append(x);
        return sb.toString();
    }

    private int luhnCheck(int[] digits) {
        int sum = 0;
        for (int i = 0; i < 15; i++) {
            int v = digits[i];
            if (i % 2 == 0) { v *= 2; if (v > 9) v -= 9; }
            sum += v;
        }
        return (10 - (sum % 10)) % 10;
    }


    public void pay(double amount, String pin) {
        verifyStatus();
        verifyPin(pin);
        if (amount <= 0)              throw new BankException("Amount must be positive");
        if (usedToday + amount > dailyLimit)
            throw new BankException(String.format(
                    "Daily limit exceeded (used %.2f / %.2f)", usedToday, dailyLimit));
        if (usedThisMonth + amount > monthlyLimit)
            throw new BankException(String.format(
                    "Monthly limit exceeded (used %.2f / %.2f)", usedThisMonth, monthlyLimit));

        linkedAccount.withdraw(amount); // списуємо з рахунку
        usedToday     += amount;
        usedThisMonth += amount;

        // Додаємо запис у транзакції рахунку

        linkedAccount.getClient().addNotification(
                NotificationType.CARD,
                String.format("Card *%s paid %.2f | Daily left: %.2f",
                        getLast4(), amount, dailyLimit - usedToday));
    }


    public void block()  {
        status = Status.BLOCKED;
        linkedAccount.getClient().addNotification(
                NotificationType.CARD,
                "Card *" + getLast4() + " BLOCKED.");
    }

    public void unblock() {
        if (isExpired()) throw new BankException("Cannot unblock an expired card");
        status = Status.ACTIVE;
    }

    private boolean isExpired() {
        return YearMonth.now().isAfter(expiryDate);
    }

    private void verifyStatus() {
        if (isExpired()) { status = Status.EXPIRED; }
        if (status == Status.BLOCKED) throw new BankException("Card is BLOCKED");
        if (status == Status.EXPIRED) throw new BankException("Card is EXPIRED");
    }


    public void setPin(String pin) {
        if (pin == null || !pin.matches("\\d{4}"))
            throw new BankException("PIN must be exactly 4 digits");
        this.pinHash = pin.hashCode();
    }

    public void verifyPin(String pin) {
        if (pin == null || pin.hashCode() != pinHash)
            throw new BankException("Incorrect PIN");
    }

    public void changePin(String oldPin, String newPin) {
        verifyPin(oldPin);
        setPin(newPin);
    }


    public void resetDailyUsage()   { usedToday     = 0; }
    public void resetMonthlyUsage() { usedThisMonth = 0; }
    public void setDailyLimit(double l)   { dailyLimit   = l; }
    public void setMonthlyLimit(double l) { monthlyLimit = l; }

    // Getters

    public String      getLast4()        { return cardNumber.substring(12); }
    public String      getMasked()       { return "**** **** **** " + getLast4(); }
    public String      getCardNumber()   { return cardNumber; }
    public String      getCvv()          { return cvv; }
    public YearMonth   getExpiryDate()   { return expiryDate; }
    public CardType    getCardType()     { return cardType; }
    public Status      getStatus()       { return status; }
    public String      getCardholder()   { return cardholderName; }
    public double      getDailyLimit()   { return dailyLimit; }
    public double      getMonthlyLimit() { return monthlyLimit; }
    public double      getUsedToday()    { return usedToday; }
    public BankAccount getLinkedAccount(){ return linkedAccount; }

    @Override
    public String toString() {
        return String.format("Card{%s | %s | holder='%s' | exp=%s | %s | daily=%.0f/%.0f}",
                getMasked(), cardType, cardholderName,
                expiryDate, status, usedToday, dailyLimit);
    }
}

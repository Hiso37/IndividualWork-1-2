package BankingSystem.core;


import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final TransactionType type;
    private final double          amount;
    private final double          balanceAfter;
    private final Currency        currency;
    private final String          note;
    private final LocalDateTime   timestamp;

    public Transaction(TransactionType type, double amount,
                       double balanceAfter, Currency currency, String note) {
        this.type         = type;
        this.amount       = amount;
        this.balanceAfter = balanceAfter;
        this.currency     = currency;
        this.note         = note;
        this.timestamp    = LocalDateTime.now();
    }

    public TransactionType getType()         { return type; }
    public double          getAmount()       { return amount; }
    public double          getBalanceAfter() { return balanceAfter; }
    public Currency        getCurrency()     { return currency; }
    public String          getNote()         { return note; }
    public LocalDateTime   getTimestamp()    { return timestamp; }

    @Override
    public String toString() {
        return String.format("%s | %-17s | %+10.2f %s | balance: %10.2f | %s",
                timestamp.format(FMT), type, amount,
                currency.getCode(), balanceAfter, note);
    }
}

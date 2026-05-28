package BankingSystem.core;

public enum Currency {
    UAH("₴", "UAH"),
    USD("$", "USD"),
    EUR("€", "EUR"),
    GBP("£", "GBP"),
    PLN("zł", "PLN");

    private final String symbol;
    private final String code;

    Currency(String symbol, String code) {
        this.symbol = symbol;
        this.code   = code;
    }

    public String getSymbol() { return symbol; }
    public String getCode()   { return code; }

    @Override
    public String toString()  { return code + " " + symbol; }
}

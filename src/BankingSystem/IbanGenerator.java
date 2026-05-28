package BankingSystem.core;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class IbanGenerator {

    private static final Random RNG = new Random();

    private static final Map<String, String> COUNTRY_CODES = new HashMap<>();
    static {
        COUNTRY_CODES.put("Ukraine",        "UA");
        COUNTRY_CODES.put("Germany",        "DE");
        COUNTRY_CODES.put("Poland",         "PL");
        COUNTRY_CODES.put("France",         "FR");
        COUNTRY_CODES.put("United Kingdom", "GB");
        COUNTRY_CODES.put("USA",            "US");
    }

    public static String generate(String country) {
        String cc       = COUNTRY_CODES.getOrDefault(country, "UA");
        String bankCode = String.format("%06d", RNG.nextInt(1_000_000));
        StringBuilder acc = new StringBuilder();
        for (int i = 0; i < 19; i++) acc.append(RNG.nextInt(10));
        String bban   = bankCode + acc;
        String check  = computeCheckDigits(cc, bban);
        return cc + check + bban;
    }

    private static String computeCheckDigits(String cc, String bban) {
        String rearranged = bban + cc + "00";
        StringBuilder numeric = new StringBuilder();
        for (char c : rearranged.toCharArray()) {
            if (Character.isLetter(c)) numeric.append(c - 'A' + 10);
            else                       numeric.append(c);
        }
        int remainder   = new BigInteger(numeric.toString()).mod(BigInteger.valueOf(97)).intValue();
        int checkDigits = 98 - remainder;
        return String.format("%02d", checkDigits);
    }
}

package kz.regullar.shortener.util;

public class Base62Encoder {

    private static final String ALPHABET =
            "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final int BASE = 62;

    public static String encode(long number) {
        if (number == 0) {
            return "0";
        }

        StringBuilder sb = new StringBuilder();
        while (number != 0) {
            int remainder = (int) Long.remainderUnsigned(number, BASE);
            sb.append(ALPHABET.charAt(remainder));
            number = Long.divideUnsigned(number, BASE);
        }
        return sb.reverse().toString();
    }

    public static long decode(String encoded) {
        long result = 0;
        for (int i = 0; i < encoded.length(); i++) {
            char ch = encoded.charAt(i);
            int digit = ALPHABET.indexOf(ch);
            if (digit == -1) {
                throw new IllegalArgumentException(
                        "Недопустимый символ Base62: '" + ch + "'");
            }
            result = result * BASE + digit;
        }
        return result;
    }
}
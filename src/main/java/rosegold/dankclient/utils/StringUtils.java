package rosegold.dankclient.utils;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;

public class StringUtils {
    private static final String[] moneySuffixes = {"", "k","M","B","T","Qd","Qt","Sx","Sp","O","N"};

    public static String removeFormatting(String input) {
        return input.replaceAll("§[0-9a-fk-or]", "");
    }

    public static String millisecondFormatTime(long milliseconds) {
        long second = (milliseconds / 1000) % 60;
        long minute = (milliseconds / (1000 * 60)) % 60;
        long hour = (milliseconds / (1000 * 60 * 60)) % 24;

        return String.format("%02d:%02d:%02d", hour, minute, second);
    }

    public static String truncateNumber(String string) {
        if (string.length() < 4) return string;

        String leadingDigits = string.substring(0, (string.length() - 1) % 3 + 1);
        String suffix = moneySuffixes[(string.length() - 1) / 3];

        if (string.length() % 3 == 0) {
            return leadingDigits + suffix;
        }

        char[] decimalDigits = string.substring((string.length() - 1) % 3 + 1, 3).toCharArray();
        StringBuilder decimalDigitsTrimmed = new StringBuilder();

        for (char ch : decimalDigits) {
            if (ch == '0') break;
            decimalDigitsTrimmed.append(ch);
        }

        if (decimalDigitsTrimmed.length() == 0) {
            return leadingDigits + suffix;
        }

        return leadingDigits + "." + decimalDigitsTrimmed + suffix;
    }

    public static BigDecimal truncatedToBigDecimal(double decimal, String suffix) {
        int zeroes = Arrays.asList(moneySuffixes).indexOf(suffix) * 3;
        int remainder = (int) Math.round((decimal % 1) * 100);

        if (remainder == 0) {
            return new BigDecimal((int) decimal + String.join("", Collections.nCopies(zeroes, "0")));
        } else {
            return new BigDecimal((int) decimal + "" + remainder + String.join("", Collections.nCopies(zeroes - (int) (Math.floor(Math.log10(remainder)) + 1), "0")));
        }
    }


}

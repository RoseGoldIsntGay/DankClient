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

        int suffixIndex = ((string.length() - 1) / 3);
        int leadingAmount = ((string.length() - 1) % 3) + 1;
        int decimalAmount = 3 - leadingAmount;
        String leadingDigits = string.substring(0, leadingAmount);
        String decimalDigits = trimZeroesRight(string.substring(leadingAmount, leadingAmount + decimalAmount));
        if (decimalDigits == null) return leadingDigits + moneySuffixes[suffixIndex];

        return decimalAmount == 0 ? (
                leadingDigits + moneySuffixes[suffixIndex]
        ) : (
                leadingDigits +
                '.' +
                decimalDigits +
                moneySuffixes[suffixIndex] // apparently this is compiled to a StringBuilder.
                // see: https://stackoverflow.com/questions/1532461/stringbuilder-vs-string-concatenation-in-tostring-in-java
        );
    }

    // if all zeroes returns null instead of empty string
    public static String trimZeroesRight(String string) {
        int index;
        for (index = string.length() - 1; index >= 0 && string.charAt(index) == '0'; index--);
        if (index == string.length() - 1) return string;
        if (index == -1) { return null; } // keep this in mind...
        return string.substring(0, index + 1);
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

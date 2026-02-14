package util;

import java.math.BigDecimal;

public class Validation {
    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static BigDecimal parseMoney(String s) {
        return new BigDecimal(s.trim());
    }

    public static int parseInt(String s) {
        return Integer.parseInt(s.trim());
    }
}

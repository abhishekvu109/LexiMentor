package com.abhi.saarthi.wealth.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Money is stored as BigDecimal; growth maths runs in double and is rounded back to paise.
 */
public final class Money {

    private Money() {
    }

    public static BigDecimal of(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }

    public static double d(BigDecimal value) {
        return value == null ? 0d : value.doubleValue();
    }

    public static BigDecimal nz(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    public static double pct(double part, double whole) {
        return whole == 0 ? 0 : round2(part * 100.0 / whole);
    }

    public static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    /** Indian-grouped rupees for messages, e.g. 1234567.8 -> "\u20B912,34,568". */
    public static String inr(double value) {
        long rounded = Math.round(Math.abs(value));
        String digits = Long.toString(rounded);
        StringBuilder out = new StringBuilder();
        int len = digits.length();
        if (len <= 3) {
            out.append(digits);
        } else {
            String head = digits.substring(0, len - 3);
            String tail = digits.substring(len - 3);
            StringBuilder grouped = new StringBuilder();
            for (int i = head.length(); i > 0; i -= 2) {
                int start = Math.max(0, i - 2);
                grouped.insert(0, head.substring(start, i));
                if (start > 0) grouped.insert(0, ',');
            }
            out.append(grouped).append(',').append(tail);
        }
        return (value < 0 ? "-\u20B9" : "\u20B9") + out;
    }
}

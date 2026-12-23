package com.wallerapp.util;

import java.text.DecimalFormat;

public final class MoneyUtil {
    private MoneyUtil() {
    }

    private static final DecimalFormat YUAN_FORMAT = new DecimalFormat("#,##0.00");

    /** 元字符串 -> 分（long）。解析失败返回 0 */
    public static long toCents(String yuanStr) {
        if (yuanStr == null) {
            return 0;
        }
        String s = yuanStr.trim();
        if (s.isEmpty()) {
            return 0;
        }
        try {
            double v = Double.parseDouble(s);
            return Math.round(v * 100.0);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** 分 -> "1,234.56" 元字符串 */
    public static String formatYuan(long cents) {
        return YUAN_FORMAT.format(cents / 100.0);
    }

    /** 带正负号的金额，如 "+1,234.56" / "-50.00" */
    public static String formatSigned(long cents) {
        String v = YUAN_FORMAT.format(Math.abs(cents) / 100.0);
        return cents >= 0 ? "+" + v : "-" + v;
    }
}

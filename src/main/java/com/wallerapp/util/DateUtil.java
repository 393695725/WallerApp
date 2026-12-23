package com.wallerapp.util;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public final class DateUtil {
    private DateUtil() {
    }

    /** 当前年月，形如 "yyyy-MM" */
    public static String currentYm() {
        Calendar c = Calendar.getInstance();
        return String.format(Locale.US, "%04d-%02d", c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1);
    }

    /** 在 ym 基础上增减月份，返回新的 "yyyy-MM" */
    public static String addMonths(String ym, int delta) {
        int y = Integer.parseInt(ym.substring(0, 4));
        int m = Integer.parseInt(ym.substring(5, 7));
        m += delta;
        while (m > 12) {
            m -= 12;
            y++;
        }
        while (m < 1) {
            m += 12;
            y--;
        }
        return String.format(Locale.US, "%04d-%02d", y, m);
    }

    /** 距今 monthsAgo 个月之前的年月（用于统计时间窗筛选） */
    public static String cutoffYm(int monthsAgo) {
        return addMonths(currentYm(), -monthsAgo);
    }

    /** ym 是否在窗口内：ym >= 窗口起点 */
    public static boolean inWindow(String ym, String windowStartYm) {
        return ym.compareTo(windowStartYm) >= 0;
    }

    /** 月份标签，如 "7月" */
    public static String formatMonthLabel(String ym) {
        int m = Integer.parseInt(ym.substring(5, 7));
        return m + "月";
    }

    /** 年份标签，如 "2026年" */
    public static String formatYearLabel(String ym) {
        return ym.substring(0, 4) + "年";
    }
}

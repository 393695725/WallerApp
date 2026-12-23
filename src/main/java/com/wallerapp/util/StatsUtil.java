package com.wallerapp.util;

import com.wallerapp.data.entity.Account;
import com.wallerapp.data.entity.Category;
import com.wallerapp.data.entity.FlowRecord;
import com.wallerapp.model.StatsResult;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class StatsUtil {
    private StatsUtil() {
    }

    /**
     * 汇总统计结果。
     * @param windowMonths 时间窗（月）。<=0 表示全部。
     */
    public static StatsResult compute(List<FlowRecord> flows, List<Account> accounts,
                                      List<Category> categories, int windowMonths) {
        StatsResult r = new StatsResult();
        String windowStart = windowMonths > 0 ? DateUtil.cutoffYm(windowMonths) : "";

        Map<Long, Category> catMap = new HashMap<>();
        for (Category c : categories) {
            catMap.put(c.id, c);
        }

        // 1) 筛选 + 总收入/总支出
        List<FlowRecord> windowed = new ArrayList<>();
        for (FlowRecord f : flows) {
            if (windowMonths > 0 && f.ym.compareTo(windowStart) < 0) {
                continue;
            }
            windowed.add(f);
            if (f.type == FlowRecord.TYPE_INCOME) {
                r.totalIncome += f.amount;
            } else if (f.type == FlowRecord.TYPE_EXPENSE) {
                r.totalExpense += f.amount;
            }
        }
        r.netWorth = r.totalIncome - r.totalExpense;

        // 2) 收集月份并排序
        List<String> months = new ArrayList<>();
        Map<String, Long> monthIncome = new HashMap<>();
        Map<String, Long> monthExpense = new HashMap<>();
        Map<String, Long> yearNet = new HashMap<>();
        for (FlowRecord f : windowed) {
            if (!months.contains(f.ym)) {
                months.add(f.ym);
            }
            if (f.type == FlowRecord.TYPE_INCOME) {
                monthIncome.put(f.ym, monthIncome.getOrDefault(f.ym, 0L) + f.amount);
            } else if (f.type == FlowRecord.TYPE_EXPENSE) {
                monthExpense.put(f.ym, monthExpense.getOrDefault(f.ym, 0L) + f.amount);
            }
            if (f.type != FlowRecord.TYPE_TRANSFER) {
                String year = f.ym.substring(0, 4);
                yearNet.put(year, yearNet.getOrDefault(year, 0L) + f.signedAmount());
            }
        }
        Collections.sort(months);

        // 3) 每月累计净资产
        float cumulative = 0f;
        for (String ym : months) {
            long inc = monthIncome.getOrDefault(ym, 0L);
            long exp = monthExpense.getOrDefault(ym, 0L);
            cumulative += (inc - exp);
            r.months.add(ym);
            r.monthlyNetWorth.add(cumulative);

            StatsResult.MonthIE mie = new StatsResult.MonthIE();
            mie.ym = ym;
            mie.income = inc;
            mie.expense = exp;
            r.monthIE.add(mie);
        }

        // 年度净资产 = 该年度内（收入-支出）的净增减，按年份升序
        List<String> years = new ArrayList<>(yearNet.keySet());
        Collections.sort(years);
        for (String y : years) {
            r.yearlyNetWorth.put(y, yearNet.get(y) / 100f);
        }

        // 4) 各账户余额（窗口内净流水，含转入/转出）
        long absTotal = 0;
        for (Account a : accounts) {
            long bal = 0;
            for (FlowRecord f : windowed) {
                bal += f.signedAmountFor(a.id);
            }
            StatsResult.AccountBalance ab = new StatsResult.AccountBalance();
            ab.name = a.name;
            ab.balance = bal;
            r.accountList.add(ab);
            absTotal += Math.abs(bal);
        }
        for (StatsResult.AccountBalance ab : r.accountList) {
            ab.pct = absTotal > 0 ? (float) (Math.abs(ab.balance) * 100.0 / absTotal) : 0f;
        }
        Collections.sort(r.accountList, (x, y) -> Long.compare(y.balance, x.balance));

        // 5) 按分类拆分收入/支出
        Map<Long, Long> expCat = new LinkedHashMap<>();
        Map<Long, Long> incCat = new LinkedHashMap<>();
        for (FlowRecord f : windowed) {
            Long cid = f.categoryId;
            if (f.type == FlowRecord.TYPE_EXPENSE) {
                expCat.put(cid, expCat.getOrDefault(cid, 0L) + f.amount);
            } else if (f.type == FlowRecord.TYPE_INCOME) {
                incCat.put(cid, incCat.getOrDefault(cid, 0L) + f.amount);
            }
        }
        r.expenseByCategory = toSlices(expCat, catMap);
        r.incomeByCategory = toSlices(incCat, catMap);

        return r;
    }

    private static List<StatsResult.CategorySlice> toSlices(Map<Long, Long> map, Map<Long, Category> catMap) {
        List<StatsResult.CategorySlice> list = new ArrayList<>();
        List<Map.Entry<Long, Long>> entries = new ArrayList<>(map.entrySet());
        entries.sort((a, b) -> Long.compare(b.getValue(), a.getValue()));
        for (Map.Entry<Long, Long> e : entries) {
            StatsResult.CategorySlice s = new StatsResult.CategorySlice();
            s.categoryId = e.getKey() == null ? -1 : e.getKey();
            s.name = e.getKey() == null ? "未分类" : (catMap.get(e.getKey()) != null ? catMap.get(e.getKey()).name : "未分类");
            s.amount = e.getValue();
            list.add(s);
        }
        return list;
    }
}

package com.wallerapp.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StatsResult {
    public long totalIncome;
    public long totalExpense;
    public long netWorth;

    /** 排序后的年月列表 */
    public List<String> months = new ArrayList<>();
    /** 每月累计净资产（趋势图 / 月度资产图） */
    public List<Float> monthlyNetWorth = new ArrayList<>();
    /** 年 -> 年末累计净资产 */
    public Map<String, Float> yearlyNetWorth = new LinkedHashMap<>();

    public List<AccountBalance> accountList = new ArrayList<>();
    public List<MonthIE> monthIE = new ArrayList<>();

    public List<CategorySlice> expenseByCategory = new ArrayList<>();
    public List<CategorySlice> incomeByCategory = new ArrayList<>();

    public static class AccountBalance {
        public String name;
        public long balance;
        public float pct;
    }

    public static class MonthIE {
        public String ym;
        public long income;
        public long expense;
    }

    public static class CategorySlice {
        public long categoryId;
        public String name;
        public long amount;
    }
}

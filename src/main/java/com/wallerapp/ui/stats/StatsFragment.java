package com.wallerapp.ui.stats;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.wallerapp.R;
import com.wallerapp.data.entity.FlowRecord;
import com.wallerapp.databinding.FragmentStatsBinding;
import com.wallerapp.model.StatsBundle;
import com.wallerapp.model.StatsResult;
import com.wallerapp.util.DateUtil;
import com.wallerapp.util.MoneyUtil;
import com.wallerapp.util.ThemeUtil;
import com.wallerapp.viewmodel.StatsViewModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StatsFragment extends Fragment {
    private static final String PREFS_NAME = "stats_prefs";
    private static final String PREF_WINDOW_POS = "window_pos";
    private static final String PREF_CUSTOM_MONTHS = "custom_months";
    private static final String PREF_FOLLOW_TREND = "follow_trend";
    private static final String PREF_FOLLOW_CAT = "follow_cat";
    private static final String PREF_FOLLOW_ACC_PIE = "follow_acc_pie";
    private static final String PREF_FOLLOW_ACC_LIST = "follow_acc_list";
    private static final String PREF_FOLLOW_YEARLY = "follow_yearly";
    private static final int[] WINDOW_MONTHS = {3, 6, 12, 24, -1, 0};

    private SharedPreferences prefs;
    private int savedWindowPos;
    private int savedCustomMonths;

    private FragmentStatsBinding binding;
    private StatsViewModel vm;
    private StatsResult lastAll;
    private StatsResult lastWindow;
    private int catType = FlowRecord.TYPE_EXPENSE;
    private int textColor;
    private int primaryColor;
    private AmountMarkerView marker;
    private AmountMarkerView pieMarker;
    private int trendMode = 0;  // 0=line, 1=bar
    private int ieMode = 0;     // 0=bar, 1=line
    private int ieFilter = 0;   // 0=all, 1=income, 2=expense

    private int windowMonths = 3;
    private String windowLabel = "";
    // 各模块是否跟随时间范围；false = 显示全部时间
    private boolean followTrend = false;
    private boolean followCatPie = false;
    private boolean followPieAccount = false;
    private boolean followAccountsList = false;
    private boolean followYearly = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentStatsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        vm = new ViewModelProvider(requireActivity()).get(StatsViewModel.class);
        textColor = ThemeUtil.isNight(requireContext()) ? Color.WHITE : Color.DKGRAY;
        primaryColor = ContextCompat.getColor(requireContext(), R.color.primary);
        marker = new AmountMarkerView(requireContext());
        pieMarker = new AmountMarkerView(requireContext(), true);

        prefs = requireActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        savedWindowPos = prefs.getInt(PREF_WINDOW_POS, 0);
        if (savedWindowPos < 0 || savedWindowPos >= WINDOW_MONTHS.length) savedWindowPos = 0;
        savedCustomMonths = prefs.getInt(PREF_CUSTOM_MONTHS, 1);
        followTrend = prefs.getBoolean(PREF_FOLLOW_TREND, false);
        followCatPie = prefs.getBoolean(PREF_FOLLOW_CAT, false);
        followPieAccount = prefs.getBoolean(PREF_FOLLOW_ACC_PIE, false);
        followAccountsList = prefs.getBoolean(PREF_FOLLOW_ACC_LIST, false);
        followYearly = prefs.getBoolean(PREF_FOLLOW_YEARLY, false);

        windowLabel = getString(R.string.window_3m);
        setupWindowSpinner();
        setupCatTypeSpinner();
        setupTrendTypeSpinner();
        setupIESpinners();
        setupFollowSwitches();
        vm.getResult().observe(getViewLifecycleOwner(), this::render);
    }

    /* ========== Spinners ========== */

    private void setupWindowSpinner() {
        final List<String> items = new ArrayList<>();
        items.add(getString(R.string.window_3m));
        items.add(getString(R.string.window_6m));
        items.add(getString(R.string.window_12m));
        items.add(getString(R.string.window_24m));
        items.add(getString(R.string.window_custom));
        items.add(getString(R.string.window_all));
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, items);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinWindow.setAdapter(adapter);
        final int[] months = WINDOW_MONTHS;
        binding.spinWindow.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View v, int pos, long id) {
                int m = months[pos];
                prefs.edit().putInt(PREF_WINDOW_POS, pos).apply();
                if (m == -1) {
                    binding.layoutCustom.setVisibility(View.VISIBLE);
                    applyCustom();
                } else {
                    binding.layoutCustom.setVisibility(View.GONE);
                    windowMonths = m;
                    windowLabel = items.get(pos);
                    vm.setWindow(m);
                    updateRangeRow();
                }
            }
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
        binding.etCustomMonths.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {
                if (binding.layoutCustom.getVisibility() == View.VISIBLE) applyCustom();
            }
        });
        // 恢复上次选择（setText/setSelection 会触发上面的回调完成应用与保存）
        binding.etCustomMonths.setText(String.valueOf(savedCustomMonths));
        binding.spinWindow.setSelection(savedWindowPos);
    }

    private void applyCustom() {
        String t = binding.etCustomMonths.getText().toString().trim();
        int m = 1;
        if (!t.isEmpty()) {
            try { m = Integer.parseInt(t); } catch (NumberFormatException ignored) { m = 1; }
        }
        if (m < 1) m = 1;
        if (m > 12) m = 12;
        prefs.edit().putInt(PREF_CUSTOM_MONTHS, m).apply();
        windowMonths = m;
        windowLabel = getString(R.string.range_custom, m);
        vm.setWindow(m);
        updateRangeRow();
    }

    private void setupCatTypeSpinner() {
        List<String> items = new ArrayList<>();
        items.add(getString(R.string.cat_income));
        items.add(getString(R.string.cat_expense));
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, items);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinCatType.setAdapter(adapter);
        binding.spinCatType.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View v, int pos, long id) {
                catType = pos == 0 ? FlowRecord.TYPE_INCOME : FlowRecord.TYPE_EXPENSE;
                if (lastAll != null) buildCategoryPie(pick(followCatPie));
            }
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
    }

    private void setupTrendTypeSpinner() {
        List<String> items = new ArrayList<>();
        items.add(getString(R.string.chart_type_line));
        items.add(getString(R.string.chart_type_bar));
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, items);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinTrendType.setAdapter(adapter);
        binding.spinTrendType.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View v, int pos, long id) {
                trendMode = pos;
                refreshTrendChart();
            }
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
    }

    private void setupIESpinners() {
        List<String> typeItems = new ArrayList<>();
        typeItems.add(getString(R.string.chart_type_bar));
        typeItems.add(getString(R.string.chart_type_line));
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, typeItems);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinIEType.setAdapter(typeAdapter);

        List<String> filterItems = new ArrayList<>();
        filterItems.add(getString(R.string.ie_filter_all));
        filterItems.add(getString(R.string.ie_filter_income));
        filterItems.add(getString(R.string.ie_filter_expense));
        ArrayAdapter<String> filterAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, filterItems);
        filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinIEFilter.setAdapter(filterAdapter);

        binding.spinIEType.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View v, int pos, long id) {
                ieMode = pos;
                if (lastWindow != null) buildIEChart(lastWindow, makeLabels(lastWindow));
            }
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
        binding.spinIEFilter.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View v, int pos, long id) {
                ieFilter = pos;
                if (lastWindow != null) buildIEChart(lastWindow, makeLabels(lastWindow));
            }
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
    }

    private void setupFollowSwitches() {
        binding.swTrend.setOnCheckedChangeListener((btn, checked) -> {
            followTrend = checked;
            prefs.edit().putBoolean(PREF_FOLLOW_TREND, checked).apply();
            refreshTrendChart();
        });
        binding.swCatPie.setOnCheckedChangeListener((btn, checked) -> {
            followCatPie = checked;
            prefs.edit().putBoolean(PREF_FOLLOW_CAT, checked).apply();
            if (lastAll != null) buildCategoryPie(pick(followCatPie));
        });
        binding.swPieAccount.setOnCheckedChangeListener((btn, checked) -> {
            followPieAccount = checked;
            prefs.edit().putBoolean(PREF_FOLLOW_ACC_PIE, checked).apply();
            if (lastAll != null) buildAccountPie(pick(followPieAccount));
        });
        binding.swAccountsList.setOnCheckedChangeListener((btn, checked) -> {
            followAccountsList = checked;
            prefs.edit().putBoolean(PREF_FOLLOW_ACC_LIST, checked).apply();
            if (lastAll != null) buildAccountsList(pick(followAccountsList));
        });
        binding.swYearly.setOnCheckedChangeListener((btn, checked) -> {
            followYearly = checked;
            prefs.edit().putBoolean(PREF_FOLLOW_YEARLY, checked).apply();
            if (lastAll != null) buildYearly(pick(followYearly));
        });
        // 恢复上次选择（布局默认不勾选；设为 true 时触发上面的回调同步保存）
        binding.swTrend.setChecked(followTrend);
        binding.swCatPie.setChecked(followCatPie);
        binding.swPieAccount.setChecked(followPieAccount);
        binding.swAccountsList.setChecked(followAccountsList);
        binding.swYearly.setChecked(followYearly);
    }

    /* ========== Render ========== */

    private void render(StatsBundle b) {
        if (b == null) return;
        lastAll = b.all;
        lastWindow = b.window;

        // 顶部三张卡片：恒为全部时间
        binding.tvTotalIncome.setText(MoneyUtil.formatYuan(lastAll.totalIncome));
        binding.tvTotalExpense.setText(MoneyUtil.formatYuan(lastAll.totalExpense));
        binding.tvNetWorth.setText(MoneyUtil.formatYuan(lastAll.netWorth));

        // 筛选范围数字行：当前时间范围
        binding.tvRangeIncome.setText(getString(R.string.range_income,
                MoneyUtil.formatYuan(lastWindow.totalIncome)));
        binding.tvRangeExpense.setText(getString(R.string.range_expense,
                MoneyUtil.formatYuan(lastWindow.totalExpense)));
        binding.tvRangeNetWorth.setText(getString(R.string.range_net,
                MoneyUtil.formatYuan(lastWindow.netWorth)));
        updateRangeRow();

        refreshTrendChart();
        buildIEChart(lastWindow, makeLabels(lastWindow)); // 收支图为时间序列，始终跟随范围
        buildCategoryPie(pick(followCatPie));
        buildAccountPie(pick(followPieAccount));
        buildAccountsList(pick(followAccountsList));
        buildYearly(pick(followYearly));
    }

    /** 按开关选择该模块的数据源：勾选=范围，不勾=全部 */
    private StatsResult pick(boolean follow) {
        return follow ? lastWindow : lastAll;
    }

    private void updateRangeRow() {
        if (windowMonths <= 0) {
            binding.tvRangeLabel.setText(R.string.range_all_label);
        } else {
            binding.tvRangeLabel.setText(getString(R.string.range_label, windowLabel));
        }
    }

    private List<String> makeLabels(StatsResult r) {
        List<String> labels = new ArrayList<>();
        for (String ym : r.months) labels.add(DateUtil.formatMonthLabel(ym));
        return labels;
    }

    /** 时间轴始终按时间范围；数值按跟随开关取范围/全部，并按月份对齐 */
    private void refreshTrendChart() {
        if (lastWindow == null) return;
        StatsResult src = pick(followTrend);
        Map<String, Float> valueByYm = new HashMap<>();
        for (int i = 0; i < src.months.size(); i++) {
            valueByYm.put(src.months.get(i), src.monthlyNetWorth.get(i));
        }
        List<Float> values = new ArrayList<>();
        for (String ym : lastWindow.months) {
            Float v = valueByYm.get(ym);
            values.add(v != null ? v : 0f);
        }
        buildTrendChart(values, makeLabels(lastWindow));
    }

    /* ========== Asset Trend (line/bar toggle) ========== */

    private void buildTrendChart(List<Float> values, List<String> labels) {
        boolean isLine = trendMode == 0;
        binding.lineTrend.highlightValue(null);
        binding.barTrend.highlightValue(null);
        binding.lineTrend.setVisibility(isLine ? View.VISIBLE : View.GONE);
        binding.barTrend.setVisibility(isLine ? View.GONE : View.VISIBLE);

        if (isLine) {
            List<Entry> entries = new ArrayList<>();
            for (int i = 0; i < values.size(); i++)
                entries.add(new Entry(i, values.get(i) / 100f));
            LineDataSet ds = new LineDataSet(entries, getString(R.string.net_worth));
            ds.setColor(primaryColor); ds.setLineWidth(2f);
            ds.setDrawCircles(true); ds.setCircleRadius(3f); ds.setCircleColor(primaryColor);
            ds.setDrawValues(true); ds.setValueTextSize(10f); ds.setValueTextColor(textColor);
            ds.setMode(LineDataSet.Mode.LINEAR);
            binding.lineTrend.setData(new LineData(ds));
            styleChartAxes(binding.lineTrend.getXAxis(), labels);
            binding.lineTrend.getDescription().setEnabled(false);
            binding.lineTrend.getLegend().setEnabled(false);
            binding.lineTrend.setMarker(marker);
            binding.lineTrend.setScaleEnabled(true);
            binding.lineTrend.invalidate();
        } else {
            List<BarEntry> entries = new ArrayList<>();
            for (int i = 0; i < values.size(); i++)
                entries.add(new BarEntry(i, values.get(i) / 100f));
            BarDataSet ds = new BarDataSet(entries, getString(R.string.net_worth));
            ds.setColor(primaryColor); ds.setDrawValues(true);
            ds.setValueTextSize(9f); ds.setValueTextColor(textColor);
            binding.barTrend.setData(new BarData(ds));
            styleChartAxes(binding.barTrend.getXAxis(), labels);
            binding.barTrend.getDescription().setEnabled(false);
            binding.barTrend.getLegend().setEnabled(false);
            binding.barTrend.setMarker(marker);
            binding.barTrend.setScaleEnabled(true);
            binding.barTrend.invalidate();
        }
    }

    /* ========== IE Chart (bar/line + filter) ========== */

    private void buildIEChart(StatsResult r, List<String> labels) {
        boolean isLine = ieMode == 1;
        binding.barIE.highlightValue(null);
        binding.lineIE.highlightValue(null);
        binding.barIE.setVisibility(isLine ? View.GONE : View.VISIBLE);
        binding.lineIE.setVisibility(isLine ? View.VISIBLE : View.GONE);

        int incClr = ContextCompat.getColor(requireContext(), R.color.income_color);
        int expClr = ContextCompat.getColor(requireContext(), R.color.expense_color);

        if (isLine) {
            List<LineDataSet> dsets = new ArrayList<>();
            if (ieFilter != 2) {
                List<Entry> incE = new ArrayList<>();
                for (int i = 0; i < r.monthIE.size(); i++)
                    incE.add(new Entry(i, r.monthIE.get(i).income / 100f));
                LineDataSet ids = new LineDataSet(incE, getString(R.string.type_income));
                ids.setColor(incClr); ids.setLineWidth(2f); ids.setDrawCircles(true);
                ids.setCircleRadius(3f); ids.setCircleColor(incClr);
                ids.setDrawValues(true); ids.setValueTextSize(9f); ids.setValueTextColor(textColor);
                ids.setMode(LineDataSet.Mode.LINEAR);
                dsets.add(ids);
            }
            if (ieFilter != 1) {
                List<Entry> expE = new ArrayList<>();
                for (int i = 0; i < r.monthIE.size(); i++)
                    expE.add(new Entry(i, r.monthIE.get(i).expense / 100f));
                LineDataSet eds = new LineDataSet(expE, getString(R.string.type_expense));
                eds.setColor(expClr); eds.setLineWidth(2f); eds.setDrawCircles(true);
                eds.setCircleRadius(3f); eds.setCircleColor(expClr);
                eds.setDrawValues(true); eds.setValueTextSize(9f); eds.setValueTextColor(textColor);
                eds.setMode(LineDataSet.Mode.LINEAR);
                dsets.add(eds);
            }
            binding.lineIE.setData(new LineData(dsets.toArray(new LineDataSet[0])));
            styleChartAxes(binding.lineIE.getXAxis(), labels);
            binding.lineIE.getDescription().setEnabled(false);
            Legend ieLineLegend = binding.lineIE.getLegend();
            ieLineLegend.setTextColor(textColor);
            ieLineLegend.setVerticalAlignment(Legend.LegendVerticalAlignment.TOP);
            ieLineLegend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
            ieLineLegend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
            ieLineLegend.setDrawInside(false);
            binding.lineIE.setMarker(marker);
            binding.lineIE.setScaleEnabled(true);
            binding.lineIE.invalidate();
        } else {
            if (ieFilter == 1 || ieFilter == 0) {
                List<BarEntry> inc = new ArrayList<>();
                for (int i = 0; i < r.monthIE.size(); i++) inc.add(new BarEntry(i, r.monthIE.get(i).income / 100f));
                BarDataSet iset = new BarDataSet(inc, getString(R.string.type_income));
                iset.setColor(incClr); iset.setDrawValues(false);
                if (ieFilter == 1) { binding.barIE.setData(new BarData(iset)); }
            }
            if (ieFilter == 2 || ieFilter == 0) {
                List<BarEntry> exp = new ArrayList<>();
                for (int i = 0; i < r.monthIE.size(); i++) exp.add(new BarEntry(i, r.monthIE.get(i).expense / 100f));
                BarDataSet eset = new BarDataSet(exp, getString(R.string.type_expense));
                eset.setColor(expClr); eset.setDrawValues(false);
                if (ieFilter == 2) { binding.barIE.setData(new BarData(eset)); }
            }
            if (ieFilter == 0) {
                List<BarEntry> inc = new ArrayList<>(), exp = new ArrayList<>();
                for (int i = 0; i < r.monthIE.size(); i++) {
                    inc.add(new BarEntry(i, r.monthIE.get(i).income / 100f));
                    exp.add(new BarEntry(i, r.monthIE.get(i).expense / 100f));
                }
                BarDataSet iset = new BarDataSet(inc, getString(R.string.type_income));
                iset.setColor(incClr); iset.setDrawValues(false);
                BarDataSet eset = new BarDataSet(exp, getString(R.string.type_expense));
                eset.setColor(expClr); eset.setDrawValues(false);
                BarData data = new BarData(iset, eset);
                float bw = 0.45f; data.setBarWidth(bw);
                binding.barIE.setData(data);
                binding.barIE.groupBars(0f, 0.08f, 0.02f);
            }
            styleChartAxes(binding.barIE.getXAxis(), labels);
            binding.barIE.getXAxis().setAxisMinimum(0f);
            binding.barIE.getXAxis().setAxisMaximum(labels.size());
            binding.barIE.getDescription().setEnabled(false);
            Legend ieBarLegend = binding.barIE.getLegend();
            ieBarLegend.setTextColor(textColor);
            ieBarLegend.setVerticalAlignment(Legend.LegendVerticalAlignment.TOP);
            ieBarLegend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
            ieBarLegend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
            ieBarLegend.setDrawInside(false);
            binding.barIE.setMarker(marker);
            binding.barIE.setScaleEnabled(true);
            binding.barIE.invalidate();
        }
    }

    private void buildAccountPie(StatsResult r) {
        binding.pieAccount.highlightValue(null);
        List<PieEntry> entries = new ArrayList<>();
        for (StatsResult.AccountBalance ab : r.accountList)
            if (ab.balance > 0) entries.add(new PieEntry(ab.balance / 100f, ab.name));
        if (entries.isEmpty()) {
            binding.pieAccount.clear();
            binding.pieAccount.setNoDataText(getString(R.string.empty_records));
            binding.pieAccount.invalidate();
            return;
        }
        PieDataSet ds = new PieDataSet(entries, "");
        ds.setColors(chartColors());
        ds.setValueTextColor(textColor);
        ds.setDrawValues(false);
        ds.setSliceSpace(2f);
        PieData pieData = new PieData(ds);
        pieData.setDrawValues(false);
        binding.pieAccount.setData(pieData);
        // 环形（Donut）样式
        binding.pieAccount.setDrawHoleEnabled(true);
        binding.pieAccount.setHoleRadius(50f);
        binding.pieAccount.setTransparentCircleRadius(52f);
        binding.pieAccount.setDrawEntryLabels(false);
        binding.pieAccount.setMarker(pieMarker);
        binding.pieAccount.setUsePercentValues(false);
        binding.pieAccount.getDescription().setEnabled(false);
        Legend accLegend = binding.pieAccount.getLegend();
        accLegend.setEnabled(true);
        accLegend.setTextColor(textColor);
        accLegend.setVerticalAlignment(Legend.LegendVerticalAlignment.TOP);
        accLegend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        accLegend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        accLegend.setDrawInside(false);
        accLegend.setWordWrapEnabled(true);
        binding.pieAccount.invalidate();
    }

    private void buildAccountsList(StatsResult r) {
        binding.containerAccounts.removeAllViews();
        for (StatsResult.AccountBalance ab : r.accountList) {
            TextView tv = new TextView(requireContext());
            tv.setPadding(0,4,0,4);
            tv.setText(ab.name + "：" + MoneyUtil.formatYuan(ab.balance)
                    + " (" + String.format("%.1f", ab.pct) + "%)");
            tv.setTextColor(textColor);
            binding.containerAccounts.addView(tv);
        }
    }

    private void buildCategoryPie(StatsResult r) {
        binding.pieCategory.highlightValue(null);
        List<StatsResult.CategorySlice> slices = catType == FlowRecord.TYPE_EXPENSE
                ? r.expenseByCategory : r.incomeByCategory;
        List<PieEntry> entries = new ArrayList<>();
        for (StatsResult.CategorySlice s : slices) entries.add(new PieEntry(s.amount / 100f, s.name));
        if (entries.isEmpty()) {
            binding.pieCategory.clear();
            binding.pieCategory.setNoDataText(getString(R.string.empty_records));
            binding.pieCategory.invalidate(); return;
        }
        PieDataSet ds = new PieDataSet(entries, "");
        ds.setColors(chartColors());
        ds.setValueTextColor(textColor);
        ds.setDrawValues(false);
        ds.setSliceSpace(2f);
        PieData pieData = new PieData(ds);
        pieData.setDrawValues(false);
        binding.pieCategory.setData(pieData);
        // 环形（Donut）样式
        binding.pieCategory.setDrawHoleEnabled(true);
        binding.pieCategory.setHoleRadius(50f);
        binding.pieCategory.setTransparentCircleRadius(52f);
        binding.pieCategory.setDrawEntryLabels(false);
        binding.pieCategory.setMarker(pieMarker);
        binding.pieCategory.setUsePercentValues(false);
        binding.pieCategory.getDescription().setEnabled(false);
        Legend catLegend = binding.pieCategory.getLegend();
        catLegend.setEnabled(true);
        catLegend.setTextColor(textColor);
        catLegend.setVerticalAlignment(Legend.LegendVerticalAlignment.TOP);
        catLegend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        catLegend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        catLegend.setDrawInside(false);
        catLegend.setWordWrapEnabled(true);
        binding.pieCategory.invalidate();
    }

    private void buildYearly(StatsResult r) {
        binding.containerYearly.removeAllViews();
        for (Map.Entry<String, Float> e : r.yearlyNetWorth.entrySet()) {
            TextView tv = new TextView(requireContext());
            tv.setPadding(0,4,0,4);
            tv.setText(e.getKey() + "年：" + MoneyUtil.formatYuan((long)(e.getValue()*100)));
            tv.setTextColor(textColor);
            binding.containerYearly.addView(tv);
        }
    }

    private void styleChartAxes(XAxis xAxis, List<String> labels) {
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setTextColor(textColor);
        xAxis.setDrawGridLines(false);
    }

    private List<Integer> chartColors() {
        List<Integer> c = new ArrayList<>();
        c.add(ContextCompat.getColor(requireContext(), R.color.chart_1));
        c.add(ContextCompat.getColor(requireContext(), R.color.chart_2));
        c.add(ContextCompat.getColor(requireContext(), R.color.chart_3));
        c.add(ContextCompat.getColor(requireContext(), R.color.chart_4));
        c.add(ContextCompat.getColor(requireContext(), R.color.chart_5));
        c.add(ContextCompat.getColor(requireContext(), R.color.chart_6));
        c.add(ContextCompat.getColor(requireContext(), R.color.chart_7));
        c.add(ContextCompat.getColor(requireContext(), R.color.chart_8));
        return c;
    }
}

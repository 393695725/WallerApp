package com.wallerapp.model;

/**
 * 统计页的两份结果：
 * - all    ：全部时间（不受时间窗影响）
 * - window ：当前时间范围
 */
public class StatsBundle {
    public final StatsResult all;
    public final StatsResult window;

    public StatsBundle(StatsResult all, StatsResult window) {
        this.all = all;
        this.window = window;
    }
}

package com.wallerapp.ui.stats;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.widget.TextView;

import com.github.mikephil.charting.charts.Chart;
import com.github.mikephil.charting.components.MarkerView;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.highlight.Highlight;
import com.github.mikephil.charting.utils.MPPointF;
import com.wallerapp.R;
import com.wallerapp.util.MoneyUtil;

/** 点击图表数据点时显示的悬浮提示，展示金额（元） */
public class AmountMarkerView extends MarkerView {
    private final TextView tv;
    private final boolean withConnector;
    private float mPosX, mPosY;
    private final Paint linePaint;

    public AmountMarkerView(Context context) {
        this(context, false);
    }

    public AmountMarkerView(Context context, boolean withConnector) {
        super(context, R.layout.marker_amount);
        tv = findViewById(R.id.tvContent);
        this.withConnector = withConnector;
        linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        linePaint.setColor(0xFF607D8B);
        linePaint.setStrokeWidth(2f);
    }

    @Override
    public void refreshContent(Entry e, Highlight highlight) {
        float yuan = e.getY(); // 图表中存的是元
        String name;
        if (e instanceof PieEntry) {
            name = ((PieEntry) e).getLabel();
        } else if (e.getData() != null) {
            name = e.getData().toString();
        } else {
            name = "";
        }
        String amount = MoneyUtil.formatYuan((long) (yuan * 100));
        if (name == null || name.isEmpty()) {
            tv.setText(amount);
        } else {
            tv.setText(name + "\n" + amount);
        }
        super.refreshContent(e, highlight);
    }

    @Override
    public void draw(Canvas canvas, float posX, float posY) {
        if (withConnector) {
            mPosX = posX;
            mPosY = posY;
            MPPointF off = getOffset();
            float bx = posX + off.x;
            float by = posY + off.y;
            // 从数据点画一条引线指向气泡
            canvas.drawLine(posX, posY, bx + getWidth() / 2f, by + getHeight() / 2f, linePaint);
        }
        super.draw(canvas, posX, posY);
    }

    @Override
    public MPPointF getOffset() {
        if (!withConnector) {
            return new MPPointF(-getWidth() / 2f, -getHeight());
        }
        float w = getWidth();
        float h = getHeight();
        Chart chart = getChartView();
        if (chart == null) {
            return new MPPointF(-w / 2f, -h);
        }
        float cw = chart.getWidth();
        float ch = chart.getHeight();
        // 固定放在右上角空白区域（留 4dp 边距），不遮挡饼图
        float targetX = cw - w - 8f;
        float targetY = 6f;
        return new MPPointF(targetX - mPosX, targetY - mPosY);
    }
}

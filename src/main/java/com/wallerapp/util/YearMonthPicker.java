package com.wallerapp.util;

import android.content.Context;
import android.text.format.DateFormat;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.NumberPicker;

import androidx.appcompat.app.AlertDialog;

import com.wallerapp.R;

import java.util.Locale;

public final class YearMonthPicker {
    private YearMonthPicker() {
    }

    public interface OnPick {
        void onPick(String ym);
    }

    public static void show(Context context, String currentYm, OnPick callback) {
        int curY = Integer.parseInt(currentYm.substring(0, 4));
        int curM = Integer.parseInt(currentYm.substring(5, 7));

        NumberPicker yearPicker = new NumberPicker(context);
        NumberPicker monthPicker = new NumberPicker(context);
        yearPicker.setMinValue(2000);
        yearPicker.setMaxValue(2100);
        yearPicker.setValue(curY);
        monthPicker.setMinValue(1);
        monthPicker.setMaxValue(12);
        monthPicker.setValue(curM);

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setGravity(Gravity.CENTER);
        root.addView(yearPicker);
        root.addView(monthPicker);

        new AlertDialog.Builder(context)
                .setTitle(R.string.label_ym)
                .setView(root)
                .setPositiveButton(R.string.confirm, (dialog, which) ->
                        callback.onPick(String.format(Locale.US, "%04d-%02d",
                                yearPicker.getValue(), monthPicker.getValue())))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}

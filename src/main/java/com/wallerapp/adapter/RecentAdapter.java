package com.wallerapp.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.wallerapp.R;
import com.wallerapp.data.entity.FlowRecord;
import com.wallerapp.util.MoneyUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RecentAdapter extends RecyclerView.Adapter<RecentAdapter.VH> {
    private List<FlowRecord> items = new ArrayList<>();
    private Map<Long, String> accountNames = new HashMap<>();
    private Map<Long, String> categoryNames = new HashMap<>();

    public void setData(List<FlowRecord> list, Map<Long, String> acc, Map<Long, String> cat) {
        this.items = list != null ? list : new ArrayList<>();
        this.accountNames = acc != null ? acc : new HashMap<>();
        this.categoryNames = cat != null ? cat : new HashMap<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recent, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        FlowRecord r = items.get(position);
        boolean transfer = r.type == FlowRecord.TYPE_TRANSFER;
        boolean income = r.type == FlowRecord.TYPE_INCOME;
        int color = transfer ? R.color.net_color
                : (income ? R.color.income_color : R.color.expense_color);

        Context ctx = h.itemView.getContext();
        if (transfer) {
            h.tvType.setText(R.string.type_transfer);
        } else {
            h.tvType.setText(income ? R.string.type_income : R.string.type_expense);
        }
        h.tvType.setTextColor(ContextCompat.getColor(ctx, color));

        if (transfer) {
            h.tvAmount.setText("¥" + MoneyUtil.formatYuan(r.amount));
        } else {
            h.tvAmount.setText(MoneyUtil.formatSigned(r.signedAmount()));
        }
        h.tvAmount.setTextColor(ContextCompat.getColor(ctx, color));

        h.tvAccount.setText(accountNames.getOrDefault(r.accountId, "?"));

        String catName = r.categoryId == null ? "" : categoryNames.getOrDefault(r.categoryId, "");
        if (transfer && r.toAccountId != null) {
            h.tvCategory.setVisibility(View.VISIBLE);
            h.tvCategory.setText("→ " + accountNames.getOrDefault(r.toAccountId, "?"));
        } else if (catName.isEmpty()) {
            h.tvCategory.setVisibility(View.GONE);
        } else {
            h.tvCategory.setVisibility(View.VISIBLE);
            h.tvCategory.setText(catName);
        }

        h.tvYm.setText(r.ym);

        if (r.note == null || r.note.isEmpty()) {
            h.rowNote.setVisibility(View.GONE);
        } else {
            h.rowNote.setVisibility(View.VISIBLE);
            h.tvNote.setText(r.note);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvType, tvAmount, tvAccount, tvCategory, tvYm, tvNote;
        LinearLayout rowNote;

        VH(View v) {
            super(v);
            tvType = v.findViewById(R.id.tvType);
            tvAmount = v.findViewById(R.id.tvAmount);
            tvAccount = v.findViewById(R.id.tvAccount);
            tvCategory = v.findViewById(R.id.tvCategory);
            tvYm = v.findViewById(R.id.tvYm);
            tvNote = v.findViewById(R.id.tvNote);
            rowNote = v.findViewById(R.id.rowNote);
        }
    }
}

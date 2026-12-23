package com.wallerapp.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.wallerapp.R;
import com.wallerapp.data.entity.FlowRecord;
import com.wallerapp.util.MoneyUtil;

import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RecordAdapter extends RecyclerView.Adapter<RecordAdapter.VH> {
    public interface OnActionListener {
        void onEdit(FlowRecord record);
        void onDelete(FlowRecord record);
    }

    private List<FlowRecord> items = new ArrayList<>();
    private Map<Long, String> accountNames = new HashMap<>();
    private Map<Long, String> categoryNames = new HashMap<>();
    private OnActionListener listener;

    public void setData(List<FlowRecord> list, Map<Long, String> acc, Map<Long, String> cat) {
        this.items = list != null ? list : new ArrayList<>();
        this.accountNames = acc != null ? acc : new HashMap<>();
        this.categoryNames = cat != null ? cat : new HashMap<>();
        notifyDataSetChanged();
    }

    public void setListener(OnActionListener l) {
        this.listener = l;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_record, parent, false);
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

        // 主行数据
        h.tvYm.setText(r.ym);
        h.tvAccount.setText(accountNames.getOrDefault(r.accountId, "?"));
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

        // 子行：分类（转账时显示转入账户）
        String catName = r.categoryId == null ? "未分类"
                : categoryNames.getOrDefault(r.categoryId, "未分类");
        h.tvCategory.setText(transfer && r.toAccountId != null
                ? "→ " + accountNames.getOrDefault(r.toAccountId, "?")
                : catName);

        // 子行：备注（缩进，非空时显示）
        if (r.note == null || r.note.isEmpty()) {
            h.rowNote.setVisibility(View.GONE);
        } else {
            h.rowNote.setVisibility(View.VISIBLE);
            h.tvNote.setText(r.note);
        }

        if (listener != null) {
            if (transfer) {
                h.btnEdit.setVisibility(View.GONE);
            } else {
                h.btnEdit.setVisibility(View.VISIBLE);
                h.btnEdit.setOnClickListener(v -> listener.onEdit(r));
            }
            h.btnDelete.setOnClickListener(v -> listener.onDelete(r));
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvYm, tvAccount, tvType, tvAmount, tvCategory, tvNote;
        ImageButton btnEdit, btnDelete;
        LinearLayout rowNote;

        VH(View v) {
            super(v);
            tvYm = v.findViewById(R.id.tvYm);
            tvAccount = v.findViewById(R.id.tvAccount);
            tvType = v.findViewById(R.id.tvType);
            tvAmount = v.findViewById(R.id.tvAmount);
            tvCategory = v.findViewById(R.id.tvCategory);
            tvNote = v.findViewById(R.id.tvNote);
            btnEdit = v.findViewById(R.id.btnEdit);
            btnDelete = v.findViewById(R.id.btnDelete);
            rowNote = v.findViewById(R.id.rowNote);
        }
    }
}

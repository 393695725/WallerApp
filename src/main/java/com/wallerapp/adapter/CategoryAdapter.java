package com.wallerapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.wallerapp.R;
import com.wallerapp.data.entity.Category;

import java.util.ArrayList;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.VH> {
    public interface OnAction {
        void onEdit(Category category);

        void onDelete(Category category);
    }

    private List<Category> items = new ArrayList<>();
    private OnAction listener;

    public void setData(List<Category> list) {
        this.items = list != null ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setListener(OnAction l) {
        this.listener = l;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Category c = items.get(position);
        h.tvName.setText(c.name);
        int typeStr = c.type == Category.TYPE_INCOME ? R.string.cat_type_income
                : c.type == Category.TYPE_EXPENSE ? R.string.cat_type_expense : R.string.cat_type_both;
        h.tvType.setText(typeStr);
        h.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(c);
        });
        h.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(c);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvType;
        View btnEdit, btnDelete;

        VH(View v) {
            super(v);
            tvName = v.findViewById(R.id.tvName);
            tvType = v.findViewById(R.id.tvType);
            btnEdit = v.findViewById(R.id.btnEdit);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }
}

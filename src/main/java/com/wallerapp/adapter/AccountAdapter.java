package com.wallerapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.wallerapp.R;
import com.wallerapp.data.entity.Account;

import java.util.ArrayList;
import java.util.List;

public class AccountAdapter extends RecyclerView.Adapter<AccountAdapter.VH> {
    public interface OnAction {
        void onEdit(Account account);

        void onDelete(Account account);

        void onMoveUp(int position);

        void onMoveDown(int position);
    }

    private List<Account> items = new ArrayList<>();
    private OnAction listener;

    public void setData(List<Account> list) {
        this.items = list != null ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setListener(OnAction l) {
        this.listener = l;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_account, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Account a = items.get(position);
        h.tvName.setText(a.name);
        h.btnUp.setEnabled(position > 0);
        h.btnDown.setEnabled(position < items.size() - 1);
        h.btnUp.setOnClickListener(v -> {
            if (listener != null) listener.onMoveUp(position);
        });
        h.btnDown.setOnClickListener(v -> {
            if (listener != null) listener.onMoveDown(position);
        });
        h.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(a);
        });
        h.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(a);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName;
        View btnUp, btnDown, btnEdit, btnDelete;

        VH(View v) {
            super(v);
            tvName = v.findViewById(R.id.tvName);
            btnUp = v.findViewById(R.id.btnUp);
            btnDown = v.findViewById(R.id.btnDown);
            btnEdit = v.findViewById(R.id.btnEdit);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }
}

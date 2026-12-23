package com.wallerapp.ui.record;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.wallerapp.R;
import com.wallerapp.adapter.RecentAdapter;
import com.wallerapp.data.entity.Account;
import com.wallerapp.data.entity.Category;
import com.wallerapp.data.entity.FlowRecord;
import com.wallerapp.databinding.FragmentRecordBinding;
import com.wallerapp.util.DateUtil;
import com.wallerapp.util.MoneyUtil;
import com.wallerapp.util.YearMonthPicker;
import com.wallerapp.viewmodel.AccountViewModel;
import com.wallerapp.viewmodel.CategoryViewModel;
import com.wallerapp.viewmodel.RecordViewModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RecordFragment extends Fragment {
    private FragmentRecordBinding binding;
    private AccountViewModel accountViewModel;
    private CategoryViewModel categoryViewModel;
    private RecordViewModel recordViewModel;

    private List<Account> accounts = new ArrayList<>();
    private List<Category> categories = new ArrayList<>();
    private String ymInc = DateUtil.currentYm();
    private String ymFull = DateUtil.currentYm();
    private String ymTransfer = DateUtil.currentYm();

    private final RecentAdapter recentAdapter = new RecentAdapter();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentRecordBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        accountViewModel = new ViewModelProvider(requireActivity()).get(AccountViewModel.class);
        categoryViewModel = new ViewModelProvider(requireActivity()).get(CategoryViewModel.class);
        recordViewModel = new ViewModelProvider(requireActivity()).get(RecordViewModel.class);

        binding.typeToggle.check(R.id.btnIncome);
        binding.btnYmInc.setText(ymInc);
        binding.btnYmFull.setText(ymFull);
        binding.btnYmTransfer.setText(ymTransfer);

        binding.rowYmInc.setOnClickListener(v -> YearMonthPicker.show(requireContext(), ymInc,
                ym -> {
                    ymInc = ym;
                    binding.btnYmInc.setText(ym);
                }));
        binding.rowYmFull.setOnClickListener(v -> YearMonthPicker.show(requireContext(), ymFull,
                ym -> {
                    ymFull = ym;
                    binding.btnYmFull.setText(ym);
                }));
        binding.rowYmTransfer.setOnClickListener(v -> YearMonthPicker.show(requireContext(), ymTransfer,
                ym -> {
                    ymTransfer = ym;
                    binding.btnYmTransfer.setText(ym);
                }));

        binding.rvRecent.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvRecent.setAdapter(recentAdapter);

        binding.btnSaveInc.setOnClickListener(v -> saveIncremental());
        binding.btnSaveFull.setOnClickListener(v -> saveFull());
        binding.btnSaveTransfer.setOnClickListener(v -> saveTransfer());

        accountViewModel.getAll().observe(getViewLifecycleOwner(), list -> {
            accounts = list != null ? list : new ArrayList<>();
            buildAccountSpinner(binding.spinAccountInc);
            buildAccountSpinner(binding.spinAccountFull);
            buildAccountSpinner(binding.spinFromAccount);
            buildAccountSpinner(binding.spinToAccount);
            refreshRecent();
        });
        categoryViewModel.getAll().observe(getViewLifecycleOwner(), list -> {
            categories = list != null ? list : new ArrayList<>();
            buildCategorySpinner();
            refreshRecent();
        });
        recordViewModel.getRecent().observe(getViewLifecycleOwner(), list -> refreshRecent());
    }

    private void refreshRecent() {
        Map<Long, String> acc = new HashMap<>();
        for (Account a : accounts) {
            acc.put(a.id, a.name);
        }
        Map<Long, String> cat = new HashMap<>();
        for (Category c : categories) {
            cat.put(c.id, c.name);
        }
        recentAdapter.setData(recordViewModel.getRecent().getValue(), acc, cat);
        boolean empty = recordViewModel.getRecent().getValue() == null
                || recordViewModel.getRecent().getValue().isEmpty();
        binding.tvRecentEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
    }

    private void buildAccountSpinner(Spinner spinner) {
        List<String> names = new ArrayList<>();
        names.add(getString(R.string.text_select));
        for (Account a : accounts) {
            names.add(a.name);
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, names);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private void buildCategorySpinner() {
        List<String> names = new ArrayList<>();
        names.add(getString(R.string.category_optional)); // 未分类
        for (Category c : categories) {
            names.add(c.name);
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, names);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinCategoryInc.setAdapter(adapter);
    }

    private Account getSelectedAccount(Spinner spinner) {
        int pos = spinner.getSelectedItemPosition();
        if (pos <= 0 || pos > accounts.size()) {
            return null;
        }
        return accounts.get(pos - 1);
    }

    private Long getSelectedCategoryId() {
        int pos = binding.spinCategoryInc.getSelectedItemPosition();
        if (pos <= 0 || pos > categories.size()) {
            return null;
        }
        return categories.get(pos - 1).id;
    }

    private void saveIncremental() {
        Account acc = getSelectedAccount(binding.spinAccountInc);
        if (acc == null) {
            Toast.makeText(requireContext(), R.string.toast_no_account, Toast.LENGTH_SHORT).show();
            return;
        }
        String amountStr = binding.etAmountInc.getText().toString().trim();
        if (amountStr.isEmpty()) {
            Toast.makeText(requireContext(), R.string.toast_fill, Toast.LENGTH_SHORT).show();
            return;
        }
        long amount = MoneyUtil.toCents(amountStr);
        if (amount <= 0) {
            Toast.makeText(requireContext(), R.string.toast_fill, Toast.LENGTH_SHORT).show();
            return;
        }
        int type = binding.typeToggle.getCheckedButtonId() == R.id.btnIncome
                ? FlowRecord.TYPE_INCOME : FlowRecord.TYPE_EXPENSE;
        String note = binding.etNoteInc.getText().toString().trim();
        recordViewModel.saveIncremental(acc.id, ymInc, type, amount, getSelectedCategoryId(), note);
        binding.etAmountInc.setText("");
        binding.etNoteInc.setText("");
        Toast.makeText(requireContext(), R.string.toast_saved, Toast.LENGTH_SHORT).show();
    }

    private void saveTransfer() {
        Account from = getSelectedAccount(binding.spinFromAccount);
        Account to = getSelectedAccount(binding.spinToAccount);
        if (from == null || to == null) {
            Toast.makeText(requireContext(), R.string.toast_no_account, Toast.LENGTH_SHORT).show();
            return;
        }
        if (from.id == to.id) {
            Toast.makeText(requireContext(), R.string.toast_same_account, Toast.LENGTH_SHORT).show();
            return;
        }
        String amountStr = binding.etAmountTransfer.getText().toString().trim();
        if (amountStr.isEmpty()) {
            Toast.makeText(requireContext(), R.string.toast_fill, Toast.LENGTH_SHORT).show();
            return;
        }
        long amount = MoneyUtil.toCents(amountStr);
        if (amount <= 0) {
            Toast.makeText(requireContext(), R.string.toast_fill, Toast.LENGTH_SHORT).show();
            return;
        }
        String note = binding.etNoteTransfer.getText().toString().trim();
        recordViewModel.saveTransfer(from.id, to.id, ymTransfer, amount, note);
        binding.etAmountTransfer.setText("");
        binding.etNoteTransfer.setText("");
        Toast.makeText(requireContext(), R.string.toast_saved, Toast.LENGTH_SHORT).show();
    }

    private void saveFull() {
        Account acc = getSelectedAccount(binding.spinAccountFull);
        if (acc == null) {
            Toast.makeText(requireContext(), R.string.toast_no_account, Toast.LENGTH_SHORT).show();
            return;
        }
        String amountStr = binding.etAmountFull.getText().toString().trim();
        if (amountStr.isEmpty()) {
            Toast.makeText(requireContext(), R.string.toast_fill, Toast.LENGTH_SHORT).show();
            return;
        }
        long amount = MoneyUtil.toCents(amountStr);
        String note = binding.etNoteFull.getText().toString().trim();
        recordViewModel.saveFull(acc.id, ymFull, amount, note);
        binding.etAmountFull.setText("");
        binding.etNoteFull.setText("");
        Toast.makeText(requireContext(), R.string.toast_saved, Toast.LENGTH_SHORT).show();
    }
}

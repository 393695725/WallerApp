package com.wallerapp.ui.allrecords;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.wallerapp.R;
import com.wallerapp.adapter.RecordAdapter;
import com.wallerapp.data.entity.Account;
import com.wallerapp.data.entity.Category;
import com.wallerapp.data.entity.FlowRecord;
import com.wallerapp.databinding.FragmentAllRecordsBinding;
import com.wallerapp.util.MoneyUtil;
import com.wallerapp.util.YearMonthPicker;
import com.wallerapp.viewmodel.AccountViewModel;
import com.wallerapp.viewmodel.AllRecordsViewModel;
import com.wallerapp.viewmodel.CategoryViewModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AllRecordsFragment extends Fragment {
    private FragmentAllRecordsBinding binding;
    private AccountViewModel accountViewModel;
    private CategoryViewModel categoryViewModel;
    private AllRecordsViewModel vm;

    private List<Account> accounts = new ArrayList<>();
    private List<Category> categories = new ArrayList<>();

    private final int[] PAGE_SIZES = {10, 20, 50, 100};
    private int pageSize = 10;
    private int currentPage = 0;
    private int totalPages = 1;
    private int sortMode = 0; // 0=时间倒序 1=时间正序 2=金额倒序 3=金额正序

    private final RecordAdapter adapter = new RecordAdapter();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAllRecordsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        accountViewModel = new ViewModelProvider(requireActivity()).get(AccountViewModel.class);
        categoryViewModel = new ViewModelProvider(requireActivity()).get(CategoryViewModel.class);
        vm = new ViewModelProvider(requireActivity()).get(AllRecordsViewModel.class);

        binding.rvRecords.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvRecords.setAdapter(adapter);
        adapter.setListener(new RecordAdapter.OnActionListener() {
            @Override
            public void onEdit(FlowRecord record) {
                showEditDialog(record);
            }

            @Override
            public void onDelete(FlowRecord record) {
                confirmDelete(record);
            }
        });

        setupSpinners();
        setupListeners();

        accountViewModel.getAll().observe(getViewLifecycleOwner(), list -> {
            accounts = list != null ? list : new ArrayList<>();
            buildAccountSpinner();
            reload();
        });
        categoryViewModel.getAll().observe(getViewLifecycleOwner(), list -> {
            categories = list != null ? list : new ArrayList<>();
        });

        vm.records.observe(getViewLifecycleOwner(), list -> {
            Pair<Map<Long, String>, Map<Long, String>> m = buildMaps();
            adapter.setData(list, m.first, m.second);
            binding.tvEmpty.setVisibility((list == null || list.isEmpty()) ? View.VISIBLE : View.GONE);
        });
        vm.totalCount.observe(getViewLifecycleOwner(), c -> {
            long count = c == null ? 0 : c;
            totalPages = count == 0 ? 1 : (int) ((count + pageSize - 1) / pageSize);
            boolean clamped = false;
            if (currentPage >= totalPages) {
                currentPage = totalPages - 1;
                clamped = true;
            }
            updateInfo(count);
            if (clamped) {
                reload();
            }
        });
    }

    private void setupSpinners() {
        List<String> typeItems = new ArrayList<>();
        typeItems.add(getString(R.string.filter_all));
        typeItems.add(getString(R.string.type_income));
        typeItems.add(getString(R.string.type_expense));
        typeItems.add(getString(R.string.type_transfer));
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, typeItems);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinType.setAdapter(typeAdapter);

        List<String> sizeItems = new ArrayList<>();
        for (int s : PAGE_SIZES) {
            sizeItems.add(String.valueOf(s));
        }
        ArrayAdapter<String> sizeAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, sizeItems);
        sizeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinPageSize.setAdapter(sizeAdapter);

        List<String> sortItems = new ArrayList<>();
        sortItems.add(getString(R.string.sort_time_desc));
        sortItems.add(getString(R.string.sort_time_asc));
        sortItems.add(getString(R.string.sort_amount_desc));
        sortItems.add(getString(R.string.sort_amount_asc));
        ArrayAdapter<String> sortAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, sortItems);
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinSort.setAdapter(sortAdapter);

        buildAccountSpinner();
    }

    private void buildAccountSpinner() {
        List<String> names = new ArrayList<>();
        names.add(getString(R.string.filter_all));
        for (Account a : accounts) {
            names.add(a.name);
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, names);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinAccount.setAdapter(adapter);
    }

    private void setupListeners() {
        binding.spinAccount.setOnItemSelectedListener(simpleReload());
        binding.spinType.setOnItemSelectedListener(simpleReload());
        binding.spinSort.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                sortMode = position;
                currentPage = 0;
                reload();
            }
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
        binding.spinPageSize.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                pageSize = PAGE_SIZES[position];
                currentPage = 0;
                reload();
            }
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });
        binding.btnPrev.setOnClickListener(v -> {
            if (currentPage > 0) {
                currentPage--;
                reload();
            }
        });
        binding.btnNext.setOnClickListener(v -> {
            if (currentPage < totalPages - 1) {
                currentPage++;
                reload();
            }
        });
    }

    private android.widget.AdapterView.OnItemSelectedListener simpleReload() {
        return new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                currentPage = 0;
                reload();
            }
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        };
    }

    private void reload() {
        Long accId = null;
        int accPos = binding.spinAccount.getSelectedItemPosition();
        if (accPos > 0 && accPos <= accounts.size()) {
            accId = accounts.get(accPos - 1).id;
        }
        Integer type = null;
        int tPos = binding.spinType.getSelectedItemPosition();
        if (tPos == 1) {
            type = FlowRecord.TYPE_INCOME;
        } else if (tPos == 2) {
            type = FlowRecord.TYPE_EXPENSE;
        } else if (tPos == 3) {
            type = FlowRecord.TYPE_TRANSFER;
        }
        int offset = currentPage * pageSize;
        vm.load(sortMode, accId, type, null, pageSize, offset);
    }

    private void updateInfo(long count) {
        binding.tvCount.setText(getString(R.string.count_info, count));
        binding.tvPageInfo.setText(getString(R.string.page_info, currentPage + 1, totalPages));
        binding.btnPrev.setEnabled(currentPage > 0);
        binding.btnNext.setEnabled(currentPage < totalPages - 1);
    }

    private Pair<Map<Long, String>, Map<Long, String>> buildMaps() {
        Map<Long, String> acc = new HashMap<>();
        for (Account a : accounts) {
            acc.put(a.id, a.name);
        }
        Map<Long, String> cat = new HashMap<>();
        for (Category c : categories) {
            cat.put(c.id, c.name);
        }
        return new Pair<>(acc, cat);
    }

    private void showEditDialog(FlowRecord r) {
        if (r.type == FlowRecord.TYPE_TRANSFER) {
            Toast.makeText(requireContext(), R.string.toast_transfer_edit_unsupported,
                    Toast.LENGTH_SHORT).show();
            return;
        }
        View v = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_edit_record, null);
        EditText etAmt = v.findViewById(R.id.etAmount);
        Button btnYm = v.findViewById(R.id.btnYm);
        Spinner spinType = v.findViewById(R.id.spinType);
        Spinner spinAccount = v.findViewById(R.id.spinAccount);
        Spinner spinCat = v.findViewById(R.id.spinCategory);
        EditText etNote = v.findViewById(R.id.etNote);

        etAmt.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        etAmt.setText(String.format(Locale.US, "%.2f", r.amount / 100.0));
        etNote.setText(r.note);

        // 类型（收入 / 支出）
        List<String> typeItems = new ArrayList<>();
        typeItems.add(getString(R.string.type_income));
        typeItems.add(getString(R.string.type_expense));
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, typeItems);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinType.setAdapter(typeAdapter);
        spinType.setSelection(r.type == FlowRecord.TYPE_INCOME ? 0 : 1);

        // 账户（首项「请选择」，未选则保留原账户）
        List<String> accNames = new ArrayList<>();
        accNames.add(getString(R.string.text_select));
        for (Account a : accounts) {
            accNames.add(a.name);
        }
        ArrayAdapter<String> accAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, accNames);
        accAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinAccount.setAdapter(accAdapter);
        int accPos = 0;
        for (int i = 0; i < accounts.size(); i++) {
            if (accounts.get(i).id == r.accountId) { accPos = i + 1; break; }
        }
        spinAccount.setSelection(accPos);

        // 年月：与添加页一致，使用 NumberPicker 弹窗选择
        final String[] pickedYm = {r.ym};
        btnYm.setText(r.ym);
        btnYm.setOnClickListener(bv -> YearMonthPicker.show(requireContext(), pickedYm[0],
                ym -> {
                    pickedYm[0] = ym;
                    btnYm.setText(ym);
                }));

        // 分类：随类型过滤，类型切换时联动重建（尽量保留当前选中）
        final List<Category>[] usableRef = new List[1];
        class CatBuilder {
            void build(int type, Long currentCatId) {
                List<Category> usable = new ArrayList<>();
                for (Category c : categories) {
                    if (c.type == Category.TYPE_BOTH || c.type == type) {
                        usable.add(c);
                    }
                }
                if (currentCatId != null) {
                    boolean found = false;
                    for (Category c : usable) {
                        if (c.id == currentCatId) { found = true; break; }
                    }
                    if (!found) {
                        for (Category c : categories) {
                            if (c.id == currentCatId) { usable.add(0, c); break; }
                        }
                    }
                }
                usableRef[0] = usable;
                List<String> catNames = new ArrayList<>();
                catNames.add(getString(R.string.category_none));
                for (Category c : usable) {
                    catNames.add(c.name);
                }
                ArrayAdapter<String> catAdapter = new ArrayAdapter<>(requireContext(),
                        android.R.layout.simple_spinner_item, catNames);
                catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinCat.setAdapter(catAdapter);
                int selPos = 0;
                if (currentCatId != null) {
                    for (int i = 0; i < usable.size(); i++) {
                        if (usable.get(i).id == currentCatId) { selPos = i + 1; break; }
                    }
                }
                spinCat.setSelection(selPos);
            }
        }
        CatBuilder catBuilder = new CatBuilder();
        catBuilder.build(r.type, r.categoryId);

        spinType.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                int t = position == 0 ? FlowRecord.TYPE_INCOME : FlowRecord.TYPE_EXPENSE;
                Long keep = null;
                if (spinCat.getSelectedItemPosition() > 0 && usableRef[0] != null) {
                    keep = usableRef[0].get(spinCat.getSelectedItemPosition() - 1).id;
                }
                catBuilder.build(t, keep);
            }
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.dialog_edit_title)
                .setView(v)
                .setPositiveButton(R.string.confirm, (dialog, which) -> {
                    long amt = MoneyUtil.toCents(etAmt.getText().toString());
                    if (amt <= 0) {
                        Toast.makeText(requireContext(), R.string.toast_fill, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    // 账户：未选择则保留原账户
                    if (spinAccount.getSelectedItemPosition() > 0
                            && spinAccount.getSelectedItemPosition() <= accounts.size()) {
                        r.accountId = accounts.get(spinAccount.getSelectedItemPosition() - 1).id;
                    }
                    // 类型
                    r.type = spinType.getSelectedItemPosition() == 0
                            ? FlowRecord.TYPE_INCOME : FlowRecord.TYPE_EXPENSE;
                    r.amount = amt;
                    r.ym = pickedYm[0];
                    r.categoryId = spinCat.getSelectedItemPosition() == 0
                            ? null : usableRef[0].get(spinCat.getSelectedItemPosition() - 1).id;
                    r.note = etNote.getText().toString().trim();
                    vm.update(r);
                    Toast.makeText(requireContext(), R.string.toast_saved, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void confirmDelete(FlowRecord r) {
        new AlertDialog.Builder(requireContext())
                .setMessage(R.string.confirm_delete)
                .setPositiveButton(R.string.confirm, (dialog, which) -> {
                    vm.delete(r);
                    Toast.makeText(requireContext(), R.string.toast_deleted, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    // 简单 Pair 容器
    private static class Pair<A, B> {
        final A first;
        final B second;
        Pair(A a, B b) {
            this.first = a;
            this.second = b;
        }
    }
}

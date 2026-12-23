package com.wallerapp.ui.settings;

import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.wallerapp.R;
import com.wallerapp.adapter.AccountAdapter;
import com.wallerapp.adapter.CategoryAdapter;
import com.wallerapp.data.entity.Account;
import com.wallerapp.data.entity.Category;
import com.wallerapp.databinding.FragmentSettingsBinding;
import com.wallerapp.util.ThemeUtil;
import com.wallerapp.viewmodel.AccountViewModel;
import com.wallerapp.viewmodel.CategoryViewModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SettingsFragment extends Fragment {
    private FragmentSettingsBinding binding;
    private AccountViewModel accountViewModel;
    private CategoryViewModel categoryViewModel;
    private AccountAdapter accountAdapter = new AccountAdapter();
    private CategoryAdapter categoryAdapter = new CategoryAdapter();

    private List<Account> accounts = new ArrayList<>();
    private List<Category> categories = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        accountViewModel = new ViewModelProvider(requireActivity()).get(AccountViewModel.class);
        categoryViewModel = new ViewModelProvider(requireActivity()).get(CategoryViewModel.class);

        binding.rvAccounts.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvAccounts.setAdapter(accountAdapter);
        binding.rvCategories.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvCategories.setAdapter(categoryAdapter);

        accountAdapter.setListener(new AccountAdapter.OnAction() {
            @Override
            public void onEdit(Account account) {
                showAccountDialog(account);
            }

            @Override
            public void onDelete(Account account) {
                confirmDeleteAccount(account);
            }

            @Override
            public void onMoveUp(int position) {
                moveAccount(position, position - 1);
            }

            @Override
            public void onMoveDown(int position) {
                moveAccount(position, position + 1);
            }
        });

        categoryAdapter.setListener(new CategoryAdapter.OnAction() {
            @Override
            public void onEdit(Category category) {
                showCategoryDialog(category);
            }

            @Override
            public void onDelete(Category category) {
                confirmDeleteCategory(category);
            }
        });

        binding.btnAddAccount.setOnClickListener(v -> showAccountDialog(null));
        binding.btnAddCategory.setOnClickListener(v -> showCategoryDialog(null));

        binding.switchNight.setChecked(ThemeUtil.isNight(requireContext()));
        binding.switchNight.setOnCheckedChangeListener((buttonView, isChecked) -> {
            ThemeUtil.setNight(requireContext(), isChecked);
            requireActivity().recreate();
        });

        accountViewModel.getAll().observe(getViewLifecycleOwner(), list -> {
            accounts = list != null ? list : new ArrayList<>();
            accountAdapter.setData(accounts);
        });
        categoryViewModel.getAll().observe(getViewLifecycleOwner(), list -> {
            categories = list != null ? list : new ArrayList<>();
            categoryAdapter.setData(categories);
        });
    }

    private void moveAccount(int from, int to) {
        if (from < 0 || to < 0 || from >= accounts.size() || to >= accounts.size()) {
            return;
        }
        List<Account> copy = new ArrayList<>(accounts);
        Collections.swap(copy, from, to);
        accountViewModel.reorder(copy);
    }

    private void showAccountDialog(Account account) {
        View v = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_edit_account, null);
        EditText et = v.findViewById(R.id.etName);
        et.setInputType(InputType.TYPE_CLASS_TEXT);
        if (account != null) {
            et.setText(account.name);
            et.setSelection(account.name.length());
        }
        new AlertDialog.Builder(requireContext())
                .setTitle(account == null ? R.string.add_account : R.string.account_name)
                .setView(v)
                .setPositiveButton(R.string.confirm, (dialog, which) -> {
                    String name = et.getText().toString().trim();
                    if (name.isEmpty()) {
                        return;
                    }
                    if (account == null) {
                        accountViewModel.insert(name);
                    } else {
                        account.name = name;
                        accountViewModel.update(account);
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void confirmDeleteAccount(Account account) {
        new AlertDialog.Builder(requireContext())
                .setMessage(R.string.confirm_delete)
                .setPositiveButton(R.string.confirm, (d, w) -> accountViewModel.delete(account))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void showCategoryDialog(Category category) {
        View v = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_edit_category, null);
        EditText et = v.findViewById(R.id.etName);
        et.setInputType(InputType.TYPE_CLASS_TEXT);
        Spinner typeSpinner = v.findViewById(R.id.spinType);
        if (category != null) {
            et.setText(category.name);
            et.setSelection(category.name.length());
        }
        List<String> types = new ArrayList<>();
        types.add(getString(R.string.cat_type_both));
        types.add(getString(R.string.cat_type_income));
        types.add(getString(R.string.cat_type_expense));
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, types);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        typeSpinner.setAdapter(adapter);
        if (category != null) {
            typeSpinner.setSelection(category.type);
        }

        new AlertDialog.Builder(requireContext())
                .setTitle(category == null ? R.string.add_category : R.string.category_name)
                .setView(v)
                .setPositiveButton(R.string.confirm, (dialog, which) -> {
                    String name = et.getText().toString().trim();
                    if (name.isEmpty()) {
                        return;
                    }
                    int type = typeSpinner.getSelectedItemPosition();
                    if (category == null) {
                        categoryViewModel.insert(name, type);
                    } else {
                        category.name = name;
                        category.type = type;
                        categoryViewModel.update(category);
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void confirmDeleteCategory(Category category) {
        new AlertDialog.Builder(requireContext())
                .setMessage(R.string.confirm_delete)
                .setPositiveButton(R.string.confirm, (d, w) -> categoryViewModel.delete(category))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}

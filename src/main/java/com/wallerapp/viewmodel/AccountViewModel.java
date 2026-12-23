package com.wallerapp.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.wallerapp.WallerApp;
import com.wallerapp.data.AppDatabase;
import com.wallerapp.data.dao.AccountDao;
import com.wallerapp.data.entity.Account;

import java.util.List;

public class AccountViewModel extends AndroidViewModel {
    private final AppDatabase db;
    private final LiveData<List<Account>> all;

    public AccountViewModel(@NonNull Application application) {
        super(application);
        db = AppDatabase.getDatabase(application);
        all = db.accountDao().getAll();
    }

    public LiveData<List<Account>> getAll() {
        return all;
    }

    public void insert(String name) {
        WallerApp.dbExecutor.execute(() -> {
            AccountDao dao = db.accountDao();
            int order = dao.getMaxSortOrder() + 1;
            dao.insert(new Account(name, order));
        });
    }

    public void update(Account account) {
        WallerApp.dbExecutor.execute(() -> db.accountDao().update(account));
    }

    public void delete(Account account) {
        WallerApp.dbExecutor.execute(() -> db.accountDao().delete(account));
    }

    /** 按给定顺序重新写入 sortOrder（用于上移/下移排序） */
    public void reorder(List<Account> ordered) {
        WallerApp.dbExecutor.execute(() -> {
            for (int i = 0; i < ordered.size(); i++) {
                Account a = ordered.get(i);
                a.sortOrder = i + 1;
                db.accountDao().update(a);
            }
        });
    }
}

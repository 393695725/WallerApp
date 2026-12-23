package com.wallerapp.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;

import com.wallerapp.data.AppDatabase;
import com.wallerapp.data.entity.Account;
import com.wallerapp.data.entity.Category;
import com.wallerapp.data.entity.FlowRecord;
import com.wallerapp.model.StatsBundle;
import com.wallerapp.model.StatsResult;
import com.wallerapp.util.StatsUtil;

import java.util.List;

public class StatsViewModel extends AndroidViewModel {
    private final AppDatabase db;
    private final MediatorLiveData<StatsBundle> result = new MediatorLiveData<>();
    private List<FlowRecord> flows;
    private List<Account> accounts;
    private List<Category> categories;
    private int windowMonths = 3;

    public StatsViewModel(@NonNull Application application) {
        super(application);
        db = AppDatabase.getDatabase(application);
        result.addSource(db.flowRecordDao().getAll(), v -> {
            flows = v;
            recompute();
        });
        result.addSource(db.accountDao().getAll(), v -> {
            accounts = v;
            recompute();
        });
        result.addSource(db.categoryDao().getAll(), v -> {
            categories = v;
            recompute();
        });
    }

    public LiveData<StatsBundle> getResult() {
        return result;
    }

    public void setWindow(int months) {
        windowMonths = months;
        recompute();
    }

    private void recompute() {
        if (flows == null || accounts == null || categories == null) {
            return;
        }
        StatsResult all = StatsUtil.compute(flows, accounts, categories, 0);
        StatsResult window = windowMonths <= 0
                ? all
                : StatsUtil.compute(flows, accounts, categories, windowMonths);
        result.setValue(new StatsBundle(all, window));
    }
}

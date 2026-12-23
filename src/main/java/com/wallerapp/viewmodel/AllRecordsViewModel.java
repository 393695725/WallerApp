package com.wallerapp.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.wallerapp.WallerApp;
import com.wallerapp.data.AppDatabase;
import com.wallerapp.data.dao.FlowRecordDao;
import com.wallerapp.data.entity.FlowRecord;

import java.util.List;

public class AllRecordsViewModel extends AndroidViewModel {
    public static class Params {
        public final int sort;
        public final Long accountId;
        public final Integer type;
        public final String note;
        public final int limit;
        public final int offset;

        public Params(int sort, Long accountId, Integer type, String note, int limit, int offset) {
            this.sort = sort;
            this.accountId = accountId;
            this.type = type;
            this.note = note;
            this.limit = limit;
            this.offset = offset;
        }
    }

    private final FlowRecordDao dao;
    private final MutableLiveData<Params> params = new MutableLiveData<>();
    public final LiveData<List<FlowRecord>> records;
    public final LiveData<Long> totalCount;

    public AllRecordsViewModel(@NonNull Application application) {
        super(application);
        dao = AppDatabase.getDatabase(application).flowRecordDao();
        records = Transformations.switchMap(params,
                p -> dao.getFilteredPaged(p.sort, p.accountId, p.type, p.note, p.limit, p.offset));
        totalCount = Transformations.switchMap(params,
                p -> dao.getFilteredCount(p.accountId, p.type, p.note));
    }

    public void load(int sort, Long accountId, Integer type, String note, int limit, int offset) {
        params.setValue(new Params(sort, accountId, type, note, limit, offset));
    }

    public void delete(FlowRecord r) {
        WallerApp.dbExecutor.execute(() -> dao.delete(r));
    }

    public void update(FlowRecord r) {
        WallerApp.dbExecutor.execute(() -> dao.update(r));
    }
}

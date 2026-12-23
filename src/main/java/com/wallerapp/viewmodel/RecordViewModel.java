package com.wallerapp.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.wallerapp.WallerApp;
import com.wallerapp.data.AppDatabase;
import com.wallerapp.data.dao.FlowRecordDao;
import com.wallerapp.data.entity.FlowRecord;

import java.util.List;

public class RecordViewModel extends AndroidViewModel {
    private final AppDatabase db;
    private final LiveData<List<FlowRecord>> recent;

    public RecordViewModel(@NonNull Application application) {
        super(application);
        db = AppDatabase.getDatabase(application);
        recent = db.flowRecordDao().getRecent(10);
    }

    public LiveData<List<FlowRecord>> getRecent() {
        return recent;
    }

    /** 增量记录：直接写入一条流水 */
    public void saveIncremental(long accountId, String ym, int type, long amount, Long categoryId, String note) {
        WallerApp.dbExecutor.execute(() -> {
            FlowRecord r = new FlowRecord();
            r.accountId = accountId;
            r.ym = ym;
            r.type = type;
            r.amount = amount;
            r.source = FlowRecord.SRC_INCREMENTAL;
            r.categoryId = categoryId;
            r.note = note == null ? "" : note;
            r.createdAt = System.currentTimeMillis();
            db.flowRecordDao().insert(r);
        });
    }

    /** 资产转移：一笔流水同时扣减转出账户、增加转入账户，不计收入支出 */
    public void saveTransfer(long fromAccountId, long toAccountId, String ym, long amount, String note) {
        WallerApp.dbExecutor.execute(() -> {
            FlowRecord r = new FlowRecord();
            r.accountId = fromAccountId;
            r.toAccountId = toAccountId;
            r.ym = ym;
            r.type = FlowRecord.TYPE_TRANSFER;
            r.amount = amount;
            r.source = FlowRecord.SRC_TRANSFER;
            r.categoryId = null;
            r.note = note == null ? "" : note;
            r.createdAt = System.currentTimeMillis();
            db.flowRecordDao().insert(r);
        });
    }

    /**
     * 全量记录：录入某账户某月末断言余额，系统计算与当前计算余额的差额，
     * 差额 > 0 记为收入(增加)，< 0 记为支出(减少)，= 0 不记。
     * 当月已有的全量流水会被替换。
     */
    public void saveFull(long accountId, String ym, long assertedBalanceCents, String note) {
        WallerApp.dbExecutor.execute(() -> {
            FlowRecordDao dao = db.flowRecordDao();
            FlowRecord existing = dao.getFullFlow(accountId, ym);
            if (existing != null) {
                dao.delete(existing);
            }
            List<FlowRecord> all = dao.getAllSync();
            long computed = 0;
            for (FlowRecord r : all) {
                computed += r.signedAmountFor(accountId);
            }
            long diff = assertedBalanceCents - computed;
            if (diff > 0) {
                dao.insert(makeFull(accountId, ym, FlowRecord.TYPE_INCOME, diff, note));
            } else if (diff < 0) {
                dao.insert(makeFull(accountId, ym, FlowRecord.TYPE_EXPENSE, -diff, note));
            }
        });
    }

    private FlowRecord makeFull(long accountId, String ym, int type, long amount, String note) {
        FlowRecord r = new FlowRecord();
        r.accountId = accountId;
        r.ym = ym;
        r.type = type;
        r.amount = amount;
        r.source = FlowRecord.SRC_FULL;
        r.categoryId = null;
        r.note = note == null ? "" : note;
        r.createdAt = System.currentTimeMillis();
        return r;
    }
}

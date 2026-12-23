package com.wallerapp.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.wallerapp.data.entity.FlowRecord;

import java.util.List;

@Dao
public abstract class FlowRecordDao {
    @Insert
    public abstract long insert(FlowRecord record);

    @Update
    public abstract void update(FlowRecord record);

    @Delete
    public abstract void delete(FlowRecord record);

    @Query("SELECT * FROM flow_records ORDER BY createdAt DESC")
    public abstract LiveData<List<FlowRecord>> getAll();

    @Query("SELECT * FROM flow_records ORDER BY createdAt DESC")
    public abstract List<FlowRecord> getAllSync();

    @Query("SELECT * FROM flow_records ORDER BY createdAt DESC LIMIT :limit OFFSET :offset")
    public abstract LiveData<List<FlowRecord>> getPaged(int limit, int offset);

    @Query("SELECT * FROM flow_records ORDER BY createdAt DESC LIMIT :limit")
    public abstract LiveData<List<FlowRecord>> getRecent(int limit);

    @Query("SELECT COUNT(*) FROM flow_records " +
            "WHERE (:accountId IS NULL OR accountId = :accountId) " +
            "AND (:type IS NULL OR type = :type) " +
            "AND (:note IS NULL OR note LIKE :note)")
    public abstract LiveData<Long> getFilteredCount(Long accountId, Integer type, String note);

    // 排序分派：0=业务年月倒序(同月内按录入时间倒序) 1=业务年月正序(同月内按录入时间正序) 2=金额倒序 3=金额正序
    public LiveData<List<FlowRecord>> getFilteredPaged(int sort, Long accountId, Integer type, String note, int limit, int offset) {
        switch (sort) {
            case 1: return getFilteredPagedTimeAsc(accountId, type, note, limit, offset);
            case 2: return getFilteredPagedAmtDesc(accountId, type, note, limit, offset);
            case 3: return getFilteredPagedAmtAsc(accountId, type, note, limit, offset);
            default: return getFilteredPagedTimeDesc(accountId, type, note, limit, offset);
        }
    }

    @Query("SELECT * FROM flow_records " +
            "WHERE (:accountId IS NULL OR accountId = :accountId) " +
            "AND (:type IS NULL OR type = :type) " +
            "AND (:note IS NULL OR note LIKE :note) " +
            "ORDER BY ym DESC, createdAt DESC, id DESC LIMIT :limit OFFSET :offset")
    protected abstract LiveData<List<FlowRecord>> getFilteredPagedTimeDesc(Long accountId, Integer type, String note, int limit, int offset);

    @Query("SELECT * FROM flow_records " +
            "WHERE (:accountId IS NULL OR accountId = :accountId) " +
            "AND (:type IS NULL OR type = :type) " +
            "AND (:note IS NULL OR note LIKE :note) " +
            "ORDER BY ym ASC, createdAt ASC, id ASC LIMIT :limit OFFSET :offset")
    protected abstract LiveData<List<FlowRecord>> getFilteredPagedTimeAsc(Long accountId, Integer type, String note, int limit, int offset);

    @Query("SELECT * FROM flow_records " +
            "WHERE (:accountId IS NULL OR accountId = :accountId) " +
            "AND (:type IS NULL OR type = :type) " +
            "AND (:note IS NULL OR note LIKE :note) " +
            "ORDER BY amount DESC LIMIT :limit OFFSET :offset")
    protected abstract LiveData<List<FlowRecord>> getFilteredPagedAmtDesc(Long accountId, Integer type, String note, int limit, int offset);

    @Query("SELECT * FROM flow_records " +
            "WHERE (:accountId IS NULL OR accountId = :accountId) " +
            "AND (:type IS NULL OR type = :type) " +
            "AND (:note IS NULL OR note LIKE :note) " +
            "ORDER BY amount ASC LIMIT :limit OFFSET :offset")
    protected abstract LiveData<List<FlowRecord>> getFilteredPagedAmtAsc(Long accountId, Integer type, String note, int limit, int offset);

    @Query("SELECT COALESCE(SUM(amount), 0) FROM flow_records WHERE type = 1")
    public abstract LiveData<Long> getTotalIncome();

    @Query("SELECT COALESCE(SUM(amount), 0) FROM flow_records WHERE type = 2")
    public abstract LiveData<Long> getTotalExpense();

    @Query("SELECT * FROM flow_records WHERE accountId = :accountId AND ym = :ym AND source = 2")
    public abstract FlowRecord getFullFlow(long accountId, String ym);

    @Query("SELECT * FROM flow_records WHERE accountId = :accountId ORDER BY ym ASC")
    public abstract List<FlowRecord> getByAccountSync(long accountId);
}

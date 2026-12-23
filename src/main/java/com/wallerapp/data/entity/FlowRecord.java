package com.wallerapp.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "flow_records")
public class FlowRecord {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public long accountId;
    /** 形如 "yyyy-MM" */
    public String ym;
    /** 1 = 收入, 2 = 支出, 3 = 转账（账户间转移） */
    public int type;
    /** 金额，单位：分 */
    public long amount;
    /** 1 = 增量记录, 2 = 全量记录(月末余额校正), 3 = 转账 */
    public int source;
    /** 转账目标账户 id，仅 type = 3 时有值 */
    public Long toAccountId;
    /** 分类 id，可为 null */
    public Long categoryId;
    public String note;
    public long createdAt;

    public FlowRecord() {
    }

    public static final int TYPE_INCOME = 1;
    public static final int TYPE_EXPENSE = 2;
    public static final int TYPE_TRANSFER = 3;
    public static final int SRC_INCREMENTAL = 1;
    public static final int SRC_FULL = 2;
    public static final int SRC_TRANSFER = 3;

    /** 带符号金额：收入为正，支出为负；转账不计收支，返回 0 */
    public long signedAmount() {
        if (type == TYPE_TRANSFER) return 0;
        return type == TYPE_INCOME ? amount : -amount;
    }

    /** 指定账户视角下的余额变动：转账对转出为负、转入为正 */
    public long signedAmountFor(long forAccountId) {
        if (type == TYPE_TRANSFER) {
            if (forAccountId == accountId) return -amount;
            if (toAccountId != null && forAccountId == toAccountId) return amount;
            return 0;
        }
        return forAccountId == accountId ? signedAmount() : 0;
    }
}

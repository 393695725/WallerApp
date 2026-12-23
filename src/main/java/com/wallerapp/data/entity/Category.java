package com.wallerapp.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "categories")
public class Category {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public String name;
    /** 0 = 通用, 1 = 仅收入, 2 = 仅支出 */
    public int type;
    public long createdAt;

    public Category() {
    }

    public Category(String name, int type) {
        this.name = name;
        this.type = type;
        this.createdAt = System.currentTimeMillis();
    }

    public static final int TYPE_BOTH = 0;
    public static final int TYPE_INCOME = 1;
    public static final int TYPE_EXPENSE = 2;
}

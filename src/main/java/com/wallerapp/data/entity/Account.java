package com.wallerapp.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "accounts")
public class Account {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public String name;
    public int sortOrder;
    public long createdAt;

    public Account() {
    }

    public Account(String name, int sortOrder) {
        this.name = name;
        this.sortOrder = sortOrder;
        this.createdAt = System.currentTimeMillis();
    }
}

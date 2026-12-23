package com.wallerapp.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.wallerapp.data.entity.Category;

import java.util.List;

@Dao
public interface CategoryDao {
    @Insert
    long insert(Category category);

    @Update
    void update(Category category);

    @Delete
    void delete(Category category);

    @Query("SELECT * FROM categories ORDER BY id ASC")
    LiveData<List<Category>> getAll();

    @Query("SELECT * FROM categories ORDER BY id ASC")
    List<Category> getAllSync();

    @Query("SELECT * FROM categories WHERE id = :id")
    Category getById(long id);
}

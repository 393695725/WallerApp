package com.wallerapp.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.wallerapp.WallerApp;
import com.wallerapp.data.AppDatabase;
import com.wallerapp.data.entity.Category;

import java.util.List;

public class CategoryViewModel extends AndroidViewModel {
    private final AppDatabase db;
    private final LiveData<List<Category>> all;

    public CategoryViewModel(@NonNull Application application) {
        super(application);
        db = AppDatabase.getDatabase(application);
        all = db.categoryDao().getAll();
    }

    public LiveData<List<Category>> getAll() {
        return all;
    }

    public void insert(String name, int type) {
        WallerApp.dbExecutor.execute(() -> db.categoryDao().insert(new Category(name, type)));
    }

    public void update(Category category) {
        WallerApp.dbExecutor.execute(() -> db.categoryDao().update(category));
    }

    public void delete(Category category) {
        WallerApp.dbExecutor.execute(() -> db.categoryDao().delete(category));
    }
}

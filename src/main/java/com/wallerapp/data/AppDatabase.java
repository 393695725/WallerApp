package com.wallerapp.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.wallerapp.data.dao.AccountDao;
import com.wallerapp.data.dao.CategoryDao;
import com.wallerapp.data.dao.FlowRecordDao;
import com.wallerapp.data.entity.Account;
import com.wallerapp.data.entity.Category;
import com.wallerapp.data.entity.FlowRecord;

@Database(entities = {Account.class, Category.class, FlowRecord.class}, version = 2, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    public abstract AccountDao accountDao();
    public abstract CategoryDao categoryDao();
    public abstract FlowRecordDao flowRecordDao();

    /** v1 -> v2：流水表新增转账目标账户列（可空） */
    public static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE flow_records ADD COLUMN toAccountId INTEGER");
        }
    };

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "waller_db")
                            .addMigrations(MIGRATION_1_2)
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}

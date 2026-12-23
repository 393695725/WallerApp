package com.wallerapp;

import android.app.Application;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.wallerapp.util.ThemeUtil;

public class WallerApp extends Application {
    /** 单线程池，用于 Room 写操作（避免在主线程访问数据库） */
    public static final ExecutorService dbExecutor = Executors.newSingleThreadExecutor();

    @Override
    public void onCreate() {
        super.onCreate();
        ThemeUtil.apply(this);
    }
}

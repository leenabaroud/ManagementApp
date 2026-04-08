package com.example.managementapp.RoomDatabase;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


@Database(entities = {Category.class , Budget.class , Transaction.class, Setting.class}, version = 1, exportSchema = false)

@TypeConverters({Converters.class})
public abstract class ManagementDatabase extends RoomDatabase {

//        public abstract UserDao userDao();
        public abstract CategoryDao categoryDao();
        public abstract BudgetDao budgetDao();
        public abstract TransactionDao transactionDao();
        public abstract SettingDao settingDao();

        private static volatile ManagementDatabase INSTANCE;

        private static final int NUMBER_OF_THREADS = 4;

        public static final ExecutorService databaseWriteExecutor =
                Executors.newFixedThreadPool(NUMBER_OF_THREADS);

        static ManagementDatabase getDatabase(final Context context) {

            if (INSTANCE == null)
                synchronized (ManagementDatabase.class) {
                    if (INSTANCE == null) {
                        INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                        ManagementDatabase.class, "ManagementApp_database")
                                .fallbackToDestructiveMigration()//علشان لو عدلنا على version
                                .build();
                    }
                }

            return INSTANCE;
        }
    }


package com.example.managementapp.RoomDatabase;


import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface SettingDao {

    // إدخال أو تحديث تلقائي إذا نفس المفتاح موجود
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Setting setting);

    @Update
    void update(Setting setting);

    @Delete
    void delete(Setting setting);

    // جلب كل الإعدادات
    @Query("SELECT * FROM Setting")
    LiveData<List<Setting>> getAllSettings();

    // جلب قيمة واحدة حسب المفتاح key
    @Query("SELECT value FROM Setting WHERE `key` = :key ")
    LiveData<String> getValueByKey(String key);
}
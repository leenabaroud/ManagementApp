package com.example.managementapp.RoomDatabase;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface BudgetDao {

    @Insert
    void insert(Budget budget);

    @Update
    void update(Budget budget);

    @Delete
    void delete(Budget budget);

    @Query("SELECT * FROM Budget ORDER BY year, month ASC")
    LiveData<List<Budget>> getAllBudgets();

    @Query("SELECT * FROM Budget WHERE categoryId = :categoryId AND month = :month AND year = :year ")
    Budget getBudgetForCategoryMonth(int categoryId, int month, int year);
}

package com.example.managementapp.RoomDatabase;
import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface TransactionDao {
    @Insert
    void insert(Transaction transaction);

    @Update
    void update(Transaction transaction);

    @Delete
    void delete(Transaction transaction);
    @Query("DELETE FROM `Transaction` ")
    void deleteAllTransaction();
    @Query("SELECT * FROM `Transaction` WHERE id = :id")
    LiveData<Transaction> getTransactionById(int id);

    // جلب كل العمليات ترتيب تنازلي حسب التاريخ
    @Query("SELECT * FROM `Transaction` ORDER BY date DESC")
    LiveData<List<Transaction>> getAllTransactions();


    // جلب العمليات حسب النوع: "Income" أو "Expense"
    @Query("SELECT * FROM `Transaction` WHERE type = :type ORDER BY date DESC")
    LiveData<List<Transaction>> getTransactionsByType(String type);

    // جلب العمليات حسب الفئة
    @Query("SELECT * FROM `Transaction` WHERE categoryId = :categoryId ORDER BY date DESC")
    LiveData<List<Transaction>> getTransactionsByCategory(int categoryId);

    // حساب مجموع الدخل
    @Query("SELECT SUM(amount) FROM `Transaction` WHERE type = 'Income'")
    LiveData<Double> getTotalIncome();

    // حساب مجموع المصاريف
    @Query("SELECT SUM(amount) FROM `Transaction` WHERE type = 'Expense'")
    LiveData<Double> getTotalExpense();

    @Query("SELECT * FROM `Transaction` ORDER BY id DESC")
    LiveData<List<Transaction>> getAllLastTransactions();

    @Query("SELECT * FROM `Transaction` ORDER BY date DESC")
    LiveData<List<Transaction>> getAllTransactionsNewest();

    @Query("SELECT * FROM `Transaction` ORDER BY date ASC")
    LiveData<List<Transaction>> getAllTransactionsOldest();

    @Query("UPDATE `Transaction` SET categoryId = :newId WHERE categoryId = :oldId")
    void reassignTransactions(int oldId, int newId);

}

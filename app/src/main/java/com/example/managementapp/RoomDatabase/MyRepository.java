package com.example.managementapp.RoomDatabase;

import android.app.Application;

import androidx.lifecycle.LiveData;
import androidx.room.Query;

import java.util.List;

public class MyRepository {
    private CategoryDao categoryDao;
    private TransactionDao transactionDao;
    private BudgetDao budgetDao;
    private SettingDao settingDao;

    public MyRepository(Application application) {
        ManagementDatabase db = ManagementDatabase.getDatabase(application);

        categoryDao = db.categoryDao();
        transactionDao = db.transactionDao();
        budgetDao = db.budgetDao();
        settingDao = db.settingDao();
    }

    // --- Categories ---

    void insertCategory(Category category) {
        ManagementDatabase.databaseWriteExecutor.execute(() -> {
            categoryDao.insert(category);
        });
    }

    public void updateCategory(Category category) {
        ManagementDatabase.databaseWriteExecutor.execute(() -> {
            categoryDao.update(category);
        });
    }

    public void deleteCategory(Category category) {
        ManagementDatabase.databaseWriteExecutor.execute(() -> {
            categoryDao.delete(category);
        });
    }

    LiveData<List<Category>> getAllCategories() {
        return categoryDao.getAllCategories();
    }

    LiveData<Category> getCategoryById(int id) {
        return categoryDao.getCategoryById(id);
    }

    // --- Transactions ---


    void insertTransaction(Transaction transaction) {
        ManagementDatabase.databaseWriteExecutor.execute(() -> {
            transactionDao.insert(transaction);
        });
    }

    void updateTransaction(Transaction transaction) {
        ManagementDatabase.databaseWriteExecutor.execute(() -> {
            transactionDao.update(transaction);
        });
    }

    void deleteTransaction(Transaction transaction) {
        ManagementDatabase.databaseWriteExecutor.execute(() -> {
            transactionDao.delete(transaction);
        });
    }

    LiveData<List<Transaction>> getAllTransactions() {

        return transactionDao.getAllTransactions();
    }

    public void deleteAllTransactions() {
        ManagementDatabase.databaseWriteExecutor.execute(() -> {
            transactionDao.deleteAllTransaction();
        });
    }

    LiveData<List<Transaction>> getTransactionsByType(String type) {
        return transactionDao.getTransactionsByType(type);

    }

    LiveData<List<Transaction>> getTransactionsByCategory(int categoryId) {
        return transactionDao.getTransactionsByCategory(categoryId);

    }

    LiveData<Double> getTotalIncome() {
        return transactionDao.getTotalIncome();
    }

    LiveData<Double> getTotalExpense() {
        return transactionDao.getTotalExpense();

    }
    LiveData<List<Transaction>> getAllLastTransactions(){
        return transactionDao.getAllLastTransactions();
    }
    public LiveData<Transaction> getTransactionById(int id){
        return transactionDao.getTransactionById(id);
    }

    LiveData<List<Transaction>> getAllTransactionsNewest(){
        return transactionDao.getAllTransactionsNewest();

    }

    LiveData<List<Transaction>> getAllTransactionsOldest(){
        return transactionDao.getAllTransactionsOldest();
    }

    void reassignTransactions(int oldId, int newId, Category category){
        new Thread(() -> {
            transactionDao.reassignTransactions(oldId, newId);
            categoryDao.delete(category);

        }).start();
    }


    // --- Budgets ---


    void insertBudget(Budget budget) {
        ManagementDatabase.databaseWriteExecutor.execute(() -> {
            budgetDao.insert(budget);
        });
    }

    void updateBudget(Budget budget) {
        ManagementDatabase.databaseWriteExecutor.execute(() -> {
            budgetDao.update(budget);
        });
    }

    void deleteBudget(Budget budget) {
        ManagementDatabase.databaseWriteExecutor.execute(() -> {
            budgetDao.delete(budget);
        });
    }

    LiveData<List<Budget>> getAllBudgets() {
        return budgetDao.getAllBudgets();
    }

    Budget getBudgetForCategoryMonth(int categoryId, int month, int year) {
        return budgetDao.getBudgetForCategoryMonth(categoryId, month, year);
    }

    // --- Settings ---


    void insertSetting(Setting setting) {
        ManagementDatabase.databaseWriteExecutor.execute(() -> {
            settingDao.insert(setting);
        });
    }

    void updateSetting(Setting setting) {
        ManagementDatabase.databaseWriteExecutor.execute(() -> {
            settingDao.update(setting);
        });
    }

    void deleteSetting(Setting setting) {
        ManagementDatabase.databaseWriteExecutor.execute(() -> {
            settingDao.delete(setting);
        });
    }

    public LiveData<Integer> getTransactionsCountByCategory(int catId) {
        return categoryDao.getTransactionsCountByCategory(catId);
    }




    LiveData<List<Setting>> getAllSettings() {
        return settingDao.getAllSettings();
    }

    LiveData<String> getValueByKey(String key) {
        return settingDao.getValueByKey(key);
    }
}






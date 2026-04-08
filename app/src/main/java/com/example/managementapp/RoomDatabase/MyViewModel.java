package com.example.managementapp.RoomDatabase;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

public class MyViewModel extends AndroidViewModel {

   MyRepository repository;

    public MyViewModel(@NonNull Application application) {
        super(application);
        repository = new MyRepository(application);


    }

    public void insertCategory(Category category) {
        repository.insertCategory(category);
    }

     public void updateCategory(Category category) {
            repository.updateCategory(category);

    }

     public void deleteCategory(Category category) {

            repository.deleteCategory(category);

    }

    public LiveData<List<Category>> getAllCategories() {
        return repository.getAllCategories();
    }

    public LiveData<Category> getCategoryById(int id) {
        return repository.getCategoryById(id);
    }

    // --- Transactions ---


    public Boolean insertTransaction(Transaction transaction) {
        repository.insertTransaction(transaction);
        return true;
    }

    public boolean updateTransaction(Transaction transaction) {
        repository.updateTransaction(transaction);

        return true;
    }

    public void deleteTransaction(Transaction transaction) {
        repository.deleteTransaction(transaction);

    }

    public LiveData<List<Transaction>> getAllTransactions() {

        return repository.getAllTransactions();
    }

    LiveData<List<Transaction>> getTransactionsByType(String type) {
        return repository.getTransactionsByType(type);

    }

    public LiveData<List<Transaction>> getTransactionsByCategory(int categoryId) {
        return repository.getTransactionsByCategory(categoryId);

    }

    public void reassignTransactions(int oldId, int newId, Category category) {
        repository.reassignTransactions(oldId, newId, category);
    }
    LiveData<Double> getTotalIncome() {
        return repository.getTotalIncome();
    }

    LiveData<Double> getTotalExpense() {
        return repository.getTotalExpense();

    }
    public LiveData<List<Transaction>> getAllLastTransactions(){
        return repository.getAllLastTransactions();
    }

    public LiveData<Transaction> getTransactionById(int id){
        return repository.getTransactionById(id);
    }

    public LiveData<List<Transaction>> getAllTransactionsNewest(){
        return repository.getAllTransactionsNewest();

    }

    public LiveData<List<Transaction>> getAllTransactionsOldest(){
        return repository.getAllTransactionsOldest();
    }

    // --- Budgets ---


    void insertBudget(Budget budget) {
        repository.insertBudget(budget);
    }

    void updateBudget(Budget budget) {
        repository.updateBudget(budget);
    }

    void deleteBudget(Budget budget) {
        repository.deleteBudget(budget);
    }

    LiveData<List<Budget>> getAllBudgets() {
        return repository.getAllBudgets();
    }

    Budget getBudgetForCategoryMonth(int categoryId, int month, int year) {
        return repository.getBudgetForCategoryMonth(categoryId, month, year);
    }

    // --- Settings ---


    void insertSetting(Setting setting) {
        repository.insertSetting(setting);
    }

    void updateSetting(Setting setting) {
        repository.updateSetting(setting);
    }


    void deleteSetting(Setting setting) {
        repository.deleteSetting(setting);
    }

    LiveData<List<Setting>> getAllSettings() {
        return repository.getAllSettings();
    }

    public LiveData<String> getValueByKey(String key) {
        return repository.getValueByKey(key);
    }

    public void updateSetting(String key, String value) {
        // repository هو الكائن الذي يتواصل مع الـ DAO
        repository.insertSetting(new Setting(key, value));
    }

    public void resetAllData() {
        repository.deleteAllTransactions();
    }

}





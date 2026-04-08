package com.example.managementapp;


import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.View;

import com.example.managementapp.RoomDatabase.Category;
import com.example.managementapp.RoomDatabase.MyViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

public class Utils {
    private static final String PREF_NAME = "AppPrefs";
    private static final String KEY_CURRENCY = "currency";
    public static void insertCategoriesData(MyViewModel vm){
        vm.insertCategory(new Category("Food", "ic_food", "#FF5722"));
        vm.insertCategory(new Category("Transport", "ic_transport", "#03A9F4"));
        vm.insertCategory(new Category("Bills", "ic_bills", "#9C27B0"));
        vm.insertCategory(new Category("Salary", "ic_salary", "#4CAF50"));
        vm.insertCategory(new Category("Shopping", "ic_shopping", "#FFC107"));
    }

    public static void showSnackBar(View view, String message, String colorHex) {
        Snackbar snackbar = Snackbar.make(view, message, Snackbar.LENGTH_SHORT);
        snackbar.setBackgroundTint(Color.parseColor(colorHex));
        snackbar.setTextColor(Color.WHITE);
        snackbar.show();
    }

    public static void saveCurrency(Context context, String currency) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_CURRENCY, currency).apply();
    }

    public static String getCurrency(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_CURRENCY, "USD ($)");
    }

    public static void showConfirmDialog(Context context, String title, String message, Runnable onConfirm, Runnable onCancel) {
        new MaterialAlertDialogBuilder(context)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("Confirm", (dialog, which) -> {
                    if (onConfirm != null) onConfirm.run();
                })
                .setNegativeButton("Cancel", (dialog, which) -> {
                    if (onCancel != null) onCancel.run();
                })
                .show();
    }

}
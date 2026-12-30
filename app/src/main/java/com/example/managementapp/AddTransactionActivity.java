package com.example.managementapp;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.managementapp.RoomDatabase.Category;
import com.example.managementapp.RoomDatabase.MyViewModel;
import com.example.managementapp.RoomDatabase.Transaction;
import com.example.managementapp.databinding.ActivityAddTransactionBinding;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class AddTransactionActivity extends AppCompatActivity {
    private ActivityAddTransactionBinding binding;
    private MyViewModel myViewModel;
    private List<Category> allCategories = new ArrayList<>();
    private ArrayAdapter<Category> spinnerAdapter;

    private int transactionId = -1;
    private Date selectedDate = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddTransactionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        myViewModel = new ViewModelProvider(this).get(MyViewModel.class);

        setupSpinner();

        myViewModel.getAllCategories().observe(this, categories -> {
            if (categories != null && !categories.isEmpty()) {
                allCategories.clear();
                allCategories.addAll(categories);
                spinnerAdapter.notifyDataSetChanged();

                // اذا احنا في شاشه التعديل
                checkForUpdate();
            }
        });

        setupDatePicker();

        binding.backBT.setOnClickListener(v -> finish());

        // زر الحفظ
        binding.btnSave.setOnClickListener(v -> saveOrUpdateTransaction(false));

        // زر التعديل
        binding.btnUpdate.setOnClickListener(v -> saveOrUpdateTransaction(true));
    }

    private void checkForUpdate() {
        Intent intent = getIntent();
        transactionId = intent.getIntExtra("id", -1);

        if (transactionId != -1) {
            binding.btnSave.setVisibility(View.GONE);
            binding.btnUpdate.setVisibility(View.VISIBLE);

            myViewModel.getTransactionById(transactionId).observe(this, transaction -> {
                if (transaction != null) {
                    binding.etAmount.setText(String.valueOf(transaction.getAmount()));
                    binding.noteTI.setText(transaction.getNote());
                    // type in radio
                    if ("Income".equals(transaction.getType())) {
                        binding.radioGroupType.check(R.id.rbIncome);
                    } else {
                        binding.radioGroupType.check(R.id.rbExpense);
                    }

                    // date
                    selectedDate = transaction.getDate();
                    if (selectedDate != null) {
                        Calendar calendar = Calendar.getInstance();
                        calendar.setTime(selectedDate);
                        String dateStr = calendar.get(Calendar.DAY_OF_MONTH) + "/" + (calendar.get(Calendar.MONTH) + 1) + "/" + calendar.get(Calendar.YEAR);
                        binding.tvDate.setText(dateStr);
                    }

                    // selecte category in spennar
                    for (int i = 0; i < allCategories.size(); i++) {
                        if (allCategories.get(i).getId() == transaction.getCategoryId()) {
                            binding.spCategory.setSelection(i);
                            break;
                        }
                    }
                }
            });
        } else {
            binding.btnSave.setVisibility(View.VISIBLE);
            binding.btnUpdate.setVisibility(View.GONE);
        }
    }

    private void setupDatePicker() {
        binding.tvDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            if (selectedDate != null) {
                calendar.setTime(selectedDate);
            }

            new DatePickerDialog(this, (view, year, month, day) -> {
                String dateStr = day + "/" + (month + 1) + "/" + year;
                binding.tvDate.setText(dateStr);

                Calendar selectedCal = Calendar.getInstance();
                selectedCal.set(year, month, day);
                selectedDate = selectedCal.getTime();

            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
        });
    }

    private void saveOrUpdateTransaction(boolean isUpdate) {
        String amountStr = binding.etAmount.getText().toString().trim();
        int checkedTypeId = binding.radioGroupType.getCheckedRadioButtonId();
        Category selectedCategory = (Category) binding.spCategory.getSelectedItem();

        if (amountStr.isEmpty()) {
            binding.etAmount.setError("Amount required");
            return;
        }
        if (checkedTypeId == -1 || selectedCategory == null || selectedDate == null) {
            Utils.showSnackBar(binding.getRoot(),"Please complete all fields", "#F44336");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            binding.etAmount.setError("Enter a valid amount");
            return;
        }
        String type = (checkedTypeId == R.id.rbIncome) ? "Income" : "Expense";
        String note = binding.noteTI.getText().toString().trim();

        Transaction transaction = new Transaction(amount, type, selectedCategory.getId(), selectedDate, note);

        if (isUpdate) {
            transaction.setId(transactionId);
            myViewModel.updateTransaction(transaction);
            Utils.showSnackBar(binding.getRoot(),"Updated Successfully", "#2196F3");
            finish();
        } else {
            myViewModel.insertTransaction(transaction);
            clearFields();
            Utils.showSnackBar(binding.getRoot(),"Saved Successfully", "#2196F3");
        }
    }

    private void setupSpinner() {
        spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, allCategories);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spCategory.setAdapter(spinnerAdapter);
    }

    private void clearFields() {
        binding.etAmount.setText("");
        binding.noteTI.setText("");
        binding.tvDate.setText("Select Date");
        selectedDate = null;

        binding.radioGroupType.clearCheck();

        if (allCategories.size() > 0) {
            binding.spCategory.setSelection(0);
        }
        binding.tilAmount.setError(null);

    }
}
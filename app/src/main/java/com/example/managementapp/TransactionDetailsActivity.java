package com.example.managementapp;

import static androidx.core.content.ContentProviderCompat.requireContext;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.managementapp.RoomDatabase.MyViewModel;
import com.example.managementapp.RoomDatabase.Transaction;
import com.example.managementapp.databinding.ActivityTransactionDetailsBinding;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class TransactionDetailsActivity extends AppCompatActivity {

    private ActivityTransactionDetailsBinding binding;
    private MyViewModel vm;
    private int transactionId;
    private Transaction currentTransaction;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTransactionDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        vm = new ViewModelProvider(this).get(MyViewModel.class);
        transactionId = getIntent().getIntExtra("id", -1);

        if (transactionId != -1) {
            loadTransactionData();
        }

        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnDeleteDetail.setOnClickListener(v -> showDeleteConfirmDialog());

        binding.btnEditDetail.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddTransactionActivity.class);
            intent.putExtra("id", transactionId);
            startActivity(intent);
        });

        binding.btnShareDetail.setOnClickListener(v -> shareTransaction());
    }

    private void loadTransactionData() {
        vm.getTransactionById(transactionId).observe(this, transaction -> {
            if (transaction != null) {
                currentTransaction = transaction;
                displayDetails(transaction);
            }
        });
    }

    private void displayDetails(Transaction t) {
        binding.tvDetailAmount.setText(String.format("$ %.2f", t.getAmount()));
        binding.tvDetailType.setText(t.getType());
        binding.tvDetailNote.setText(t.getNote().isEmpty() ? "No notes" : t.getNote());

        SimpleDateFormat sdf = new SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault());
        binding.tvDetailDate.setText(sdf.format(t.getDate()));

        vm.getCategoryById(t.getCategoryId()).observe(this, category -> {
            if (category != null) binding.tvDetailCategory.setText(category.getName());
        });

        if (t.getType().equalsIgnoreCase("Income")) {
            binding.tvDetailType.setTextColor(android.graphics.Color.parseColor("#4CAF50"));
        } else {
            binding.tvDetailType.setTextColor(android.graphics.Color.parseColor("#F44336"));
        }
    }

    private void shareTransaction() {
        if (currentTransaction == null) {
            return;
        }

        String shareText = "Transaction details\n"
                + "Type: " + binding.tvDetailType.getText() + "\n"
                + "Amount: " + binding.tvDetailAmount.getText() + "\n"
                + "Category: " + binding.tvDetailCategory.getText() + "\n"
                + "Date: " + binding.tvDetailDate.getText() + "\n"
                + "Note: " + binding.tvDetailNote.getText();

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
        startActivity(Intent.createChooser(shareIntent, "Share transaction"));
    }

    private void showDeleteConfirmDialog() {
        Utils.showConfirmDialog(
                this,
                "Delete Transaction",
                "Are you sure?",
                () -> {
                    vm.deleteTransaction(currentTransaction);
                    finish();
                },null
        );
    }
}
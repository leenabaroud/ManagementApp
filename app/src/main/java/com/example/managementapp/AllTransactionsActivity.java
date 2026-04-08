package com.example.managementapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.managementapp.Adapter.TransactionAdapter;
import com.example.managementapp.RoomDatabase.MyViewModel;
import com.example.managementapp.RoomDatabase.Transaction;
import com.example.managementapp.databinding.ActivityAllTransactionsBinding;

import java.util.ArrayList;

public class AllTransactionsActivity extends AppCompatActivity {

    private ActivityAllTransactionsBinding binding;
    private MyViewModel vm;
    private TransactionAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAllTransactionsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        vm = new ViewModelProvider(this).get(MyViewModel.class);

        setupRecyclerView();
        loadData();

        binding.btnBack.setOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        adapter = new TransactionAdapter(new ArrayList<>(), this, new TransactionAdapter.OnTransactionClickListener() {
            @Override
            public void onDelete(Transaction transaction) {
                vm.deleteTransaction(transaction);
            }

            @Override
            public void onEdit(Transaction transaction) {
                Intent intent = new Intent(AllTransactionsActivity.this, AddTransactionActivity.class);
                intent.putExtra("id", transaction.getId());
                startActivity(intent);
            }
        });

        binding.rvAllTransactions.setLayoutManager(new LinearLayoutManager(this));
        binding.rvAllTransactions.setAdapter(adapter);
    }

    private void loadData() {
        vm.getAllTransactions().observe(this, list -> {
            if (list != null) {
                adapter.setList(list);
                binding.tvEmptyState.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
            }
        });
    }
}
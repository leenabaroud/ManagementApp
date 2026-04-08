package com.example.managementapp;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.managementapp.Adapter.CategoryAdapter;
import com.example.managementapp.RoomDatabase.Category;
import com.example.managementapp.RoomDatabase.MyViewModel;
import com.example.managementapp.RoomDatabase.Transaction;
import com.example.managementapp.databinding.ActivityCategoriesBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

public class CategoryActivity extends AppCompatActivity {


    private ActivityCategoriesBinding binding;
    private MyViewModel vm;
    private CategoryAdapter adapter;
    private List<Category> allCategories = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCategoriesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        vm = new ViewModelProvider(this).get(MyViewModel.class);

        setupRecyclerView();
        observeCategories();

        binding.fabAddCategory.setOnClickListener(v -> showCategoryDialog(null));
    }

    private void setupRecyclerView() {
        adapter = new CategoryAdapter(new ArrayList<>(), new CategoryAdapter.OnCategoryClickListener() {
            @Override
            public void onEdit(Category category) {
                showCategoryDialog(category);
            }

            @Override
            public void onDelete(Category category) {
                checkAndDeleteCategory(category);
            }
        });

        binding.rvCategories.setLayoutManager(new LinearLayoutManager(this));
        binding.rvCategories.setAdapter(adapter);
    }

    private void observeCategories() {
        vm.getAllCategories().observe(this, categories -> {
            if (categories != null) {
                allCategories = categories;
                adapter.setList(categories);
            }
        });
    }

    private void showCategoryDialog(Category categoryToEdit) {

        TextInputLayout textInputLayout = new TextInputLayout(this);
        textInputLayout.setPadding(45, 20, 45, 0);
        textInputLayout.setHint("Category Name");

        EditText input = new EditText(this);
        if (categoryToEdit != null) {
            input.setText(categoryToEdit.getName());
        }

        textInputLayout.addView(input);

        new MaterialAlertDialogBuilder(this)
                .setTitle(categoryToEdit == null ? "Add Category" : "Edit Category")
                .setView(textInputLayout)
                .setPositiveButton("Save", (dialog, which) -> {

                    String name = input.getText().toString().trim();

                    if (name.isEmpty()) {
                        Toast.makeText(this, "Name required", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    for (Category c : allCategories) {
                        if (c.getName().equalsIgnoreCase(name) &&
                                (categoryToEdit == null || c.getId() != categoryToEdit.getId())) {

                            Toast.makeText(this, "Already exists", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    }

                    if (categoryToEdit == null) {
                        vm.insertCategory(new Category(name, "ic_default", "#2196F3"));
                    } else {
                        categoryToEdit.setName(name);
                        vm.updateCategory(categoryToEdit);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }


    private void checkAndDeleteCategory(Category categoryToDelete) {

        LiveData<List<Transaction>> liveData = vm.getTransactionsByCategory(categoryToDelete.getId());

        liveData.observe(this, transactions -> {

            if (transactions != null) {
                liveData.removeObservers(this);

                int count = transactions.size();
                showReassignAndDeleteDialog(categoryToDelete, count);
            }
        });
    }

    private void showReassignAndDeleteDialog(Category categoryToDelete, int count) {

        List<Category> alternativeCategories = new ArrayList<>();

        for (Category c : allCategories) {
            if (c.getId() != categoryToDelete.getId()) {
                alternativeCategories.add(c);
            }
        }

        if (alternativeCategories.isEmpty()) {
            Toast.makeText(this, "Add another category first", Toast.LENGTH_LONG).show();
            return;
        }

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_category, null);

        TextView tvMessage = dialogView.findViewById(R.id.tvMessage);
        Spinner spinner = dialogView.findViewById(R.id.targetCategorySpinner);

        if (count == 0) {
            tvMessage.setText("No transactions. Select category for future use:");
        } else {
            tvMessage.setText("This category has " + count + " transactions. Move them to:");
        }

        ArrayAdapter<Category> spinnerAdapter =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, alternativeCategories);

        spinner.setAdapter(spinnerAdapter);

        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this)
                .setTitle("Move & Delete")
                .setView(dialogView)
                .setCancelable(false)
                .setPositiveButton("Transfer & Delete", (dialog, which) -> {

                    Category targetCategory = (Category) spinner.getSelectedItem();

                    if (targetCategory == null) {
                        Toast.makeText(this, "Select category", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    vm.reassignTransactions(categoryToDelete.getId(), targetCategory.getId(), categoryToDelete);

                    Toast.makeText(this, "Moved successfully", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null);

        AlertDialog dialog = builder.create();

        dialog.getWindow().setBackgroundDrawableResource(R.drawable.dialog_background);
        dialog.show();
    }


}

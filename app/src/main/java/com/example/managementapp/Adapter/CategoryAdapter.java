package com.example.managementapp.Adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.managementapp.RoomDatabase.Category;
import com.example.managementapp.databinding.ItemCategoryBinding;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CatHolder> {

    private List<Category> list;
    private final OnCategoryClickListener listener;

    public interface OnCategoryClickListener {
        void onEdit(Category category);
        void onDelete(Category category);
    }

    public CategoryAdapter(List<Category> list, OnCategoryClickListener listener) {
        this.list = list;
        this.listener = listener;
    }

    public void setList(List<Category> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CatHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCategoryBinding binding = ItemCategoryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CatHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CatHolder holder, int position) {
        Category category = list.get(position);
        holder.binding.tvCategoryName.setText(category.getName());

        holder.binding.btnEditCategory.setOnClickListener(v -> listener.onEdit(category));

        holder.binding.btnDeleteCategory.setOnClickListener(v -> listener.onDelete(category));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class CatHolder extends RecyclerView.ViewHolder {
        ItemCategoryBinding binding;
        public CatHolder(ItemCategoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
package com.example.managementapp.Adapter;

import static androidx.core.content.ContentProviderCompat.requireContext;
import static androidx.core.content.ContextCompat.startActivity;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.ViewModelProvider;
import androidx.lifecycle.ViewModelStoreOwner;
import androidx.recyclerview.widget.RecyclerView;

import com.example.managementapp.AddTransactionActivity;
import com.example.managementapp.RoomDatabase.MyViewModel;
import com.example.managementapp.RoomDatabase.Transaction;
import com.example.managementapp.TransactionDetailsActivity;
import com.example.managementapp.Utils;
import com.example.managementapp.databinding.ItemTransactionBinding;
import java.util.List;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {

    private List<Transaction> transactions;
    private OnTransactionClickListener listener;
    private Context context;

    public TransactionAdapter(List<Transaction> transactions, Context context,OnTransactionClickListener listener) {
        this.transactions = transactions;
        this.context =context;
        this.listener = listener;
    }

    // دالة لتحديث الليستا عند البحث أو الحذف
    public void setList(List<Transaction> newList) {
        this.transactions = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTransactionBinding binding = ItemTransactionBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new TransactionViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        Transaction t = transactions.get(position);

        String currentCurrency = Utils.getCurrency(context);
        String symbol = currentCurrency.substring(currentCurrency.indexOf("(") + 1, currentCurrency.indexOf(")"));

        holder.amountTV.setText(t.getAmount() + " " + symbol);

       MyViewModel vm = new ViewModelProvider((ViewModelStoreOwner)context).get(MyViewModel.class);
        vm.getCategoryById(t.getCategoryId()).observe((LifecycleOwner) context, category -> {
            if (category != null) {
                holder.categoryTV.setText(category.getName());
            }

        });
        holder.noteTV.setText(t.getNote());
        holder.dateTV.setText(String.valueOf(t.getDate()));

        if ("Income".equalsIgnoreCase(t.getType())) {
            holder.binding.typeIndicator.setBackgroundColor(Color.parseColor("#03A9F4"));
        } else {
            holder.binding.typeIndicator.setBackgroundColor(Color.parseColor("#F44336"));
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, TransactionDetailsActivity.class);
            intent.putExtra("id", t.getId());
            context.startActivity(intent);
        });

        holder.binding.editBtn.setOnClickListener(v -> {
            Transaction currentTransaction = transactions.get(position);
            listener.onEdit(currentTransaction);
        });
    }

    @Override
    public int getItemCount() {
        return transactions.size();
    }

    class TransactionViewHolder extends RecyclerView.ViewHolder {
        TextView amountTV, categoryTV, dateTV, noteTV;
        ItemTransactionBinding binding;

        public TransactionViewHolder(ItemTransactionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;

            amountTV = binding.amountTV;
            categoryTV = binding.categoryTV;
            dateTV = binding.dateTV;
            noteTV = binding.noteTV;
        }
    }

    public interface OnTransactionClickListener {
        void onDelete(Transaction transaction);
        void onEdit(Transaction transaction);
    }

}
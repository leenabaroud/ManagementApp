package com.example.managementapp;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.managementapp.Adapter.TransactionAdapter;
import com.example.managementapp.RoomDatabase.Category;
import com.example.managementapp.RoomDatabase.MyViewModel;
import com.example.managementapp.RoomDatabase.Transaction;
import com.example.managementapp.databinding.HomeFragmentBinding;
import com.example.managementapp.databinding.TransactionFragmentBinding;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.RecyclerView;

import android.graphics.Color;

public class TransactionsFragment extends Fragment {
    TransactionAdapter adapter;
    MyViewModel vm;
    List<Transaction> transactionList = new ArrayList<>();
    Map<Integer, String> categoryMap = new HashMap<>();

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;


    public TransactionsFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
//     * @param param1 Parameter 1.
//     * @param param2 Parameter 2.
     * @return A new instance of fragment BlankFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static TransactionsFragment newInstance() {
        TransactionsFragment fragment = new TransactionsFragment();
        Bundle args = new Bundle();
//        args.putString(ARG_PARAM1, param1);
//        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        TransactionFragmentBinding binding = TransactionFragmentBinding.inflate(inflater, container, false);

        vm = new ViewModelProvider(this).get(MyViewModel.class);

        adapter = new TransactionAdapter(new ArrayList<>(),requireContext(), new TransactionAdapter.OnTransactionClickListener() {
            @Override
            public void onDelete(Transaction transaction) {
            }

            @Override
            public void onEdit(Transaction transaction) {
                Intent intent = new Intent(requireContext(), AddTransactionActivity.class);
                // برسل انا ال id لشاشه الadd علشان اعدل و بجيب بيانات من خلال ال id
                intent.putExtra("id", transaction.getId());
                startActivity(intent);
            }        });

        binding.allTransactionsRV.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.allTransactionsRV.setAdapter(adapter);

        vm.getAllTransactions().observe(getViewLifecycleOwner(), list -> {
            if (list != null) {
                transactionList = list;
                adapter.setList(list);
                binding.emptyStateTV.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
            }
        });

        vm.getAllCategories().observe(getViewLifecycleOwner(), categories -> {
            categoryMap.clear();
            for (Category c : categories) {
                categoryMap.put(c.getId(), c.getName());
            }
        });

        binding.btnSort.setOnClickListener(v -> {
            androidx.appcompat.widget.PopupMenu popup = new androidx.appcompat.widget.PopupMenu(requireContext(), v);
            popup.getMenu().add("Newest First (Newest)");
            popup.getMenu().add("Oldest First (Oldest)");

            popup.setOnMenuItemClickListener(item -> {
                if (item.getTitle().equals("Newest First (Newest)")) {
                    transactionList.sort((t1, t2) -> t2.getDate().compareTo(t1.getDate()));
                } else {
                    transactionList.sort((t1, t2) -> t1.getDate().compareTo(t2.getDate()));
                }

                adapter.setList(transactionList);
                return true;
            });
            popup.show();
        });

        // Search WithNoteAndCategory
        binding.searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) { return false; }
            @Override
            public boolean onQueryTextChange(String newText) {
                filterWithNoteAndCategory(newText);
                return true;
            }
        });
            //  الحذف بالسحب
        ItemTouchHelper.SimpleCallback simpleCallback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                Transaction transactionToDelete = transactionList.get(position);
                // بعرض ديلوق لو مستخدم بدو يحذف
                Utils.showConfirmDialog(
                        requireContext(),
                        "Delete Transaction",
                        "Are you sure?",
                        () -> vm.deleteTransaction(transactionToDelete),
                        () -> adapter.notifyItemChanged(position)
                );
            }
        };
        new ItemTouchHelper(simpleCallback).attachToRecyclerView(binding.allTransactionsRV);
        return binding.getRoot();
    }

    private void filterWithNoteAndCategory(String text) {
        List<Transaction> filteredList = new ArrayList<>();

        for (Transaction item : transactionList) {

            String note = item.getNote() != null ? item.getNote().toLowerCase() : "";
            String categoryName = categoryMap.get(item.getCategoryId());
            if (categoryName == null) categoryName = "";

            if (note.contains(text.toLowerCase()) ||
                    categoryName.toLowerCase().contains(text.toLowerCase())) {

                filteredList.add(item);
            }
        }

        adapter.setList(filteredList);
    }
}


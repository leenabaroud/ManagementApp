package com.example.managementapp;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.managementapp.Adapter.TransactionAdapter;
import com.example.managementapp.RoomDatabase.MyViewModel;
import com.example.managementapp.RoomDatabase.Transaction;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.example.managementapp.databinding.HomeFragmentBinding;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class HomeFragment extends Fragment {

    private HomeFragmentBinding binding;
    private MyViewModel vm;
    private TransactionAdapter adapter;
    private Calendar selectedDate = Calendar.getInstance();

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;


    public HomeFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment BlankFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static HomeFragment newInstance() {
        HomeFragment fragment = new HomeFragment();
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
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = HomeFragmentBinding.inflate(inflater, container, false);
        vm = new ViewModelProvider(this).get(MyViewModel.class);

        setupRecyclerWithAction();
        updateCurrentMonth();

        getData();

        binding.dateSelector.setOnClickListener(v -> showMonthYearPicker());

        binding.btnSeeAll.setOnClickListener(v -> {
             Intent intent = new Intent(requireContext(), AllTransactionsActivity.class);
             startActivity(intent);
        });

        binding.btnReports.setOnClickListener(v -> {
            Fragment reportsFragment = new ReportsFragment();

            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragmentsContainer1, reportsFragment)
                    .addToBackStack(null)
                    .commit();
        });

        binding.addFab.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), AddTransactionActivity.class);
            startActivity(intent);
        });

        return binding.getRoot();
    }

    private void updateCurrentMonth() {
        // اني اختار هذا الشهر الحالي بشكل ديفلت
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
        binding.tvCurrentMonth.setText(sdf.format(selectedDate.getTime()));
    }

    private void showMonthYearPicker() {
        DatePickerDialog dialog = new DatePickerDialog(requireContext(), (view, year, month, day) -> {
            selectedDate.set(Calendar.YEAR, year);
            selectedDate.set(Calendar.MONTH, month);
            updateCurrentMonth();
            getData();
        }, selectedDate.get(Calendar.YEAR), selectedDate.get(Calendar.MONTH), 1);

        dialog.show();
    }

    private void setupRecyclerWithAction() {
        adapter = new TransactionAdapter(new ArrayList<>(), requireContext(), new TransactionAdapter.OnTransactionClickListener() {
            @Override public void onDelete(Transaction t) { vm.deleteTransaction(t); }
            @Override public void onEdit(Transaction t) {
                Intent intent = new Intent(requireContext(), AddTransactionActivity.class);
                // برسل انا ال id لشاشه الadd علشان اعدل و بجيب بيانات من خلال ال id
                intent.putExtra("id", t.getId());
                startActivity(intent);
            }
        });

        binding.recentTransactionsRV.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recentTransactionsRV.setAdapter(adapter);
        binding.recentTransactionsRV.setNestedScrollingEnabled(false);
    }

    private void getData() {
        vm.getAllTransactions().observe(getViewLifecycleOwner(), transactions -> {
            if (transactions != null) {
                List<Transaction> filteredList = new ArrayList<>();

                for (Transaction t : transactions) {
                    if (t.getDate() != null) {
                        Calendar tDate = Calendar.getInstance();

                        tDate.setTime(t.getDate());

                        if (tDate.get(Calendar.MONTH) == selectedDate.get(Calendar.MONTH) &&
                                tDate.get(Calendar.YEAR) == selectedDate.get(Calendar.YEAR)) {
                            filteredList.add(t);
                        }
                    }
                }

                calculateAndDisplay(filteredList);
                adapter.setList(filteredList);
            }
        });
    }

    private void calculateAndDisplay(List<Transaction> transactions) {
        double income = 0;
        double expense = 0;

        for (Transaction t : transactions) {
            if (t.getType().equalsIgnoreCase("Income")) {
                income += t.getAmount();
            } else {
                expense += t.getAmount();
            }
        }

        double balance = income - expense;
        String currentCurrency = Utils.getCurrency(getContext());
        String symbol = currentCurrency.substring(currentCurrency.indexOf("(") + 1, currentCurrency.indexOf(")"));

        binding.totalBalanceTV.setText(String.format(symbol +" %.2f", balance));
        binding.incomeTV.setText(String.format("+ "+symbol +" %.2f", income));
        binding.expenseTV.setText(String.format("- "+symbol +"  %.2f", expense));

        updatePieChart((float) income, (float) expense);
    }

    private void updatePieChart(float income, float expense) {
        ArrayList<PieEntry> entries = new ArrayList<>();
        if (income > 0) entries.add(new PieEntry(income, "Income"));
        if (expense > 0) entries.add(new PieEntry(expense, "Expenses"));

        PieDataSet dataSet = new PieDataSet(entries, "");
        int[] colors = {Color.parseColor("#4CAF50"), Color.parseColor("#F44336")};
        dataSet.setColors(colors);
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(12f);
        dataSet.setSliceSpace(3f);

        PieData data = new PieData(dataSet);
        binding.reportingChart.setData(data);

        // Chart
        binding.reportingChart.setUsePercentValues(true);
        binding.reportingChart.getDescription().setEnabled(false);
        binding.reportingChart.setHoleRadius(50f);
        binding.reportingChart.setTransparentCircleRadius(55f);
        binding.reportingChart.getLegend().setEnabled(false);
        binding.reportingChart.animateY(800);
        binding.reportingChart.invalidate();
    }
}

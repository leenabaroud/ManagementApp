package com.example.managementapp;

import android.graphics.Color;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.managementapp.RoomDatabase.Category;
import com.example.managementapp.RoomDatabase.MyViewModel;
import com.example.managementapp.RoomDatabase.Transaction;
import com.example.managementapp.databinding.ReportsFragmentBinding;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;


public class ReportsFragment extends Fragment {
    private ReportsFragmentBinding binding;
     MyViewModel vm;
     Calendar calendar;
     List<Transaction> allTransactions = new ArrayList<>();
     Map<Integer, String> categoryNamesMap = new HashMap<>();

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;


    public ReportsFragment() {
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
    public static ReportsFragment newInstance() {
        ReportsFragment fragment = new ReportsFragment();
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
        binding = ReportsFragmentBinding.inflate(inflater, container, false);
        vm = new ViewModelProvider(this).get(MyViewModel.class);
        calendar = Calendar.getInstance();

        updateDateUI();
        setupListeners();
        getData();

        return binding.getRoot();
    }

    private void updateDateUI() {
        String monthName = calendar.getDisplayName(Calendar.MONTH, Calendar.LONG, Locale.getDefault());
        int year = calendar.get(Calendar.YEAR);
        binding.tvSelectedDate.setText(monthName + " " + year);
    }
    private void setupListeners() {
        binding.btnNextMonth.setOnClickListener(v -> {
            calendar.add(Calendar.MONTH, 1);
            updateDate();
        });

        binding.btnPrevMonth.setOnClickListener(v -> {
            calendar.add(Calendar.MONTH, -1);
            updateDate();
        });

        binding.reportsTabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                processAndShowData(allTransactions, tab.getPosition());
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }


    private void getData() {
        vm.getAllCategories().observe(getViewLifecycleOwner(), categories -> {
            if (categories != null) {
                for (Category c : categories) {
                    categoryNamesMap.put(c.getId(), c.getName());
                }
                fetchTransactions();
            }
        });
    }

    private void fetchTransactions() {
        vm.getAllTransactions().observe(getViewLifecycleOwner(), transactions -> {
            if (transactions != null) {
                this.allTransactions = transactions;
                processAndShowData(transactions, binding.reportsTabLayout.getSelectedTabPosition());
            }
        });
    }

    private void processAndShowData(List<Transaction> list, int tabIndex) {
        ArrayList<PieEntry> pieEntries = new ArrayList<>();
        Map<String, Float> categoryMap = new HashMap<>();

        int selectedMonth = calendar.get(Calendar.MONTH);
        int selectedYear = calendar.get(Calendar.YEAR);

        for (Transaction t : list) {
            Calendar tCal = Calendar.getInstance();
            tCal.setTime(t.getDate());

            if (tCal.get(Calendar.MONTH) == selectedMonth && tCal.get(Calendar.YEAR) == selectedYear) {

                if (tabIndex == 1 && !t.getType().equalsIgnoreCase("Expense")) continue;
                if (tabIndex == 2 && !t.getType().equalsIgnoreCase("Income")) continue;

                // get Category
                String categoryName = categoryNamesMap.getOrDefault(t.getCategoryId(), "Unknown");

                categoryMap.put(categoryName, categoryMap.getOrDefault(categoryName, 0f) + (float) t.getAmount());
            }
        }

        for (Map.Entry<String, Float> entry : categoryMap.entrySet()) {
            pieEntries.add(new PieEntry(entry.getValue(), entry.getKey()));
        }

        drawPieChart(pieEntries, tabIndex);
        drawBarChart(list);
        drawLineChart(list);
    }

    private void drawPieChart(ArrayList<PieEntry> entries, int tabIndex) {
        PieDataSet dataSet = new PieDataSet(entries, "");

        int[] myColors = {
                Color.parseColor("#2196F3"), Color.parseColor("#4CAF50"),
                Color.parseColor("#F44336"), Color.parseColor("#FF9800"),
                Color.parseColor("#9C27B0"), Color.parseColor("#00BCD4")
        };
        dataSet.setColors(myColors);
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(14f);

        PieData data = new PieData(dataSet);
        binding.pieChart.setData(data);

        binding.pieChart.setUsePercentValues(true);
        binding.pieChart.setEntryLabelColor(Color.BLACK);
        binding.pieChart.setCenterTextSize(18f);
        binding.pieChart.setCenterText(tabIndex == 1 ? "Expenses" : (tabIndex == 2 ? "Income" : "Overview"));
        binding.pieChart.getDescription().setEnabled(false);
        binding.pieChart.animateY(1000);
        binding.pieChart.invalidate();
    }
    private void drawLineChart(List<Transaction> list) {
        ArrayList<com.github.mikephil.charting.data.Entry> lineEntries = new ArrayList<>();
        Map<Integer, Float> dailyBalance = new HashMap<>();

        int selectedMonth = calendar.get(Calendar.MONTH);
        int selectedYear = calendar.get(Calendar.YEAR);

        for (Transaction t : list) {
            Calendar tCal = Calendar.getInstance();
            tCal.setTime(t.getDate());

            if (tCal.get(Calendar.MONTH) == selectedMonth && tCal.get(Calendar.YEAR) == selectedYear) {
                int day = tCal.get(Calendar.DAY_OF_MONTH);
                float amount = (float) t.getAmount();

                if (t.getType().equalsIgnoreCase("Expense")) amount = -amount;

                dailyBalance.put(day, dailyBalance.getOrDefault(day, 0f) + amount);
            }
        }

        for (int i = 1; i <= calendar.getActualMaximum(Calendar.DAY_OF_MONTH); i++) {
            lineEntries.add(new com.github.mikephil.charting.data.Entry(i, dailyBalance.getOrDefault(i, 0f)));
        }

        com.github.mikephil.charting.data.LineDataSet dataSet = new com.github.mikephil.charting.data.LineDataSet(lineEntries, "Daily Balance Trend");
        dataSet.setColor(Color.parseColor("#2196F3"));
        dataSet.setCircleColor(Color.parseColor("#2196F3"));
        dataSet.setLineWidth(2f);
        dataSet.setMode(com.github.mikephil.charting.data.LineDataSet.Mode.CUBIC_BEZIER);
        dataSet.setDrawFilled(true);
        dataSet.setFillColor(Color.parseColor("#B3E5FC"));

        com.github.mikephil.charting.data.LineData lineData = new com.github.mikephil.charting.data.LineData(dataSet);
        binding.lineChart.setData(lineData);
        binding.lineChart.getDescription().setText("Days of Month");
        binding.lineChart.animateX(1000);
        binding.lineChart.invalidate();
    }
    private void drawBarChart(List<Transaction> list) {
        float totalIncome = 0;
        float totalExpense = 0;

        for (Transaction t : list) {
            Calendar tCal = Calendar.getInstance();
            if (tCal.get(Calendar.MONTH) == calendar.get(Calendar.MONTH) &&
                    tCal.get(Calendar.YEAR) == calendar.get(Calendar.YEAR)) {

                if (t.getType().equalsIgnoreCase("Income")) totalIncome += t.getAmount();
                else totalExpense += t.getAmount();
            }
        }

        ArrayList<BarEntry> entries = new ArrayList<>();
        entries.add(new BarEntry(0f, totalIncome));
        entries.add(new BarEntry(1f, totalExpense));

        BarDataSet dataSet = new BarDataSet(entries, "Income vs Expense");
        dataSet.setColors(new int[]{Color.GREEN, Color.RED});
        dataSet.setStackLabels(new String[]{"Income", "Expense"});

        binding.barChart.setData(new BarData(dataSet));
        binding.barChart.animateY(1000);
        binding.barChart.invalidate();
    }

    private void updateDate() {
        updateDateUI();
        processAndShowData(allTransactions, binding.reportsTabLayout.getSelectedTabPosition());
    }



    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
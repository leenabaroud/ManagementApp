package com.example.managementapp;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.managementapp.RoomDatabase.MyViewModel;
import com.example.managementapp.databinding.SettingsFragmentBinding;
import com.example.managementapp.databinding.SettingsFragmentBinding;

public class SettingsFragment extends Fragment {

    private SettingsFragmentBinding binding;
    private MyViewModel vm;

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;


    public SettingsFragment() {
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
    public static SettingsFragment newInstance() {
        SettingsFragment fragment = new SettingsFragment();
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
        binding = SettingsFragmentBinding.inflate(inflater, container, false);
        vm = new ViewModelProvider(this).get(MyViewModel.class);

        loadCurrentSettings();

        setupCurrencySelection();
        setupFirstDaySelection();
        setupThemeSwitch();
        setupResetButton();
        binding.categorySetting.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), CategoryActivity.class);
            startActivity(intent);
        });
        return binding.getRoot();
    }

    private void loadCurrentSettings() {
        // get  currency
        vm.getValueByKey("currency").observe(getViewLifecycleOwner(), value -> {
            if (value != null) binding.currentCurrencyTV.setText(value);
        });

        // first day
        vm.getValueByKey("first_day").observe(getViewLifecycleOwner(), value -> {
            if (value != null) binding.firstDayTV.setText(value);
        });

        // theme
        vm.getValueByKey("dark_mode").observe(getViewLifecycleOwner(), value -> {
            if (value != null) {
                boolean isDark = value.equals("true");
                binding.themeSwitch.setOnCheckedChangeListener(null);
                binding.themeSwitch.setChecked(isDark);
                setupThemeSwitch();
            }
        });
    }

    private void setupCurrencySelection() {
        String[] currencies = {"USD ($)", "EUR (€)", "EGP (LE)", "ILS (₪)", "SAR (SR)"};
        binding.currencySetting.setOnClickListener(v -> {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Select Currency")
                    .setItems(currencies, (dialog, which) -> {
                        String selectedCurrency = currencies[which];

                        vm.updateSetting("currency", selectedCurrency);
                        Utils.saveCurrency(requireContext(), selectedCurrency);

                        binding.currentCurrencyTV.setText(selectedCurrency);
                        Toast.makeText(getContext(), "Currency updated", Toast.LENGTH_SHORT).show();
                    }).show();
        });
    }

    private void setupFirstDaySelection() {
        String[] days = {"Saturday", "Sunday", "Monday"};
        binding.firstDaySetting.setOnClickListener(v -> {
            new AlertDialog.Builder(requireContext())
                    .setTitle("First Day of Week")
                    .setItems(days, (dialog, which) -> {
                        vm.updateSetting("first_day", days[which]);
                    }).show();
        });
    }

    private void setupThemeSwitch() {
        binding.themeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            vm.updateSetting("dark_mode", String.valueOf(isChecked));
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });
    }

    private void setupResetButton() {
        binding.resetDataBtn.setOnClickListener(v -> {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Dangerous Action!")
                    .setMessage("This will permanently delete ALL transactions and categories. This cannot be undone.")
                    .setPositiveButton("Reset Everything", (dialog, which) -> {
                        vm.resetAllData();
                        Toast.makeText(getContext(), "All data has been cleared", Toast.LENGTH_LONG).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .setIcon(android.R.drawable.ic_dialog_alert)
                    .show();
        });
    }


}
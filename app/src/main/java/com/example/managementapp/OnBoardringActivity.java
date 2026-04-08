package com.example.managementapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.example.managementapp.Adapter.FragmentAdapter;
import com.example.managementapp.databinding.ActivityOnBoardringBinding;

import java.util.ArrayList;
import java.util.List;

public class OnBoardringActivity extends AppCompatActivity {
    private ActivityOnBoardringBinding binding;
    private FragmentAdapter adapter;
    private List<OnboardingItem> items;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOnBoardringBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupOnboardingData();
        setupViewPager();
        setupClickListeners();
    }

    private void setupOnboardingData() {
        items = new ArrayList<>();

        items.add(new OnboardingItem(
                R.drawable.image1,
                "Track Your Expenses",
                "Easily log every penny you spend and stay on top of your budget."
        ));

        items.add(new OnboardingItem(
                R.drawable.image2,
                "Smart Analytics",
                "Get detailed visual reports to understand where your money goes."
        ));

        items.add(new OnboardingItem(
                R.drawable.image3,
                "Choose Currency",
                "Select your preferred currency to start managing your wealth."
        ));
    }

    private void setupViewPager() {
        adapter = new FragmentAdapter(this, items);
        binding.viewPager.setAdapter(adapter);

        binding.viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);

                if (position == items.size() - 1) {
                    binding.tvNext.setText("Get Started");

                    binding.tvSkip.setVisibility(View.GONE);
                } else {
                    binding.tvNext.setText("Next");

                    binding.tvNext.setTextColor(Color.parseColor("#2196F3"));

                    binding.tvSkip.setVisibility(View.VISIBLE);
                }
            }
        });
    }

    private void setupClickListeners() {
        binding.tvNext.setOnClickListener(v -> {
            if (binding.viewPager.getCurrentItem() < items.size() - 1) {
                binding.viewPager.setCurrentItem(binding.viewPager.getCurrentItem() + 1);
            } else {
                onboardingFinished();
            }
        });

        binding.tvSkip.setOnClickListener(v -> {
            binding.viewPager.setCurrentItem(items.size() - 1);
        });
    }

    private void onboardingFinished() {
        SharedPreferences preferences = getSharedPreferences("app_prefs", MODE_PRIVATE);
        preferences.edit().putBoolean("isFirstTime", false).apply();

        Intent intent = new Intent(OnBoardringActivity.this, HomeActivity.class);
        startActivity(intent);
        finish();
    }
}
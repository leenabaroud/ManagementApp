package com.example.managementapp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.managementapp.RoomDatabase.MyViewModel;
import com.example.managementapp.databinding.ActivitySplashBinding;

public class SplashActivity extends AppCompatActivity {
    ActivitySplashBinding binding;
    private MyViewModel myViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        myViewModel = new ViewModelProvider(this).get(MyViewModel.class);

        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                checkUserState();
            }
        }, 2000);
    }

    private void checkUserState() {
        SharedPreferences sharedPref = getSharedPreferences("app_prefs", Context.MODE_PRIVATE);

        boolean isFirstTime = sharedPref.getBoolean("isFirstTime", true);

        if (isFirstTime) {

            Utils.insertCategoriesData(myViewModel);

            startActivity(new Intent(SplashActivity.this, OnBoardringActivity.class));
        } else {

            startActivity(new Intent(SplashActivity.this, HomeActivity.class));
        }

        finish();
    }
}
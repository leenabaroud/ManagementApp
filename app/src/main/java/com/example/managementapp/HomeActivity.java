package com.example.managementapp;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.managementapp.databinding.ActivityHomeBinding;


public class HomeActivity extends AppCompatActivity {
    ActivityHomeBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//            return insets;
//        });

        getSupportFragmentManager().beginTransaction().add(R.id.fragmentsContainer1, new HomeFragment()).commit() ;


        binding.bottomNav.setOnItemSelectedListener(item ->{
            if (item.getItemId()==R.id.homeItem) {
                getSupportFragmentManager().beginTransaction().replace(R.id.fragmentsContainer1,new  HomeFragment()).commit();
            }else if (item.getItemId()==R.id.transitionItem) {
                getSupportFragmentManager().beginTransaction().replace(R.id.fragmentsContainer1, new TransactionsFragment()).commit();
            }else if (item.getItemId()==R.id.reportsItem) {
                getSupportFragmentManager().beginTransaction().replace(R.id.fragmentsContainer1,new ReportsFragment()).commit();
            }else if (item.getItemId()==R.id.settingsItem) {
                getSupportFragmentManager().beginTransaction().replace(R.id.fragmentsContainer1,new SettingsFragment()).commit();
            }
            return true;
        } );
    }
}
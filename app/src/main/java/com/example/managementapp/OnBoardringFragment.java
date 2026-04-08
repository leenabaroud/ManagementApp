package com.example.managementapp;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.managementapp.databinding.FragmentOnBoardringBinding;


public class OnBoardringFragment extends Fragment {

    private FragmentOnBoardringBinding binding;

    public static OnBoardringFragment newInstance(int image, String title, String desc) {
        OnBoardringFragment fragment = new OnBoardringFragment();
        Bundle args = new Bundle();
        args.putInt("img", image);
        args.putString("title", title);
        args.putString("desc", desc);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentOnBoardringBinding.inflate(inflater, container, false);

        if (getArguments() != null) {
            binding.imgOnboarding.setImageResource(getArguments().getInt("img"));
            binding.tvTitle.setText(getArguments().getString("title"));
            binding.tvDescription.setText(getArguments().getString("desc"));
        }

        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
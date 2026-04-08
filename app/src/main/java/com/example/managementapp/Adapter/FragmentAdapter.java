package com.example.managementapp.Adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.managementapp.OnBoardringFragment;
import com.example.managementapp.OnboardingItem;

import java.util.List;

public class FragmentAdapter extends FragmentStateAdapter {
    private final List<OnboardingItem> itemList;

    public FragmentAdapter(@NonNull FragmentActivity fragmentActivity, List<OnboardingItem> itemList) {
        super(fragmentActivity);
        this.itemList = itemList;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        OnboardingItem data = itemList.get(position);

        return OnBoardringFragment.newInstance(
                data.getImageResId(),
                data.getTitle(),
                data.getDescription()
        );
    }

    @Override
    public int getItemCount() {
        return itemList != null ? itemList.size() : 0;
    }
}
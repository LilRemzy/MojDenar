package com.example.mojdenar;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class MainPagerAdapter extends FragmentStateAdapter {

    public MainPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return ExpensesFragment.newInstance();
            case 1:
                return GoalsFragment.newInstance();
            case 2:
                return StatsFragment.newInstance();
            default:
                return ExpensesFragment.newInstance();
        }
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}
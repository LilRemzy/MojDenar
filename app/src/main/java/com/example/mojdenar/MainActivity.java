package com.example.mojdenar;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;

import com.example.mojdenar.databinding.ActivityMainBinding;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayoutMediator;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize repository (populates initial data on first run)
        DataRepository.getInstance(this);

        // Toolbar setup
        setSupportActionBar(binding.contentMain.toolbar);

        // Drawer toggle setup
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this,
                binding.drawerLayout,
                binding.contentMain.toolbar,
                R.string.drawer_open,
                R.string.drawer_close
        );
        binding.drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // ViewPager2 & TabLayout setup
        MainPagerAdapter pagerAdapter = new MainPagerAdapter(this);
        binding.contentMain.viewPager.setAdapter(pagerAdapter);

        new TabLayoutMediator(binding.contentMain.tabLayout, binding.contentMain.viewPager, (tab, position) -> {
            switch (position) {
                case 0:
                    tab.setText(R.string.tab_expenses);
                    break;
                case 1:
                    tab.setText(R.string.tab_goals);
                    break;
                case 2:
                    tab.setText(R.string.tab_stats);
                    break;
            }
        }).attach();

        // Navigation drawer menu selection
        binding.navView.setNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home || itemId == R.id.nav_expenses) {
                binding.contentMain.viewPager.setCurrentItem(0, true);
            } else if (itemId == R.id.nav_goals) {
                binding.contentMain.viewPager.setCurrentItem(1, true);
            } else if (itemId == R.id.nav_stats) {
                binding.contentMain.viewPager.setCurrentItem(2, true);
            } else if (itemId == R.id.nav_favorites) {
                Snackbar.make(binding.getRoot(), getString(R.string.nav_favorites), Snackbar.LENGTH_SHORT).show();
            } else if (itemId == R.id.nav_settings) {
                Snackbar.make(binding.getRoot(), getString(R.string.nav_settings), Snackbar.LENGTH_SHORT).show();
            } else if (itemId == R.id.nav_share) {
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                shareIntent.putExtra(Intent.EXTRA_TEXT, getString(R.string.share_app_text));
                startActivity(Intent.createChooser(shareIntent, getString(R.string.nav_share)));
            } else if (itemId == R.id.nav_about) {
                Snackbar.make(binding.getRoot(), getString(R.string.about_app_text), Snackbar.LENGTH_LONG).show();
            }

            binding.drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        // Back button closes drawer if open
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    binding.drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        // FloatingActionButton click listener (opens AddEditExpenseActivity)
        binding.contentMain.fab.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditExpenseActivity.class);
            startActivity(intent);
        });
    }
}
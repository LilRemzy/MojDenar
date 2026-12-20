package com.example.mojdenar;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ShareCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.mojdenar.databinding.ActivityMainBinding;
import com.google.android.material.tabs.TabLayoutMediator;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.drawerLayout, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            binding.contentMain.appBarLayout.setPadding(0, systemBars.top, 0, 0);
            return insets;
        });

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
                binding.contentMain.viewPager.setCurrentItem(0, true);
            } else if (itemId == R.id.nav_settings) {
                startActivity(new Intent(MainActivity.this, SettingsActivity.class));
            } else if (itemId == R.id.nav_share) {
                ShareCompat.IntentBuilder.from(MainActivity.this)
                        .setType("text/plain")
                        .setText(getString(R.string.share_app_text) + "\n" + getString(R.string.github_url))
                        .setChooserTitle(R.string.nav_share)
                        .startChooser();
            } else if (itemId == R.id.nav_about) {
                startActivity(new Intent(MainActivity.this, AboutActivity.class));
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
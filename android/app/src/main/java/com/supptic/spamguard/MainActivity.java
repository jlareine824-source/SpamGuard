package com.supptic.spamguard;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.supptic.spamguard.ui.analysis.AnalysisFragment;
import com.supptic.spamguard.databinding.ActivityMainBinding;
import com.supptic.spamguard.ui.model.ModelInfoFragment;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);
        binding.bottomNavigation.setOnItemSelectedListener(item -> showScreen(item.getItemId()));

        if (savedInstanceState == null) {
            binding.bottomNavigation.setSelectedItemId(R.id.navigation_analysis);
        } else {
            Fragment current = getSupportFragmentManager()
                    .findFragmentById(R.id.fragment_container);
            int selectedItem = current instanceof ModelInfoFragment
                    ? R.id.navigation_model
                    : R.id.navigation_analysis;
            binding.bottomNavigation.setSelectedItemId(selectedItem);
            binding.toolbar.setTitle(selectedItem == R.id.navigation_model
                    ? R.string.navigation_model
                    : R.string.navigation_analysis);
        }
    }

    private boolean showScreen(int itemId) {
        Fragment fragment;
        int titleResource;
        if (itemId == R.id.navigation_analysis) {
            fragment = new AnalysisFragment();
            titleResource = R.string.navigation_analysis;
        } else if (itemId == R.id.navigation_model) {
            fragment = new ModelInfoFragment();
            titleResource = R.string.navigation_model;
        } else {
            return false;
        }

        Fragment current = getSupportFragmentManager()
                .findFragmentById(R.id.fragment_container);
        if (current == null || current.getClass() != fragment.getClass()) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .commit();
        }
        binding.toolbar.setTitle(titleResource);
        return true;
    }
}

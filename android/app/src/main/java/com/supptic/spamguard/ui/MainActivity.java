package com.supptic.spamguard.ui;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.snackbar.Snackbar;
import com.supptic.spamguard.R;
import com.supptic.spamguard.databinding.ActivityMainBinding;
import com.supptic.spamguard.ui.analysis.AnalysisFragment;
import com.supptic.spamguard.ui.model.ModelInfoFragment;
import com.supptic.spamguard.viewmodel.AnalysisViewModel;
import com.supptic.spamguard.viewmodel.UiState;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private AnalysisViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);
        binding.bottomNavigation.setOnItemSelectedListener(item -> showScreen(item.getItemId()));
        viewModel = new ViewModelProvider(this).get(AnalysisViewModel.class);
        viewModel.getServerState().observe(this, this::renderServerState);
        binding.chipServeur.setOnClickListener(ignored -> viewModel.verifyServer());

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

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.verifyServer();
    }

    private void renderServerState(UiState<?> state) {
        int backgroundColor;
        int textColor;
        int textResource;
        if (state.getStatus() == UiState.Status.ERROR) {
            backgroundColor = ContextCompat.getColor(this, R.color.spam_red_container);
            textColor = ContextCompat.getColor(this, R.color.spam_red);
            textResource = R.string.server_offline;
        } else if (state.getStatus() == UiState.Status.SUCCESS) {
            backgroundColor = ContextCompat.getColor(this, R.color.ham_green_container);
            textColor = ContextCompat.getColor(this, R.color.ham_green);
            textResource = R.string.server_online;
        } else {
            backgroundColor = ContextCompat.getColor(this, R.color.on_primary_20);
            textColor = ContextCompat.getColor(this, R.color.on_primary);
            textResource = R.string.server_checking;
        }
        binding.chipServeur.setText(textResource);
        binding.chipServeur.setTextColor(textColor);
        binding.chipServeur.setChipIconTint(ColorStateList.valueOf(textColor));
        binding.chipServeur.setChipBackgroundColor(ColorStateList.valueOf(backgroundColor));
        if (state.getStatus() == UiState.Status.ERROR && state.getMessage() != null) {
            binding.chipServeur.setContentDescription(
                    getString(R.string.server_offline_with_cause, state.getMessage())
            );
            Snackbar.make(binding.getRoot(), state.getMessage(), Snackbar.LENGTH_LONG).show();
        } else {
            binding.chipServeur.setContentDescription(getString(textResource));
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

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_historique) {
            startActivity(new Intent(this, HistoriqueActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}

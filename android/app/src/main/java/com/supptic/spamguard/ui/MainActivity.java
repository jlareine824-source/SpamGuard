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

import com.supptic.spamguard.R;
import com.supptic.spamguard.databinding.ActivityMainBinding;
import com.supptic.spamguard.viewmodel.AnalyseViewModel;
import com.supptic.spamguard.ui.analysis.AnalysisFragment;
import com.supptic.spamguard.ui.model.ModelInfoFragment;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private AnalyseViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);
        viewModel = new ViewModelProvider(this).get(AnalyseViewModel.class);

        viewModel.getEtatServeur().observe(this, resultat -> {
            int colorResource;
            if (resultat == AnalyseViewModel.Etat.CHARGEMENT) {
                binding.chipServeur.setText("Vérification…");
                colorResource = R.color.on_primary_20;
            } else if (resultat == AnalyseViewModel.Etat.EN_LIGNE) {
                binding.chipServeur.setText("Serveur en ligne");
                colorResource = R.color.safe;
            } else {
                binding.chipServeur.setText("Serveur hors ligne");
                colorResource = R.color.danger;
            }
            binding.chipServeur.setChipBackgroundColor(ColorStateList.valueOf(
                    ContextCompat.getColor(this, colorResource)));
        });

        binding.chipServeur.setOnClickListener(v -> viewModel.verifierServeur());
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

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.verifierServeur();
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

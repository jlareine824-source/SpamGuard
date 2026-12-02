package com.supptic.spamguard;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.supptic.spamguard.ui.analysis.AnalysisFragment;
import com.supptic.spamguard.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, new AnalysisFragment())
                    .commit();
        }
    }
}

package com.supptic.spamguard.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.supptic.spamguard.R;
import com.supptic.spamguard.databinding.ActivityModeleBinding;

public final class ModeleActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityModeleBinding binding = ActivityModeleBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.model_title);
        }
        binding.toolbar.setNavigationOnClickListener(ignored -> finish());
    }
}

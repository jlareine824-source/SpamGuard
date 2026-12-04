package com.supptic.spamguard.ui.model;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.supptic.spamguard.R;
import com.supptic.spamguard.data.model.ModelMetrics;
import com.supptic.spamguard.databinding.FragmentModelInfoBinding;
import com.supptic.spamguard.viewmodel.ModelInfoViewModel;
import com.supptic.spamguard.viewmodel.UiState;

import java.text.NumberFormat;
import java.util.Locale;

public final class ModelInfoFragment extends Fragment {
    private FragmentModelInfoBinding binding;
    private ModelInfoViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentModelInfoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ModelInfoViewModel.class);
        viewModel.getState().observe(getViewLifecycleOwner(), this::render);
        binding.retryButton.setOnClickListener(ignored -> viewModel.loadModelInfo());

        UiState<ModelMetrics> currentState = viewModel.getState().getValue();
        if (currentState == null || currentState.getStatus() == UiState.Status.IDLE) {
            viewModel.loadModelInfo();
        }
    }

    private void render(UiState<ModelMetrics> state) {
        binding.loadingIndicator.setVisibility(
                state.getStatus() == UiState.Status.LOADING ? View.VISIBLE : View.GONE
        );
        binding.errorMessage.setVisibility(View.GONE);
        binding.retryButton.setVisibility(View.GONE);
        binding.metricsCard.setVisibility(View.GONE);

        if (state.getStatus() == UiState.Status.ERROR) {
            binding.errorMessage.setText(state.getMessage());
            binding.errorMessage.setVisibility(View.VISIBLE);
            binding.retryButton.setVisibility(View.VISIBLE);
        } else if (state.getStatus() == UiState.Status.SUCCESS && state.getData() != null) {
            showMetrics(state.getData());
        }
    }

    private void showMetrics(ModelMetrics metrics) {
        binding.algorithmValue.setText(row(R.string.metric_algorithm, metrics.getAlgorithm()));
        binding.accuracyValue.setText(
                row(R.string.metric_accuracy, formatPercent(metrics.getAccuracy()))
        );
        binding.precisionValue.setText(
                row(R.string.metric_precision, formatPercent(metrics.getSpamPrecision()))
        );
        binding.recallValue.setText(
                row(R.string.metric_recall, formatPercent(metrics.getSpamRecall()))
        );
        binding.f1Value.setText(
                row(R.string.metric_f1, formatPercent(metrics.getSpamF1()))
        );
        binding.trainingCountValue.setText(
                row(R.string.metric_training_count, formatCount(metrics.getTrainingCount()))
        );
        binding.testCountValue.setText(
                row(R.string.metric_test_count, formatCount(metrics.getTestCount()))
        );
        binding.trainingDateValue.setText(
                row(R.string.metric_training_date, metrics.getTrainingDate())
        );
        binding.metricsCard.setVisibility(View.VISIBLE);
    }

    private String row(int labelResource, String value) {
        return getString(labelResource) + ": " + value;
    }

    private String formatPercent(Double value) {
        return NumberFormat.getPercentInstance(Locale.FRANCE).format(value);
    }

    private String formatCount(Integer value) {
        return NumberFormat.getIntegerInstance(Locale.FRANCE).format(value);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

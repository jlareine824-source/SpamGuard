package com.supptic.spamguard.ui.analysis;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.supptic.spamguard.R;
import com.supptic.spamguard.data.model.AnalysisResponse;
import com.supptic.spamguard.databinding.FragmentAnalysisBinding;
import com.supptic.spamguard.viewmodel.AnalysisViewModel;
import com.supptic.spamguard.viewmodel.UiState;

import java.text.NumberFormat;
import java.util.Locale;

public final class AnalysisFragment extends Fragment {
    private FragmentAnalysisBinding binding;
    private AnalysisViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentAnalysisBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(AnalysisViewModel.class);
        viewModel.getState().observe(getViewLifecycleOwner(), this::render);
        binding.analyzeButton.setOnClickListener(ignored -> submitMessage());
        binding.exampleSpamButton.setOnClickListener(
                ignored -> fillExample(R.string.example_spam)
        );
        binding.exampleHamButton.setOnClickListener(
                ignored -> fillExample(R.string.example_ham)
        );
    }

    private void fillExample(int exampleResource) {
        binding.messageInput.setText(exampleResource);
        binding.messageInputLayout.setError(null);
        binding.errorMessage.setVisibility(View.GONE);
        binding.resultCard.setVisibility(View.GONE);
    }

    private void submitMessage() {
        String text = binding.messageInput.getText() == null
                ? ""
                : binding.messageInput.getText().toString().trim();
        binding.messageInputLayout.setError(null);
        binding.errorMessage.setVisibility(View.GONE);
        binding.resultCard.setVisibility(View.GONE);
        if (text.isEmpty()) {
            binding.messageInputLayout.setError(getString(R.string.message_required));
            return;
        }
        viewModel.analyze(text);
    }

    private void render(UiState<AnalysisResponse> state) {
        boolean loading = state.getStatus() == UiState.Status.LOADING;
        binding.loadingIndicator.setVisibility(
                loading ? View.VISIBLE : View.GONE
        );
        binding.analyzeButton.setEnabled(!loading);
        binding.exampleSpamButton.setEnabled(!loading);
        binding.exampleHamButton.setEnabled(!loading);
        binding.errorMessage.setVisibility(View.GONE);
        binding.resultCard.setVisibility(View.GONE);

        if (state.getStatus() == UiState.Status.ERROR) {
            binding.errorMessage.setText(state.getMessage());
            binding.errorMessage.setVisibility(View.VISIBLE);
        } else if (state.getStatus() == UiState.Status.SUCCESS && state.getData() != null) {
            showResult(state.getData());
        }
    }

    private void showResult(AnalysisResponse result) {
        boolean spam = result.isSpam();
        int containerColor = ContextCompat.getColor(
                requireContext(),
                spam ? R.color.spam_red_container : R.color.ham_green_container
        );
        int titleColor = ContextCompat.getColor(
                requireContext(),
                spam ? R.color.spam_red : R.color.ham_green
        );
        binding.resultCard.setCardBackgroundColor(containerColor);
        binding.resultLabel.setText(
                spam ? R.string.spam_result : R.string.ham_result
        );
        binding.resultLabel.setTextColor(titleColor);
        double spamScore = result.getSpamProbability();
        String probability = NumberFormat.getPercentInstance(Locale.FRANCE).format(spamScore);
        binding.resultProbability.setText(
                getString(R.string.spam_score, probability)
        );
        binding.resultProgress.setIndicatorColor(titleColor);
        binding.resultProgress.setTrackColor(containerColor);
        binding.resultProgress.setProgressCompat((int) Math.round(spamScore * 100), true);
        binding.resultUncertainty.setVisibility(
                SpamRiskGuidance.needsManualReview(spamScore) ? View.VISIBLE : View.GONE
        );
        binding.resultAdvice.setText(
                spam ? R.string.spam_safety_advice : R.string.ham_safety_advice
        );
        binding.resultCard.setVisibility(View.VISIBLE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

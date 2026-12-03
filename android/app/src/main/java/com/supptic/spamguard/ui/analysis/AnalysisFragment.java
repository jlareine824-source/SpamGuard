package com.supptic.spamguard.ui.analysis;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.snackbar.Snackbar;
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
        binding.pasteButton.setOnClickListener(ignored -> pasteFromClipboard());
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
        hideKeyboard();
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
            Snackbar.make(binding.getRoot(), state.getMessage(), Snackbar.LENGTH_LONG)
                    .setAction(R.string.retry_button, ignored -> submitMessage())
                    .show();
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
        binding.resultCard.setStrokeColor(titleColor);
        binding.resultIcon.setImageResource(
                spam ? R.drawable.ic_history_danger : R.drawable.ic_history_check
        );
        ImageViewCompat.setImageTintList(
                binding.resultIcon,
                ColorStateList.valueOf(titleColor)
        );
        binding.resultLabel.setText(
                spam ? R.string.spam_result : R.string.ham_result
        );
        binding.resultLabel.setTextColor(titleColor);
        double spamProbability = result.getSpamProbability();
        NumberFormat percentFormat = NumberFormat.getPercentInstance(Locale.FRANCE);
        binding.resultProbability.setText(
                getString(R.string.spam_score, percentFormat.format(spamProbability))
        );
        binding.resultConfidence.setText(
                getString(R.string.verdict_confidence, percentFormat.format(
                        result.getConfidence() / 100.0
                ))
        );
        binding.resultProgress.setIndicatorColor(titleColor);
        binding.resultProgress.setTrackColor(containerColor);
        binding.resultProgress.setProgressCompat(0, false);
        binding.resultProgress.setProgressCompat(result.getConfidence(), true);
        binding.resultUncertainty.setVisibility(
                SpamRiskGuidance.needsManualReview(spamProbability) ? View.VISIBLE : View.GONE
        );
        binding.resultAdvice.setText(
                spam ? R.string.spam_safety_advice : R.string.ham_safety_advice
        );
        binding.resultCard.setVisibility(View.VISIBLE);
        binding.resultCard.setAlpha(0f);
        binding.resultCard.setTranslationY(48f);
        binding.resultCard.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(350)
                .start();
        binding.getRoot().post(
                () -> binding.getRoot().smoothScrollTo(0, binding.resultCard.getTop())
        );
    }

    private void pasteFromClipboard() {
        ClipboardManager clipboard =
                requireContext().getSystemService(ClipboardManager.class);
        ClipData clip = clipboard == null ? null : clipboard.getPrimaryClip();
        if (clip == null || clip.getItemCount() == 0) {
            Snackbar.make(binding.getRoot(), R.string.clipboard_empty, Snackbar.LENGTH_SHORT)
                    .show();
            return;
        }
        binding.messageInput.setText(clip.getItemAt(0).coerceToText(requireContext()));
        binding.messageInputLayout.setError(null);
        binding.errorMessage.setVisibility(View.GONE);
        binding.resultCard.setVisibility(View.GONE);
    }

    private void hideKeyboard() {
        InputMethodManager inputMethodManager =
                (InputMethodManager) requireContext()
                        .getSystemService(Context.INPUT_METHOD_SERVICE);
        View focusedView = requireActivity().getCurrentFocus();
        if (inputMethodManager != null && focusedView != null) {
            inputMethodManager.hideSoftInputFromWindow(focusedView.getWindowToken(), 0);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

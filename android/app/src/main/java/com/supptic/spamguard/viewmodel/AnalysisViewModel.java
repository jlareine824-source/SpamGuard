package com.supptic.spamguard.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.supptic.spamguard.data.SpamGuardRepository;
import com.supptic.spamguard.data.model.AnalysisResponse;
import com.supptic.spamguard.network.ApiErrorMessage;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public final class AnalysisViewModel extends ViewModel {
    private final SpamGuardRepository repository = SpamGuardRepository.getInstance();
    private final MutableLiveData<UiState<AnalysisResponse>> state =
            new MutableLiveData<>(UiState.idle());
    private Call<AnalysisResponse> activeCall;

    public LiveData<UiState<AnalysisResponse>> getState() {
        return state;
    }

    public void analyze(String text) {
        cancelActiveCall();
        state.setValue(UiState.loading());
        activeCall = repository.analyze(text);
        activeCall.enqueue(new Callback<AnalysisResponse>() {
            @Override
            public void onResponse(
                    Call<AnalysisResponse> call,
                    Response<AnalysisResponse> response
            ) {
                if (call.isCanceled()) {
                    return;
                }
                AnalysisResponse result = response.body();
                if (response.isSuccessful() && result != null && result.hasValidContract()) {
                    repository.recordAnalysis(text, result);
                    state.setValue(UiState.success(result));
                } else if (response.isSuccessful()) {
                    state.setValue(UiState.error(
                            "La réponse de l’API est vide ou ne respecte pas le contrat attendu."
                    ));
                } else {
                    state.setValue(UiState.error(ApiErrorMessage.from(response)));
                }
            }

            @Override
            public void onFailure(Call<AnalysisResponse> call, Throwable failure) {
                if (!call.isCanceled()) {
                    state.setValue(UiState.error(ApiErrorMessage.from(failure)));
                }
            }
        });
    }

    private void cancelActiveCall() {
        if (activeCall != null) {
            activeCall.cancel();
            activeCall = null;
        }
    }

    @Override
    protected void onCleared() {
        cancelActiveCall();
    }
}

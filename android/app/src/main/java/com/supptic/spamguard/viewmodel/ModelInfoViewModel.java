package com.supptic.spamguard.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.supptic.spamguard.data.SpamGuardRepository;
import com.supptic.spamguard.data.model.ModelMetrics;
import com.supptic.spamguard.network.ApiErrorMessage;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public final class ModelInfoViewModel extends ViewModel {
    private final SpamGuardRepository repository = SpamGuardRepository.getInstance();
    private final MutableLiveData<UiState<ModelMetrics>> state =
            new MutableLiveData<>(UiState.idle());
    private Call<ModelMetrics> activeCall;

    public LiveData<UiState<ModelMetrics>> getState() {
        return state;
    }

    public void loadModelInfo() {
        cancelActiveCall();
        state.setValue(UiState.loading());
        activeCall = repository.getModelMetrics();
        activeCall.enqueue(new Callback<ModelMetrics>() {
            @Override
            public void onResponse(Call<ModelMetrics> call, Response<ModelMetrics> response) {
                if (call.isCanceled()) {
                    return;
                }
                ModelMetrics metrics = response.body();
                if (response.isSuccessful() && metrics != null && metrics.hasValidContract()) {
                    state.setValue(UiState.success(metrics));
                } else if (response.isSuccessful()) {
                    state.setValue(UiState.error(
                            "Les métriques reçues sont absentes ou ne respectent pas le contrat attendu."
                    ));
                } else {
                    state.setValue(UiState.error(ApiErrorMessage.from(response)));
                }
            }

            @Override
            public void onFailure(Call<ModelMetrics> call, Throwable failure) {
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

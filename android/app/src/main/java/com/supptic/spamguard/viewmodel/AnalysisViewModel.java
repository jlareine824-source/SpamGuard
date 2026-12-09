package com.supptic.spamguard.viewmodel;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.supptic.spamguard.data.SpamGuardRepository;
import com.supptic.spamguard.data.model.AnalysisResponse;
import com.supptic.spamguard.data.model.EtatServeur;
import com.supptic.spamguard.network.ApiErrorMessage;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public final class AnalysisViewModel extends ViewModel {
    private static final String TAG = "AnalysisViewModel";
    private final SpamGuardRepository repository = SpamGuardRepository.getInstance();
    private final MutableLiveData<UiState<AnalysisResponse>> state =
            new MutableLiveData<>(UiState.idle());
    private final MutableLiveData<UiState<EtatServeur>> serverState =
            new MutableLiveData<>(UiState.idle());
    private Call<AnalysisResponse> activeCall;
    private Call<EtatServeur> activeHealthCall;

    public LiveData<UiState<AnalysisResponse>> getState() {
        return state;
    }

    public LiveData<UiState<EtatServeur>> getServerState() {
        return serverState;
    }

    public void verifyServer() {
        cancelHealthCall();
        serverState.setValue(UiState.loading());
        activeHealthCall = repository.getHealth();
        activeHealthCall.enqueue(new Callback<EtatServeur>() {
            @Override
            public void onResponse(
                    Call<EtatServeur> call,
                    Response<EtatServeur> response
            ) {
                if (call.isCanceled()) {
                    return;
                }
                EtatServeur result = response.body();
                if (response.isSuccessful() && result != null
                        && "ok".equals(result.getStatut())) {
                    serverState.setValue(UiState.success(result));
                } else if (response.isSuccessful()) {
                    serverState.setValue(UiState.error(
                            "La réponse de l’API ne contient pas un état serveur valide."
                    ));
                } else {
                    serverState.setValue(UiState.error(ApiErrorMessage.from(response)));
                }
            }

            @Override
            public void onFailure(Call<EtatServeur> call, Throwable failure) {
                if (!call.isCanceled()) {
                    String message = ApiErrorMessage.from(failure);
                    Log.e(TAG, "Échec de la vérification du serveur : " + message, failure);
                    serverState.setValue(UiState.error(message));
                }
            }
        });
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
                    String message = ApiErrorMessage.from(failure);
                    Log.e(TAG, "Échec de l’analyse : " + message, failure);
                    state.setValue(UiState.error(message));
                }
            }
        });
    }

    private void cancelHealthCall() {
        if (activeHealthCall != null) {
            activeHealthCall.cancel();
            activeHealthCall = null;
        }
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
        cancelHealthCall();
    }
}

package com.supptic.spamguard.viewmodel;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.supptic.spamguard.data.SpamGuardRepository;
import com.supptic.spamguard.model.Analyse;
import com.supptic.spamguard.model.EtatServeur;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public final class AnalyseViewModel extends ViewModel {

    public enum Etat { CHARGEMENT, EN_LIGNE, HORS_LIGNE }

    private final SpamGuardRepository repository = SpamGuardRepository.getInstance();
    private final MutableLiveData<Etat> etatServeur = new MutableLiveData<>();

    public LiveData<List<Analyse>> getHistorique() {
        return repository.getHistory();
    }

    public void viderHistorique() {
        repository.clearHistory();
    }

    public LiveData<Etat> getEtatServeur() {
        return etatServeur;
    }

    public void verifierServeur() {
        etatServeur.setValue(Etat.CHARGEMENT);
        repository.verifierServeur().enqueue(new Callback<EtatServeur>() {
            @Override
            public void onResponse(Call<EtatServeur> call, Response<EtatServeur> response) {
                EtatServeur corps = response.body();
                if (!response.isSuccessful()) {
                    String message = "Réponse HTTP serveur : code " + response.code()
                            + " - " + com.supptic.spamguard.network.ApiErrorMessage.from(response);
                    Log.e("SpamGuard", message);
                }
                if (response.isSuccessful() && corps != null && "ok".equals(corps.getStatut())) {
                    etatServeur.postValue(Etat.EN_LIGNE);
                } else {
                    etatServeur.postValue(Etat.HORS_LIGNE);
                }
            }

            @Override
            public void onFailure(Call<EtatServeur> call, Throwable t) {
                String message = "Erreur réseau : " + t.getClass().getSimpleName()
                        + " - " + t.getMessage();
                Log.e("SpamGuard", message, t);
                etatServeur.postValue(Etat.HORS_LIGNE);
            }
        });
    }
}
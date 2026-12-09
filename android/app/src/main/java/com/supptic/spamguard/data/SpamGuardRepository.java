package com.supptic.spamguard.data;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.supptic.spamguard.data.model.AnalysisRequest;
import com.supptic.spamguard.data.model.AnalysisResponse;
import com.supptic.spamguard.data.model.EtatServeur;
import com.supptic.spamguard.data.model.ModelMetrics;
import com.supptic.spamguard.model.Analyse;
import com.supptic.spamguard.model.ReponseAnalyse;
import com.supptic.spamguard.network.RetrofitClient;
import com.supptic.spamguard.network.SpamGuardApiService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import retrofit2.Call;

public final class SpamGuardRepository {
    private static final Object HISTORY_LOCK = new Object();
    private static final List<Analyse> HISTORY_ENTRIES = new ArrayList<>();
    private static final MutableLiveData<List<Analyse>> HISTORY =
            new MutableLiveData<>(Collections.emptyList());
    private static final SpamGuardRepository INSTANCE =
            new SpamGuardRepository(RetrofitClient.getApi());

    private final SpamGuardApiService api;

    public SpamGuardRepository() {
        this(RetrofitClient.getApi());
    }

    SpamGuardRepository(SpamGuardApiService api) {
        this.api = api;
    }

    public static SpamGuardRepository getInstance() {
        return INSTANCE;
    }

    public Call<AnalysisResponse> analyze(String text) {
        return api.analyze(new AnalysisRequest(text));
    }

    public Call<EtatServeur> getHealth() {
        return api.getHealth();
    }

    public Call<ModelMetrics> getModelMetrics() {
        return api.getModelMetrics();
    }

    public LiveData<List<Analyse>> getHistory() {
        return HISTORY;
    }

    public void recordAnalysis(String text, AnalysisResponse response) {
        Analyse analysis = new Analyse(
                text,
                new ReponseAnalyse(response.isSpam(), response.getSpamProbability()),
                System.currentTimeMillis()
        );
        List<Analyse> snapshot;
        synchronized (HISTORY_LOCK) {
            HISTORY_ENTRIES.add(0, analysis);
            snapshot = Collections.unmodifiableList(new ArrayList<>(HISTORY_ENTRIES));
        }
        HISTORY.postValue(snapshot);
    }

    public void clearHistory() {
        synchronized (HISTORY_LOCK) {
            HISTORY_ENTRIES.clear();
        }
        HISTORY.postValue(Collections.emptyList());
    }
}

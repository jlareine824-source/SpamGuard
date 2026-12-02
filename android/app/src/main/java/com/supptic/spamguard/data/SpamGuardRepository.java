package com.supptic.spamguard.data;

import com.supptic.spamguard.data.model.AnalysisRequest;
import com.supptic.spamguard.data.model.AnalysisResponse;
import com.supptic.spamguard.data.model.ModelMetrics;
import com.supptic.spamguard.network.RetrofitClient;
import com.supptic.spamguard.network.SpamGuardApiService;

import retrofit2.Call;

public final class SpamGuardRepository {
    private final SpamGuardApiService api;

    public SpamGuardRepository() {
        this(RetrofitClient.getApi());
    }

    SpamGuardRepository(SpamGuardApiService api) {
        this.api = api;
    }

    public Call<AnalysisResponse> analyze(String text) {
        return api.analyze(new AnalysisRequest(text));
    }

    public Call<ModelMetrics> getModelMetrics() {
        return api.getModelMetrics();
    }
}

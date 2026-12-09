package com.supptic.spamguard.network;

import com.supptic.spamguard.data.model.AnalysisRequest;
import com.supptic.spamguard.data.model.AnalysisResponse;
import com.supptic.spamguard.data.model.EtatServeur;
import com.supptic.spamguard.data.model.ModelMetrics;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface SpamGuardApiService {
    @GET("api/sante")
    Call<EtatServeur> getHealth();

    @GET("api/modele")
    Call<ModelMetrics> getModelMetrics();

    @POST("api/analyser")
    Call<AnalysisResponse> analyze(@Body AnalysisRequest request);
}

package com.supptic.spamguard.network;

import com.supptic.spamguard.data.model.AnalysisRequest;
import com.supptic.spamguard.data.model.AnalysisResponse;
import com.supptic.spamguard.data.model.HealthResponse;
import com.supptic.spamguard.data.model.ModelMetrics;
import com.supptic.spamguard.model.EtatServeur;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface SpamGuardApiService {
    @GET("api/sante")
    Call<HealthResponse> getHealth();

    @GET("api/modele")
    Call<ModelMetrics> getModelMetrics();
    @GET("api/sante")
    Call<EtatServeur> sante();

    @POST("api/analyser")
    Call<AnalysisResponse> analyze(@Body AnalysisRequest request);
}

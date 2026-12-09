package com.supptic.spamguard.network;

import com.supptic.spamguard.BuildConfig;
import com.supptic.spamguard.model.EtatServeur;

import retrofit2.converter.gson.GsonConverterFactory;

import retrofit2.Retrofit;
import retrofit2.http.GET;

public final class RetrofitClient {
    private static final SpamGuardApiService API = new Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SpamGuardApiService.class);

    private RetrofitClient() {
    }

    public static SpamGuardApiService getApi() {
        return API;
    }
}


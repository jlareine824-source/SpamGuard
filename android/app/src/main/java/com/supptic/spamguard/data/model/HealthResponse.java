package com.supptic.spamguard.data.model;

import com.google.gson.annotations.SerializedName;

public final class HealthResponse {
    @SerializedName("statut")
    private String status;

    public String getStatus() {
        return status;
    }
}

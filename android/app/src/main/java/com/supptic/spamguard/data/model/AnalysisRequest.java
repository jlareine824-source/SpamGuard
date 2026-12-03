package com.supptic.spamguard.data.model;

import com.google.gson.annotations.SerializedName;

public final class AnalysisRequest {
    @SerializedName("texte")
    private final String text;

    public AnalysisRequest(String text) {
        this.text = text;
    }

    public String getText() {
        return text;
    }
}

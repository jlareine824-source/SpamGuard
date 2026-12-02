package com.supptic.spamguard.data.model;

import com.google.gson.annotations.SerializedName;

public final class AnalysisResponse {
    @SerializedName("spam")
    private boolean spam;

    @SerializedName("label")
    private String label;

    @SerializedName("probabilite_spam")
    private double spamProbability;

    public boolean isSpam() {
        return spam;
    }

    public String getLabel() {
        return label;
    }

    public double getSpamProbability() {
        return spamProbability;
    }
}

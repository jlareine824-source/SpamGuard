package com.supptic.spamguard.data.model;

import com.google.gson.annotations.SerializedName;

public final class AnalysisResponse {
    @SerializedName("spam")
    private Boolean spam;

    @SerializedName("label")
    private String label;

    @SerializedName("probabilite_spam")
    private Double spamProbability;

    public boolean isSpam() {
        return Boolean.TRUE.equals(spam);
    }

    public String getLabel() {
        return label;
    }

    public Double getSpamProbability() {
        return spamProbability;
    }

    public int getConfidence() {
        if (!hasValidContract()) {
            throw new IllegalStateException("Cannot calculate confidence for an invalid API response.");
        }
        double verdictProbability = isSpam() ? spamProbability : 1.0 - spamProbability;
        return (int) Math.round(verdictProbability * 100);
    }

    public boolean hasValidContract() {
        if (spam == null || label == null || spamProbability == null
                || !Double.isFinite(spamProbability)
                || spamProbability < 0.0 || spamProbability > 1.0) {
            return false;
        }
        return spam ? "spam".equals(label) : "ham".equals(label);
    }
}

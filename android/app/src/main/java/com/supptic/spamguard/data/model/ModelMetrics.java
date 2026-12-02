package com.supptic.spamguard.data.model;

import com.google.gson.annotations.SerializedName;

public final class ModelMetrics {
    @SerializedName("algorithme")
    private String algorithm;

    @SerializedName("exactitude")
    private Double accuracy;

    @SerializedName("precision_spam")
    private Double spamPrecision;

    @SerializedName("rappel_spam")
    private Double spamRecall;

    @SerializedName("f1_spam")
    private Double spamF1;

    @SerializedName("nb_entrainement")
    private Integer trainingCount;

    @SerializedName("nb_test")
    private Integer testCount;

    @SerializedName("date_entrainement")
    private String trainingDate;

    public String getAlgorithm() {
        return algorithm;
    }

    public Double getAccuracy() {
        return accuracy;
    }

    public Double getSpamPrecision() {
        return spamPrecision;
    }

    public Double getSpamRecall() {
        return spamRecall;
    }

    public Double getSpamF1() {
        return spamF1;
    }

    public Integer getTrainingCount() {
        return trainingCount;
    }

    public Integer getTestCount() {
        return testCount;
    }

    public String getTrainingDate() {
        return trainingDate;
    }

    public boolean hasValidContract() {
        return algorithm != null && !algorithm.trim().isEmpty()
                && isMetric(accuracy)
                && isMetric(spamPrecision)
                && isMetric(spamRecall)
                && isMetric(spamF1)
                && trainingCount != null && trainingCount >= 0
                && testCount != null && testCount >= 0
                && trainingDate != null && !trainingDate.trim().isEmpty();
    }

    private boolean isMetric(Double value) {
        return value != null && Double.isFinite(value) && value >= 0.0 && value <= 1.0;
    }
}

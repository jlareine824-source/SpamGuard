package com.supptic.spamguard.data.model;

import com.google.gson.annotations.SerializedName;

public final class ModelMetrics {
    @SerializedName("algorithme")
    private String algorithm;

    @SerializedName("exactitude")
    private double accuracy;

    @SerializedName("precision_spam")
    private double spamPrecision;

    @SerializedName("rappel_spam")
    private double spamRecall;

    @SerializedName("f1_spam")
    private double spamF1;

    @SerializedName("nb_entrainement")
    private int trainingCount;

    @SerializedName("nb_test")
    private int testCount;

    @SerializedName("date_entrainement")
    private String trainingDate;

    public String getAlgorithm() {
        return algorithm;
    }

    public double getAccuracy() {
        return accuracy;
    }

    public double getSpamPrecision() {
        return spamPrecision;
    }

    public double getSpamRecall() {
        return spamRecall;
    }

    public double getSpamF1() {
        return spamF1;
    }

    public int getTrainingCount() {
        return trainingCount;
    }

    public int getTestCount() {
        return testCount;
    }

    public String getTrainingDate() {
        return trainingDate;
    }
}

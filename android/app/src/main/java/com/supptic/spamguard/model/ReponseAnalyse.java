package com.supptic.spamguard.model;


public final class ReponseAnalyse {
    private final boolean spam;
    private final double probabiliteSpam;

    public ReponseAnalyse(boolean spam, double probabiliteSpam) {
        this.spam = spam;
        this.probabiliteSpam = probabiliteSpam;
    }

    public boolean isSpam() {
        return spam;
    }

    public double getProbabiliteSpam() {
        return probabiliteSpam;
    }

    public int getConfiance() {
        double confidence = spam ? probabiliteSpam : 1.0 - probabiliteSpam;
        return (int) Math.round(confidence * 100.0);
    }
}

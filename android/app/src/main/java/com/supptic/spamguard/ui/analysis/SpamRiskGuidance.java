package com.supptic.spamguard.ui.analysis;

public final class SpamRiskGuidance {
    private static final double DECISION_THRESHOLD = 0.5;
    private static final double MANUAL_REVIEW_MARGIN = 0.1;

    private SpamRiskGuidance() {
    }

    public static boolean needsManualReview(double spamScore) {
        return Double.isFinite(spamScore)
                && spamScore >= 0.0
                && spamScore <= 1.0
                && Math.abs(spamScore - DECISION_THRESHOLD) <= MANUAL_REVIEW_MARGIN;
    }
}

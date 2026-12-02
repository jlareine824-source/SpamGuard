package com.supptic.spamguard.ui.analysis;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public final class SpamRiskGuidanceTest {
    @Test
    public void flagsScoresNearTheDecisionThresholdForManualReview() {
        assertTrue(SpamRiskGuidance.needsManualReview(0.4));
        assertTrue(SpamRiskGuidance.needsManualReview(0.5));
        assertTrue(SpamRiskGuidance.needsManualReview(0.6));
    }

    @Test
    public void doesNotFlagClearOrInvalidScoresForManualReview() {
        assertFalse(SpamRiskGuidance.needsManualReview(0.39));
        assertFalse(SpamRiskGuidance.needsManualReview(0.61));
        assertFalse(SpamRiskGuidance.needsManualReview(Double.NaN));
        assertFalse(SpamRiskGuidance.needsManualReview(1.1));
    }
}

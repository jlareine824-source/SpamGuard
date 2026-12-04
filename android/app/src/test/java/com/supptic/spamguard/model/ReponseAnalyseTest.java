package com.supptic.spamguard.model;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public final class ReponseAnalyseTest {
    @Test
    public void confidenceUsesSpamProbabilityForSpamVerdict() {
        ReponseAnalyse response = new ReponseAnalyse(true, 0.97);

        assertEquals(97, response.getConfiance());
    }

    @Test
    public void confidenceUsesHamProbabilityForNormalVerdict() {
        ReponseAnalyse response = new ReponseAnalyse(false, 0.12);

        assertEquals(88, response.getConfiance());
    }
}

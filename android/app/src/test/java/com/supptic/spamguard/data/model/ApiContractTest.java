package com.supptic.spamguard.data.model;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.google.gson.Gson;

import org.junit.Test;

public final class ApiContractTest {
    private final Gson gson = new Gson();

    @Test
    public void analysisResponseAcceptsCompleteMatchingVerdict() {
        AnalysisResponse response = gson.fromJson(
                "{\"spam\":true,\"label\":\"spam\",\"probabilite_spam\":0.97}",
                AnalysisResponse.class
        );

        assertTrue(response.hasValidContract());
    }

    @Test
    public void analysisResponseRejectsMissingOrInconsistentValues() {
        AnalysisResponse missingVerdict = gson.fromJson(
                "{\"label\":\"ham\",\"probabilite_spam\":0.12}",
                AnalysisResponse.class
        );
        AnalysisResponse inconsistentVerdict = gson.fromJson(
                "{\"spam\":false,\"label\":\"spam\",\"probabilite_spam\":0.12}",
                AnalysisResponse.class
        );

        assertFalse(missingVerdict.hasValidContract());
        assertFalse(inconsistentVerdict.hasValidContract());
    }

    @Test
    public void analysisConfidenceReflectsThePredictedClass() {
        AnalysisResponse spam = gson.fromJson(
                "{\"spam\":true,\"label\":\"spam\",\"probabilite_spam\":0.97}",
                AnalysisResponse.class
        );
        AnalysisResponse ham = gson.fromJson(
                "{\"spam\":false,\"label\":\"ham\",\"probabilite_spam\":0.12}",
                AnalysisResponse.class
        );

        assertEquals(97, spam.getConfidence());
        assertEquals(88, ham.getConfidence());
    }

    @Test
    public void modelMetricsRejectsMissingAndOutOfRangeValues() {
        ModelMetrics incomplete = gson.fromJson(
                "{\"algorithme\":\"Régression logistique\",\"exactitude\":0.98}",
                ModelMetrics.class
        );
        ModelMetrics invalid = gson.fromJson(
                "{\"algorithme\":\"Régression logistique\",\"exactitude\":1.2,"
                        + "\"precision_spam\":0.97,\"rappel_spam\":0.96,\"f1_spam\":0.96,"
                        + "\"nb_entrainement\":4000,\"nb_test\":1000,"
                        + "\"date_entrainement\":\"2026-01-01 10:30\"}",
                ModelMetrics.class
        );

        assertFalse(incomplete.hasValidContract());
        assertFalse(invalid.hasValidContract());
    }
}

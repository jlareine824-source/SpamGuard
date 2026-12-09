package com.supptic.spamguard.data.model;

import static org.junit.Assert.assertEquals;

import com.google.gson.Gson;

import org.junit.Test;

public final class EtatServeurTest {
    @Test
    public void readsStatusFromHealthResponseJson() {
        EtatServeur response = new Gson().fromJson(
                "{\"statut\":\"ok\"}",
                EtatServeur.class
        );

        assertEquals("ok", response.getStatut());
    }
}

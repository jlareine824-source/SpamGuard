package com.supptic.spamguard.model;

public final class Analyse {
    private final String texte;
    private final ReponseAnalyse reponse;
    private final long horodatage;

    public Analyse(String texte, ReponseAnalyse reponse, long horodatage) {
        this.texte = texte;
        this.reponse = reponse;
        this.horodatage = horodatage;
    }

    public String getTexte() {
        return texte;
    }

    public ReponseAnalyse getReponse() {
        return reponse;
    }

    public long getHorodatage() {
        return horodatage;
    }
}

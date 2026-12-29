package com.ambulancepro.domain;

public enum StatutDemande {
    ENREGISTREE("Enregistrée"),
    EN_COURS_DE_TRAITEMENT("En cours de traitement"),
    TRAITEE("Traitée"),
    CONFIRMEE("Confirmée"),
    TRANSMISE_PARTENAIRE("Transmise à un partenaire");

    private final String libelle;

    StatutDemande(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}

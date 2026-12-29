package com.ambulancepro.domain;

public enum StatutEtablissement {
    A_VALIDER("À valider"),
    VALIDE("Validé"),
    REFUSE("Refusé");

    private final String libelle;

    StatutEtablissement(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}

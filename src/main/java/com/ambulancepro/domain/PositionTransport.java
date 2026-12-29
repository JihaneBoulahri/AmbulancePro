package com.ambulancepro.domain;

public enum PositionTransport {
    ASSIS("Assis"),
    ALLONGE("Allongé");

    private final String libelle;

    PositionTransport(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}

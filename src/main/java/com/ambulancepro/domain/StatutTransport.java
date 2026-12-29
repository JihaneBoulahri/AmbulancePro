package com.ambulancepro.domain;

public enum StatutTransport {
    PLANIFIE("Planifié"),
    EN_COURS("En cours"),
    TERMINE("Terminé"),
    FACTURE("Facturé");

    private final String libelle;

    StatutTransport(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}

package com.ambulancepro.domain;

public enum CodeRole {
    ADMIN("Administrateur"),
    OPERATEUR("Opérateur"),
    PLANNING("Service planning"),
    CHAUFFEUR("Chauffeur"),
    FACTURATION("Service facturation");

    private final String libelle;

    CodeRole(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}

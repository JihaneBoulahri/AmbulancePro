package com.ambulancepro.domain;

public enum StatutFacture {
    GENEREE("Générée"),
    CONTROLEE("Contrôlée"),
    VALIDEE("Validée"),
    ENVOYEE("Envoyée"),
    REJETEE("Rejetée");

    private final String libelle;

    StatutFacture(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}

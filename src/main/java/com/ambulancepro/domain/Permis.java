package com.ambulancepro.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Permis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String categorie;
    private String libelle;

    protected Permis() {
    }

    public Permis(String categorie, String libelle) {
        this.categorie = categorie;
        this.libelle = libelle;
    }

    public Long getId() { return id; }
    public String getCategorie() { return categorie; }
    public String getLibelle() { return libelle; }
}

package com.ambulancepro.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nom;
    private String prenom;
    private String telephone;

    @ManyToOne(optional = false, cascade = CascadeType.PERSIST)
    private Adresse domicile;

    protected Patient() {
    }

    public Patient(String nom, String prenom, String telephone, Adresse domicile) {
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
        this.domicile = domicile;
    }

    public void modifier(String nom, String prenom, Adresse domicile) {
        this.nom = nom;
        this.prenom = prenom;
        this.domicile = domicile;
    }

    public String getNomComplet() {
        return prenom + " " + nom;
    }

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getTelephone() { return telephone; }
    public Adresse getDomicile() { return domicile; }
}

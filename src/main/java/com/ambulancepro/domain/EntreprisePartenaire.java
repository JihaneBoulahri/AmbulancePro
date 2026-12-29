package com.ambulancepro.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class EntreprisePartenaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nom;
    private String contact;
    private String email;
    private String telephone;

    protected EntreprisePartenaire() {
    }

    public EntreprisePartenaire(String nom, String contact, String email, String telephone) {
        this.nom = nom;
        this.contact = contact;
        this.email = email;
        this.telephone = telephone;
    }

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public String getContact() { return contact; }
    public String getEmail() { return email; }
    public String getTelephone() { return telephone; }
}

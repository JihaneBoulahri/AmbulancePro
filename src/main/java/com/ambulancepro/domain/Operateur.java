package com.ambulancepro.domain;

import jakarta.persistence.Entity;

@Entity
public class Operateur extends Employe {

    protected Operateur() {
    }

    public Operateur(String matricule, String nom, String prenom, String email, String telephone) {
        super(matricule, nom, prenom, email, telephone);
    }
}

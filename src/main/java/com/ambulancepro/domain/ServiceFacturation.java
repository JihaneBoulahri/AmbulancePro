package com.ambulancepro.domain;

import jakarta.persistence.Entity;

@Entity
public class ServiceFacturation extends Employe {

    protected ServiceFacturation() {
    }

    public ServiceFacturation(String matricule, String nom, String prenom, String email, String telephone) {
        super(matricule, nom, prenom, email, telephone);
    }
}

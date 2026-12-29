package com.ambulancepro.domain;

import jakarta.persistence.Entity;

@Entity
public class ServicePlanning extends Employe {

    protected ServicePlanning() {
    }

    public ServicePlanning(String matricule, String nom, String prenom, String email, String telephone) {
        super(matricule, nom, prenom, email, telephone);
    }
}

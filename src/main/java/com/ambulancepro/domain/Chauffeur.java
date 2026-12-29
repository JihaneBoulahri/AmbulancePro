package com.ambulancepro.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToMany;

import java.util.HashSet;
import java.util.Set;

@Entity
public class Chauffeur extends Employe {

    private String telephoneMobile;

    /** Chauffeur 0..* — possède — 1..* Permis */
    @ManyToMany
    private Set<Permis> permis = new HashSet<>();

    protected Chauffeur() {
    }

    public Chauffeur(String matricule, String nom, String prenom, String email, String telephoneMobile) {
        super(matricule, nom, prenom, email, telephoneMobile);
        this.telephoneMobile = telephoneMobile;
    }

    public boolean possedePermis(Permis p) {
        return permis.stream().anyMatch(x -> x.getId().equals(p.getId()));
    }

    public void ajouterPermis(Permis p) {
        permis.add(p);
    }

    public String getTelephoneMobile() { return telephoneMobile; }
    public Set<Permis> getPermis() { return permis; }
}

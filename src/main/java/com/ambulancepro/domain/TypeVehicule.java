package com.ambulancepro.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class TypeVehicule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String code;
    private String libelle;

    /** TypeVehicule 0..* — exige — 1 Permis */
    @ManyToOne(optional = false)
    private Permis permisRequis;

    protected TypeVehicule() {
    }

    public TypeVehicule(String code, String libelle, Permis permisRequis) {
        this.code = code;
        this.libelle = libelle;
        this.permisRequis = permisRequis;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getLibelle() { return libelle; }
    public Permis getPermisRequis() { return permisRequis; }
}

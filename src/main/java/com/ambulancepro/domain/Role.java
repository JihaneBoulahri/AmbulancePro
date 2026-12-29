package com.ambulancepro.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    @Column(unique = true)
    private CodeRole code;
    private String libelle;

    protected Role() {
    }

    public Role(CodeRole code) {
        this.code = code;
        this.libelle = code.getLibelle();
    }

    public Long getId() { return id; }
    public CodeRole getCode() { return code; }
    public String getLibelle() { return libelle; }
}

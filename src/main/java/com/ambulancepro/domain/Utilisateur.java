package com.ambulancepro.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToOne;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/** User account of an Employe. Locked after {@link #MAX_ECHECS} failed logins in a row. */
@Entity
public class Utilisateur {

    public static final int MAX_ECHECS = 3;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String login;
    @Column(nullable = false)
    private String motDePasseHash;
    private boolean actif = true;
    private int nbEchecsConnexion;
    private LocalDateTime derniereConnexion;

    @OneToOne(optional = false)
    private Employe employe;

    /** Utilisateur 0..* — possède — 1..* Role */
    @ManyToMany(fetch = FetchType.EAGER)
    private Set<Role> roles = new HashSet<>();

    protected Utilisateur() {
    }

    public Utilisateur(String login, String motDePasseHash, Employe employe) {
        this.login = login;
        this.motDePasseHash = motDePasseHash;
        this.employe = employe;
    }

    /** Called after a wrong password; returns true when this failure locked the account. */
    public boolean enregistrerEchec() {
        nbEchecsConnexion++;
        if (nbEchecsConnexion >= MAX_ECHECS && actif) {
            bloquer();
            return true;
        }
        return false;
    }

    public void connexionReussie() {
        nbEchecsConnexion = 0;
        derniereConnexion = LocalDateTime.now();
    }

    public void bloquer() {
        actif = false;
    }

    public void debloquer() {
        actif = true;
        nbEchecsConnexion = 0;
    }

    public void changerMotDePasse(String nouveauHash) {
        this.motDePasseHash = nouveauHash;
    }

    public boolean aLeRole(CodeRole code) {
        return roles.stream().anyMatch(r -> r.getCode() == code);
    }

    public void ajouterRole(Role r) {
        roles.add(r);
    }

    public void retirerRoles() {
        roles.clear();
    }

    public Long getId() { return id; }
    public String getLogin() { return login; }
    public String getMotDePasseHash() { return motDePasseHash; }
    public boolean isActif() { return actif; }
    public int getNbEchecsConnexion() { return nbEchecsConnexion; }
    public LocalDateTime getDerniereConnexion() { return derniereConnexion; }
    public Employe getEmploye() { return employe; }
    public Set<Role> getRoles() { return roles; }
}

package com.ambulancepro.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** Trace of one login: opened on success, closed on logout or expiry. */
@Entity
@Table(name = "session_utilisateur")
public class Session {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String jeton;
    private LocalDateTime dateDebut;
    private LocalDateTime dateExpiration;
    private LocalDateTime dateFin;
    private String adresseIp;

    /** Utilisateur 1 — ouvre — 0..* Session */
    @ManyToOne(optional = false)
    private Utilisateur utilisateur;

    protected Session() {
    }

    public Session(Utilisateur utilisateur, String jeton, int dureeMinutes, String adresseIp) {
        this.utilisateur = utilisateur;
        this.jeton = jeton;
        this.dateDebut = LocalDateTime.now();
        this.dateExpiration = dateDebut.plusMinutes(dureeMinutes);
        this.adresseIp = adresseIp;
    }

    public boolean estValide() {
        return dateFin == null && LocalDateTime.now().isBefore(dateExpiration);
    }

    public void fermer() {
        if (dateFin == null) {
            dateFin = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public String getJeton() { return jeton; }
    public LocalDateTime getDateDebut() { return dateDebut; }
    public LocalDateTime getDateExpiration() { return dateExpiration; }
    public LocalDateTime getDateFin() { return dateFin; }
    public String getAdresseIp() { return adresseIp; }
    public Utilisateur getUtilisateur() { return utilisateur; }
}

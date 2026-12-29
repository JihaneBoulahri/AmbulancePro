package com.ambulancepro.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;

import java.time.LocalDateTime;

/** Association class between DemandeTransport (0..*) and EntreprisePartenaire (0..1). */
@Entity
public class Transmission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private LocalDateTime dateTransmission;
    private String motif;

    @OneToOne(optional = false)
    private DemandeTransport demande;
    @ManyToOne(optional = false)
    private EntreprisePartenaire partenaire;

    protected Transmission() {
    }

    Transmission(DemandeTransport demande, EntreprisePartenaire partenaire, String motif) {
        this.demande = demande;
        this.partenaire = partenaire;
        this.motif = motif;
        this.dateTransmission = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public LocalDateTime getDateTransmission() { return dateTransmission; }
    public String getMotif() { return motif; }
    public DemandeTransport getDemande() { return demande; }
    public EntreprisePartenaire getPartenaire() { return partenaire; }
}

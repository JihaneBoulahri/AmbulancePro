package com.ambulancepro.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;

import java.time.LocalDate;

/** Request, made by an operator, that the billing service validates a new establishment. */
@Entity
public class DemandeCreation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private LocalDate dateDemande;
    private LocalDate dateValidation;
    private String motifRefus;
    @Enumerated(EnumType.STRING)
    private StatutCreation statut;

    /** EtablissementSante 1 — fait l'objet de — 0..1 DemandeCreation */
    @OneToOne(optional = false)
    private EtablissementSante etablissement;
    @ManyToOne(optional = false)
    private Operateur demandeePar;
    @ManyToOne
    private ServiceFacturation valideePar;

    protected DemandeCreation() {
    }

    public DemandeCreation(EtablissementSante etablissement, Operateur demandeePar) {
        this.etablissement = etablissement;
        this.demandeePar = demandeePar;
        this.dateDemande = LocalDate.now();
        this.statut = StatutCreation.EN_ATTENTE;
    }

    public void valider(ServiceFacturation sf) {
        exigerEnAttente();
        etablissement.valider();
        statut = StatutCreation.VALIDEE;
        valideePar = sf;
        dateValidation = LocalDate.now();
    }

    public void refuser(ServiceFacturation sf, String motif) {
        exigerEnAttente();
        if (motif == null || motif.isBlank()) {
            throw new RegleMetierException("Le motif du refus est obligatoire.");
        }
        etablissement.refuser();
        statut = StatutCreation.REFUSEE;
        valideePar = sf;
        motifRefus = motif;
        dateValidation = LocalDate.now();
    }

    private void exigerEnAttente() {
        if (statut != StatutCreation.EN_ATTENTE) {
            throw new RegleMetierException("Cette demande de création a déjà été traitée.");
        }
    }

    public Long getId() { return id; }
    public LocalDate getDateDemande() { return dateDemande; }
    public LocalDate getDateValidation() { return dateValidation; }
    public String getMotifRefus() { return motifRefus; }
    public StatutCreation getStatut() { return statut; }
    public EtablissementSante getEtablissement() { return etablissement; }
    public Operateur getDemandeePar() { return demandeePar; }
    public ServiceFacturation getValideePar() { return valideePar; }
}

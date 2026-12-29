package com.ambulancepro.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;

import java.time.LocalDateTime;

/**
 * Lifecycle (state diagram « Cycle de vie de la demande »):
 * ENREGISTREE → EN_COURS_DE_TRAITEMENT → TRAITEE → CONFIRMEE, or → TRANSMISE_PARTENAIRE.
 */
@Entity
public class DemandeTransport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String numero;
    private LocalDateTime dateSaisie;
    private LocalDateTime dateHeurePrevue;
    private boolean urgent;
    @Enumerated(EnumType.STRING)
    private StatutDemande statut;

    @ManyToOne(optional = false)
    private EtablissementSante etablissement;
    @ManyToOne(optional = false)
    private Patient patient;
    @ManyToOne(optional = false, cascade = CascadeType.PERSIST)
    private Adresse depart;
    @ManyToOne(optional = false, cascade = CascadeType.PERSIST)
    private Adresse arrivee;

    /** Composition: the condition lives and dies with the demande. */
    @OneToOne(optional = false, cascade = CascadeType.ALL, orphanRemoval = true)
    private ConditionTransport condition;

    /** {xor} saisie: Operateur (non urgent) or ServicePlanning (urgent) */
    @ManyToOne
    private Operateur saisieParOperateur;
    @ManyToOne
    private ServicePlanning saisieParPlanning;
    @ManyToOne
    private ServicePlanning traiteePar;

    @OneToOne(mappedBy = "demande")
    private Transport transport;
    @OneToOne(mappedBy = "demande")
    private Transmission transmission;

    protected DemandeTransport() {
    }

    private DemandeTransport(EtablissementSante etablissement, Patient patient, LocalDateTime dateHeurePrevue,
                             Adresse depart, Adresse arrivee, ConditionTransport condition, boolean urgent) {
        this.etablissement = etablissement;
        this.patient = patient;
        this.dateHeurePrevue = dateHeurePrevue;
        this.depart = depart;
        this.arrivee = arrivee;
        this.condition = condition;
        this.urgent = urgent;
        this.dateSaisie = LocalDateTime.now();
        this.statut = StatutDemande.ENREGISTREE;
    }

    public static DemandeTransport nonUrgente(Operateur op, EtablissementSante e, Patient p, LocalDateTime quand,
                                              Adresse depart, Adresse arrivee, ConditionTransport c) {
        DemandeTransport d = new DemandeTransport(e, p, quand, depart, arrivee, c, false);
        d.saisieParOperateur = op;
        return d;
    }

    public static DemandeTransport urgente(ServicePlanning sp, EtablissementSante e, Patient p, LocalDateTime quand,
                                           Adresse depart, Adresse arrivee, ConditionTransport c) {
        DemandeTransport d = new DemandeTransport(e, p, quand, depart, arrivee, c, true);
        d.saisieParPlanning = sp;
        return d;
    }

    public void attribuerNumero(String numero) {
        this.numero = numero;
    }

    public void demarrerTraitement(ServicePlanning sp) {
        if (statut == StatutDemande.EN_COURS_DE_TRAITEMENT && sp.getId().equals(traiteePar.getId())) {
            return;
        }
        exiger(StatutDemande.ENREGISTREE);
        statut = StatutDemande.EN_COURS_DE_TRAITEMENT;
        traiteePar = sp;
    }

    public void marquerTraitee() {
        exiger(StatutDemande.EN_COURS_DE_TRAITEMENT);
        statut = StatutDemande.TRAITEE;
    }

    public void marquerConfirmee() {
        exiger(StatutDemande.TRAITEE);
        statut = StatutDemande.CONFIRMEE;
    }

    public Transmission transmettreAuPartenaire(EntreprisePartenaire p, String motif) {
        exiger(StatutDemande.EN_COURS_DE_TRAITEMENT);
        statut = StatutDemande.TRANSMISE_PARTENAIRE;
        transmission = new Transmission(this, p, motif);
        return transmission;
    }

    /** Keeps the inverse side of « donne lieu à » in sync (set by the Transport constructor). */
    void lierTransport(Transport t) {
        this.transport = t;
    }

    public boolean estATraiter() {
        return statut == StatutDemande.ENREGISTREE || statut == StatutDemande.EN_COURS_DE_TRAITEMENT;
    }

    private void exiger(StatutDemande attendu) {
        if (statut != attendu) {
            throw new RegleMetierException("La demande " + numero + " est « " + statut.getLibelle()
                    + " » : action impossible (attendu « " + attendu.getLibelle() + " »).");
        }
    }

    public Long getId() { return id; }
    public String getNumero() { return numero; }
    public LocalDateTime getDateSaisie() { return dateSaisie; }
    public LocalDateTime getDateHeurePrevue() { return dateHeurePrevue; }
    public boolean isUrgent() { return urgent; }
    public StatutDemande getStatut() { return statut; }
    public EtablissementSante getEtablissement() { return etablissement; }
    public Patient getPatient() { return patient; }
    public Adresse getDepart() { return depart; }
    public Adresse getArrivee() { return arrivee; }
    public ConditionTransport getCondition() { return condition; }
    public Operateur getSaisieParOperateur() { return saisieParOperateur; }
    public ServicePlanning getSaisieParPlanning() { return saisieParPlanning; }
    public ServicePlanning getTraiteePar() { return traiteePar; }
    public Transport getTransport() { return transport; }
    public Transmission getTransmission() { return transmission; }
}

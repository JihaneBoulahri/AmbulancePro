package com.ambulancepro.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Lifecycle: PLANIFIE → EN_COURS → TERMINE → FACTURE. */
@Entity
public class Transport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private LocalDateTime dateHeureDebut;
    private LocalDateTime dateHeureFin;
    private Integer retardMinutes;
    private String commentaires;
    private BigDecimal montant;
    @Enumerated(EnumType.STRING)
    private StatutTransport statut;

    @OneToOne(optional = false)
    private DemandeTransport demande;
    @ManyToOne(optional = false)
    private Vehicule vehicule;
    @ManyToOne(optional = false)
    private Chauffeur principal;
    @ManyToOne(optional = false)
    private Chauffeur remplacant;

    /** Facture 0..1 — regroupe — 1..* Transport */
    @ManyToOne
    private Facture facture;

    protected Transport() {
    }

    /**
     * Enforces the class-diagram constraints: {principal ≠ remplaçant} and
     * {les deux ont le permis requis par le type du véhicule}.
     */
    public Transport(DemandeTransport demande, Vehicule vehicule, Chauffeur principal, Chauffeur remplacant,
                     BigDecimal montant) {
        if (principal.getId().equals(remplacant.getId())) {
            throw new RegleMetierException("Le chauffeur principal et le remplaçant doivent être différents.");
        }
        Permis requis = vehicule.getPermisRequis();
        for (Chauffeur c : new Chauffeur[]{principal, remplacant}) {
            if (!c.possedePermis(requis)) {
                throw new RegleMetierException(c.getNomComplet() + " n'a pas le permis " + requis.getCategorie()
                        + " exigé pour le véhicule " + vehicule.getImmatriculation() + ".");
            }
        }
        if (!vehicule.convientPour(demande)) {
            throw new RegleMetierException("Le véhicule " + vehicule.getImmatriculation()
                    + " ne convient pas aux conditions de transport.");
        }
        this.demande = demande;
        this.vehicule = vehicule;
        this.principal = principal;
        this.remplacant = remplacant;
        this.montant = montant;
        this.statut = StatutTransport.PLANIFIE;
        demande.lierTransport(this);
    }

    public boolean estAffecteA(Chauffeur c) {
        return principal.getId().equals(c.getId()) || remplacant.getId().equals(c.getId());
    }

    public void demarrer() {
        exiger(StatutTransport.PLANIFIE);
        statut = StatutTransport.EN_COURS;
        dateHeureDebut = LocalDateTime.now();
    }

    public void terminer() {
        exiger(StatutTransport.EN_COURS);
        statut = StatutTransport.TERMINE;
        dateHeureFin = LocalDateTime.now();
    }

    public void enregistrerInfos(Integer retard, String commentaires) {
        exiger(StatutTransport.TERMINE);
        if (retard != null && retard < 0) {
            throw new RegleMetierException("Le retard ne peut pas être négatif.");
        }
        this.retardMinutes = retard;
        this.commentaires = commentaires;
    }

    void rattacher(Facture f) {
        if (statut != StatutTransport.TERMINE || facture != null) {
            throw new RegleMetierException("Seuls les transports terminés et non facturés peuvent être facturés.");
        }
        facture = f;
    }

    void detacher() {
        facture = null;
    }

    void marquerFacture() {
        exiger(StatutTransport.TERMINE);
        statut = StatutTransport.FACTURE;
    }

    private void exiger(StatutTransport attendu) {
        if (statut != attendu) {
            throw new RegleMetierException("Le transport est « " + statut.getLibelle() + " » : action impossible.");
        }
    }

    public Long getId() { return id; }
    public LocalDateTime getDateHeureDebut() { return dateHeureDebut; }
    public LocalDateTime getDateHeureFin() { return dateHeureFin; }
    public Integer getRetardMinutes() { return retardMinutes; }
    public String getCommentaires() { return commentaires; }
    public BigDecimal getMontant() { return montant; }
    public StatutTransport getStatut() { return statut; }
    public DemandeTransport getDemande() { return demande; }
    public Vehicule getVehicule() { return vehicule; }
    public Chauffeur getPrincipal() { return principal; }
    public Chauffeur getRemplacant() { return remplacant; }
    public Facture getFacture() { return facture; }
}

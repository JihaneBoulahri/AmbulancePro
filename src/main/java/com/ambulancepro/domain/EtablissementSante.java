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

/**
 * Created VALIDE by the billing service, or A_VALIDER by an operator (then validated or
 * refused by billing). A transport request can be entered before that validation.
 */
@Entity
public class EtablissementSante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String reference;
    private String nom;
    private String email;
    private String telephone;
    @Enumerated(EnumType.STRING)
    private StatutEtablissement statut;

    @ManyToOne(optional = false, cascade = CascadeType.PERSIST)
    private Adresse adresse;

    /** créé par — {xor} Operateur / ServiceFacturation */
    @ManyToOne
    private Operateur creePar;
    @ManyToOne
    private ServiceFacturation creeParFacturation;

    protected EtablissementSante() {
    }

    private EtablissementSante(String reference, String nom, String email, String telephone, Adresse adresse) {
        this.reference = reference;
        this.nom = nom;
        this.email = email;
        this.telephone = telephone;
        this.adresse = adresse;
    }

    public static EtablissementSante creerParOperateur(String reference, String nom, String email, String telephone,
                                                       Adresse adresse, Operateur operateur) {
        EtablissementSante e = new EtablissementSante(reference, nom, email, telephone, adresse);
        e.statut = StatutEtablissement.A_VALIDER;
        e.creePar = operateur;
        return e;
    }

    public static EtablissementSante creerParFacturation(String reference, String nom, String email, String telephone,
                                                         Adresse adresse, ServiceFacturation sf) {
        EtablissementSante e = new EtablissementSante(reference, nom, email, telephone, adresse);
        e.statut = StatutEtablissement.VALIDE;
        e.creeParFacturation = sf;
        return e;
    }

    public void valider() {
        exigerAValider();
        statut = StatutEtablissement.VALIDE;
    }

    public void refuser() {
        exigerAValider();
        statut = StatutEtablissement.REFUSE;
    }

    private void exigerAValider() {
        if (statut != StatutEtablissement.A_VALIDER) {
            throw new RegleMetierException("L'établissement " + reference + " n'est pas en attente de validation.");
        }
    }

    public Long getId() { return id; }
    public String getReference() { return reference; }
    public String getNom() { return nom; }
    public String getEmail() { return email; }
    public String getTelephone() { return telephone; }
    public StatutEtablissement getStatut() { return statut; }
    public Adresse getAdresse() { return adresse; }
    public Operateur getCreePar() { return creePar; }
    public ServiceFacturation getCreeParFacturation() { return creeParFacturation; }
}

package com.ambulancepro.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Lifecycle: GENEREE → CONTROLEE → VALIDEE → ENVOYEE, or CONTROLEE → REJETEE (transports are released). */
@Entity
public class Facture {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String numero;
    private LocalDate date;
    private BigDecimal montantTotal;
    @Enumerated(EnumType.STRING)
    private StatutFacture statut;
    private String motifRejet;

    @ManyToOne(optional = false)
    private EtablissementSante etablissement;
    @ManyToOne(optional = false)
    private ServiceFacturation generePar;

    @OneToMany(mappedBy = "facture")
    private List<Transport> transports = new ArrayList<>();

    protected Facture() {
    }

    /** Groups every finished, unbilled transport of one establishment. */
    public static Facture generer(EtablissementSante e, List<Transport> aFacturer, ServiceFacturation sf) {
        if (aFacturer.isEmpty()) {
            throw new RegleMetierException("Aucun transport terminé à facturer pour " + e.getNom() + ".");
        }
        Facture f = new Facture();
        f.date = LocalDate.now();
        f.etablissement = e;
        f.generePar = sf;
        f.statut = StatutFacture.GENEREE;
        for (Transport t : aFacturer) {
            if (!t.getDemande().getEtablissement().getId().equals(e.getId())) {
                throw new RegleMetierException("Un transport d'un autre établissement ne peut pas être facturé ici.");
            }
            t.rattacher(f);
            f.transports.add(t);
        }
        f.montantTotal = f.calculerTotal();
        return f;
    }

    public void attribuerNumero(String numero) {
        this.numero = numero;
    }

    public BigDecimal calculerTotal() {
        return transports.stream().map(Transport::getMontant).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void controler() {
        exiger(StatutFacture.GENEREE);
        statut = StatutFacture.CONTROLEE;
    }

    public void valider() {
        exiger(StatutFacture.CONTROLEE);
        statut = StatutFacture.VALIDEE;
    }

    public void rejeter(String motif) {
        exiger(StatutFacture.CONTROLEE);
        if (motif == null || motif.isBlank()) {
            throw new RegleMetierException("Le motif du rejet est obligatoire.");
        }
        statut = StatutFacture.REJETEE;
        motifRejet = motif;
        transports.forEach(Transport::detacher);
    }

    public void transmettre() {
        exiger(StatutFacture.VALIDEE);
        statut = StatutFacture.ENVOYEE;
        transports.forEach(Transport::marquerFacture);
    }

    private void exiger(StatutFacture attendu) {
        if (statut != attendu) {
            throw new RegleMetierException("La facture " + numero + " est « " + statut.getLibelle()
                    + " » : action impossible.");
        }
    }

    public Long getId() { return id; }
    public String getNumero() { return numero; }
    public LocalDate getDate() { return date; }
    public BigDecimal getMontantTotal() { return montantTotal; }
    public StatutFacture getStatut() { return statut; }
    public String getMotifRejet() { return motifRejet; }
    public EtablissementSante getEtablissement() { return etablissement; }
    public ServiceFacturation getGenerePar() { return generePar; }
    public List<Transport> getTransports() { return transports; }
}

package com.ambulancepro.domain;

import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

@Entity
public class Vehicule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String immatriculation;
    private boolean enService = true;

    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    private Set<PositionTransport> positionsAcceptees = EnumSet.noneOf(PositionTransport.class);

    /** Vehicule 0..* — est de type — 1 TypeVehicule */
    @ManyToOne(optional = false)
    private TypeVehicule type;

    /** Vehicule 0..* — équipé de — 0..* AppareillageMedical */
    @ManyToMany
    private Set<AppareillageMedical> appareillages = new HashSet<>();

    protected Vehicule() {
    }

    public Vehicule(String immatriculation, TypeVehicule type, Set<PositionTransport> positions) {
        this.immatriculation = immatriculation;
        this.type = type;
        this.positionsAcceptees.addAll(positions);
    }

    /** Position accepted and every required medical equipment on board. Availability is checked separately. */
    public boolean convientPour(DemandeTransport d) {
        ConditionTransport c = d.getCondition();
        if (!enService || !positionsAcceptees.contains(c.getPosition())) {
            return false;
        }
        Set<Long> abord = new HashSet<>();
        appareillages.forEach(a -> abord.add(a.getId()));
        return c.getAppareillages().stream().allMatch(a -> abord.contains(a.getId()));
    }

    public Permis getPermisRequis() {
        return type.getPermisRequis();
    }

    public void equiper(AppareillageMedical a) {
        appareillages.add(a);
    }

    public Long getId() { return id; }
    public String getImmatriculation() { return immatriculation; }
    public boolean isEnService() { return enService; }
    public Set<PositionTransport> getPositionsAcceptees() { return positionsAcceptees; }
    public TypeVehicule getType() { return type; }
    public Set<AppareillageMedical> getAppareillages() { return appareillages; }
}

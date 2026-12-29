package com.ambulancepro.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;

import java.util.HashSet;
import java.util.Set;

/** Composed by DemandeTransport (1 ◆— 1): created and deleted with its demande. */
@Entity
public class ConditionTransport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private PositionTransport position;

    /** ConditionTransport 0..* — requiert — 0..* AppareillageMedical */
    @ManyToMany
    private Set<AppareillageMedical> appareillages = new HashSet<>();

    protected ConditionTransport() {
    }

    public ConditionTransport(PositionTransport position) {
        this.position = position;
    }

    public void ajouterAppareillage(AppareillageMedical a) {
        appareillages.add(a);
    }

    public Long getId() { return id; }
    public PositionTransport getPosition() { return position; }
    public Set<AppareillageMedical> getAppareillages() { return appareillages; }
}

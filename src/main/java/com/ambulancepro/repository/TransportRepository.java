package com.ambulancepro.repository;

import com.ambulancepro.domain.Chauffeur;
import com.ambulancepro.domain.EtablissementSante;
import com.ambulancepro.domain.StatutTransport;
import com.ambulancepro.domain.Transport;
import com.ambulancepro.domain.Vehicule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface TransportRepository extends JpaRepository<Transport, Long> {

    /** Transports of a driver (main or replacement), soonest first. */
    @Query("select t from Transport t where (t.principal = :c or t.remplacant = :c) and t.statut in :statuts "
            + "order by t.demande.dateHeurePrevue")
    List<Transport> findPourChauffeur(Chauffeur c, Collection<StatutTransport> statuts);

    @Query("select t from Transport t where t.demande.etablissement = :e and t.statut = "
            + "com.ambulancepro.domain.StatutTransport.TERMINE and t.facture is null order by t.dateHeureFin")
    List<Transport> getTerminesNonFactures(EtablissementSante e);

    /** Transports still to be done that overlap [debut, fin) — used to check availability. */
    @Query("select count(t) > 0 from Transport t where t.vehicule = :v and t.statut in "
            + "(com.ambulancepro.domain.StatutTransport.PLANIFIE, com.ambulancepro.domain.StatutTransport.EN_COURS) "
            + "and t.demande.dateHeurePrevue > :debut and t.demande.dateHeurePrevue < :fin")
    boolean vehiculeOccupe(Vehicule v, LocalDateTime debut, LocalDateTime fin);

    @Query("select count(t) > 0 from Transport t where (t.principal = :c or t.remplacant = :c) and t.statut in "
            + "(com.ambulancepro.domain.StatutTransport.PLANIFIE, com.ambulancepro.domain.StatutTransport.EN_COURS) "
            + "and t.demande.dateHeurePrevue > :debut and t.demande.dateHeurePrevue < :fin")
    boolean chauffeurOccupe(Chauffeur c, LocalDateTime debut, LocalDateTime fin);

    long countByStatut(StatutTransport statut);
}

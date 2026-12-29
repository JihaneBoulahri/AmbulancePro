package com.ambulancepro.repository;

import com.ambulancepro.domain.DemandeTransport;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DemandeTransportRepository extends JpaRepository<DemandeTransport, Long> {

    java.util.List<DemandeTransport> findByStatutInOrderByUrgentDescDateHeurePrevue(
            java.util.Collection<com.ambulancepro.domain.StatutDemande> statuts);

    java.util.List<DemandeTransport> findBySaisieParOperateurOrderByDateSaisieDesc(com.ambulancepro.domain.Operateur op);

    java.util.List<DemandeTransport> findAllByOrderByDateSaisieDesc();

    long countByStatut(com.ambulancepro.domain.StatutDemande statut);
}

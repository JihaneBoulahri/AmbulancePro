package com.ambulancepro.repository;

import com.ambulancepro.domain.DemandeCreation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DemandeCreationRepository extends JpaRepository<DemandeCreation, Long> {

    java.util.List<DemandeCreation> findByStatutOrderByDateDemande(com.ambulancepro.domain.StatutCreation statut);

    java.util.Optional<DemandeCreation> findByEtablissement(com.ambulancepro.domain.EtablissementSante e);
}

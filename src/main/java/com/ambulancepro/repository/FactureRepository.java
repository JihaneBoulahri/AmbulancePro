package com.ambulancepro.repository;

import com.ambulancepro.domain.Facture;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FactureRepository extends JpaRepository<Facture, Long> {

    java.util.List<Facture> findAllByOrderByDateDescNumeroDesc();

    long countByStatutIn(java.util.Collection<com.ambulancepro.domain.StatutFacture> statuts);
}

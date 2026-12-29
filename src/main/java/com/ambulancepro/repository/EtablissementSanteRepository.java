package com.ambulancepro.repository;

import com.ambulancepro.domain.EtablissementSante;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EtablissementSanteRepository extends JpaRepository<EtablissementSante, Long> {

    java.util.Optional<EtablissementSante> findByReference(String reference);

    boolean existsByReference(String reference);

    java.util.List<EtablissementSante> findByStatutOrderByNom(com.ambulancepro.domain.StatutEtablissement statut);

    java.util.List<EtablissementSante> findByStatutNotOrderByNom(com.ambulancepro.domain.StatutEtablissement statut);
}

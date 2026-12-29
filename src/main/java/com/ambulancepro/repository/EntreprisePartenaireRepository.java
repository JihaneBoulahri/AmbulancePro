package com.ambulancepro.repository;

import com.ambulancepro.domain.EntreprisePartenaire;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EntreprisePartenaireRepository extends JpaRepository<EntreprisePartenaire, Long> {

    java.util.List<EntreprisePartenaire> findAllByOrderByNom();
}

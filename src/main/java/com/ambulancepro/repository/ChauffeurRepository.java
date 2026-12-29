package com.ambulancepro.repository;

import com.ambulancepro.domain.Chauffeur;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChauffeurRepository extends JpaRepository<Chauffeur, Long> {

    java.util.List<Chauffeur> findAllByOrderByNom();
}

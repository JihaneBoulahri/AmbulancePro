package com.ambulancepro.repository;

import com.ambulancepro.domain.Permis;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PermisRepository extends JpaRepository<Permis, Long> {

    java.util.Optional<Permis> findByCategorie(String categorie);
}

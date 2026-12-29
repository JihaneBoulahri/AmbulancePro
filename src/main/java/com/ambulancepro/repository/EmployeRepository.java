package com.ambulancepro.repository;

import com.ambulancepro.domain.Employe;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeRepository extends JpaRepository<Employe, Long> {

    boolean existsByMatricule(String matricule);
}

package com.ambulancepro.repository;

import com.ambulancepro.domain.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    java.util.Optional<Patient> findFirstByNomIgnoreCaseAndPrenomIgnoreCase(String nom, String prenom);
}

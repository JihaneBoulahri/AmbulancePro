package com.ambulancepro.repository;

import com.ambulancepro.domain.Vehicule;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehiculeRepository extends JpaRepository<Vehicule, Long> {

    java.util.List<Vehicule> findByEnServiceTrueOrderByImmatriculation();
}

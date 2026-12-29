package com.ambulancepro.repository;

import com.ambulancepro.domain.Transmission;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransmissionRepository extends JpaRepository<Transmission, Long> {
}

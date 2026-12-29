package com.ambulancepro.repository;

import com.ambulancepro.domain.ServiceFacturation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceFacturationRepository extends JpaRepository<ServiceFacturation, Long> {
}

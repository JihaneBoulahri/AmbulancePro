package com.ambulancepro.repository;

import com.ambulancepro.domain.ServicePlanning;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServicePlanningRepository extends JpaRepository<ServicePlanning, Long> {
}

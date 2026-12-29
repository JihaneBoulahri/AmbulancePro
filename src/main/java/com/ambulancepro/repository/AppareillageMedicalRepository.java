package com.ambulancepro.repository;

import com.ambulancepro.domain.AppareillageMedical;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppareillageMedicalRepository extends JpaRepository<AppareillageMedical, Long> {

    java.util.List<AppareillageMedical> findAllByOrderByLibelle();
}

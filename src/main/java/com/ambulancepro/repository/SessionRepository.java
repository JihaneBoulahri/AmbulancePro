package com.ambulancepro.repository;

import com.ambulancepro.domain.Session;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SessionRepository extends JpaRepository<Session, Long> {

    java.util.Optional<Session> findByJeton(String jeton);

    java.util.List<Session> findTop100ByOrderByDateDebutDesc();
}

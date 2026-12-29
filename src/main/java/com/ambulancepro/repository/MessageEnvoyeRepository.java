package com.ambulancepro.repository;

import com.ambulancepro.domain.MessageEnvoye;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageEnvoyeRepository extends JpaRepository<MessageEnvoye, Long> {

    java.util.List<MessageEnvoye> findTop50ByOrderByDateEnvoiDesc();
}

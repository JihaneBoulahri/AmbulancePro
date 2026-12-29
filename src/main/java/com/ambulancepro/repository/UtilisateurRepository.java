package com.ambulancepro.repository;

import com.ambulancepro.domain.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    java.util.Optional<Utilisateur> findByLogin(String login);

    boolean existsByLogin(String login);

    java.util.List<Utilisateur> findAllByOrderByLogin();
}

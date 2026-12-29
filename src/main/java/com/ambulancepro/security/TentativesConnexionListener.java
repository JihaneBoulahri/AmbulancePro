package com.ambulancepro.security;

import com.ambulancepro.repository.UtilisateurRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Counts wrong passwords and locks the account at the third one (« incrementerEchecs / bloquer »). */
@Component
public class TentativesConnexionListener {

    private static final Logger log = LoggerFactory.getLogger(TentativesConnexionListener.class);
    private final UtilisateurRepository utilisateurs;

    public TentativesConnexionListener(UtilisateurRepository utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    @EventListener
    @Transactional
    public void surEchec(AuthenticationFailureBadCredentialsEvent event) {
        utilisateurs.findByLogin(event.getAuthentication().getName()).ifPresent(u -> {
            if (u.enregistrerEchec()) {
                log.warn("Compte {} bloqué après {} échecs de connexion", u.getLogin(), u.getNbEchecsConnexion());
            }
        });
    }
}

package com.ambulancepro.security;

import com.ambulancepro.domain.Session;
import com.ambulancepro.domain.Utilisateur;
import com.ambulancepro.repository.SessionRepository;
import com.ambulancepro.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/** Opens and closes the Session entity that traces each login. */
@Service
public class SessionService {

    public static final String ATTRIBUT_JETON = "ambulancepro.jeton";

    private final SessionRepository sessions;
    private final UtilisateurRepository utilisateurs;
    private final int dureeMinutes;

    public SessionService(SessionRepository sessions, UtilisateurRepository utilisateurs,
                          @Value("${ambulancepro.session.duree-minutes:30}") int dureeMinutes) {
        this.sessions = sessions;
        this.utilisateurs = utilisateurs;
        this.dureeMinutes = dureeMinutes;
    }

    @Transactional
    public String ouvrir(String login, String adresseIp) {
        Utilisateur u = utilisateurs.findByLogin(login).orElseThrow();
        u.connexionReussie();
        String jeton = UUID.randomUUID().toString();
        sessions.save(new Session(u, jeton, dureeMinutes, adresseIp));
        return jeton;
    }

    @Transactional
    public void fermer(String jeton) {
        if (jeton != null) {
            sessions.findByJeton(jeton).ifPresent(Session::fermer);
        }
    }
}

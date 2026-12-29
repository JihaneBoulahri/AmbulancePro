package com.ambulancepro.security;

import com.ambulancepro.domain.Chauffeur;
import com.ambulancepro.domain.Employe;
import com.ambulancepro.domain.Operateur;
import com.ambulancepro.domain.RegleMetierException;
import com.ambulancepro.domain.ServiceFacturation;
import com.ambulancepro.domain.ServicePlanning;
import com.ambulancepro.repository.UtilisateurRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** The employee behind the logged-in account, typed as the actor a use case needs. */
@Component
public class EmployeCourant {

    private final UtilisateurRepository utilisateurs;

    public EmployeCourant(UtilisateurRepository utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    public Employe employe() {
        String login = SecurityContextHolder.getContext().getAuthentication().getName();
        return utilisateurs.findByLogin(login).orElseThrow().getEmploye();
    }

    public Operateur operateur() {
        return comme(Operateur.class, "opérateur");
    }

    public ServicePlanning planning() {
        return comme(ServicePlanning.class, "agent du service planning");
    }

    public ServiceFacturation facturation() {
        return comme(ServiceFacturation.class, "agent du service facturation");
    }

    public Chauffeur chauffeur() {
        return comme(Chauffeur.class, "chauffeur");
    }

    private <T extends Employe> T comme(Class<T> type, String libelle) {
        Employe e = employe();
        if (!type.isInstance(e)) {
            throw new RegleMetierException("Votre compte n'est pas rattaché à un " + libelle + ".");
        }
        return type.cast(e);
    }
}

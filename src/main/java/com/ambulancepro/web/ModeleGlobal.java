package com.ambulancepro.web;

import com.ambulancepro.domain.RegleMetierException;
import com.ambulancepro.domain.Role;
import com.ambulancepro.domain.Utilisateur;
import com.ambulancepro.repository.UtilisateurRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.support.RequestContextUtils;

import java.util.Comparator;
import java.util.List;

/** Current user shown in the layout, and business-rule errors turned into a flash message. */
@ControllerAdvice
public class ModeleGlobal {

    private final UtilisateurRepository utilisateurs;

    public ModeleGlobal(UtilisateurRepository utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    @ModelAttribute("employeCourant")
    public String employeCourant() {
        return utilisateur().map(u -> u.getEmploye().getNomComplet()).orElse(null);
    }

    @ModelAttribute("rolesCourants")
    public List<Role> rolesCourants() {
        return utilisateur().map(u -> u.getRoles().stream()
                .sorted(Comparator.comparing(Role::getCode)).toList()).orElse(List.of());
    }

    /** A refused action sends the user back to the page they came from, with the reason. */
    @ExceptionHandler(RegleMetierException.class)
    public String regleMetier(RegleMetierException e, HttpServletRequest request) {
        RequestContextUtils.getOutputFlashMap(request).put("erreur", e.getMessage());
        String retour = request.getHeader("Referer");
        return "redirect:" + (retour != null ? retour : "/");
    }

    private java.util.Optional<Utilisateur> utilisateur() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        if (a == null || a instanceof AnonymousAuthenticationToken) {
            return java.util.Optional.empty();
        }
        return utilisateurs.findByLogin(a.getName());
    }
}
